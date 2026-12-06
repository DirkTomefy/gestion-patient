package com.test.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.test.config.Proprietes;
import com.test.model.Patient;
import com.test.model.Role;
import com.test.repository.PatientRepository;
import com.test.repository.RoleRepository;
import com.test.repository.UtilisateurRepository;
import com.test.view.Erreurs;

@Service("patientService")
@Transactional
public class PatientService {
    public static final LocalDate NAISSANCE_MIN = LocalDate.of(1900, 1, 1);

    private final PatientRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PatientEventPublisher evenements;

    @Autowired
    public PatientService(PatientRepository repository,
                          UtilisateurRepository utilisateurRepository,
                          RoleRepository roleRepository,
                          PatientEventPublisher evenements) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.evenements = evenements;
    }

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return repository.findAllByOrderByNomAscPrenomAsc();
    }

    @Transactional(readOnly = true)
    public Patient findById(Long id) {
        return id == null ? null : repository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Patient> search(String texte, String sexe, String cin, String nationalite,
                                LocalDate neApres, LocalDate neAvant) {
        return repository.search(blankToNull(texte), blankToNull(sexe), blankToNull(cin),
                blankToNull(nationalite), neApres, neAvant);
    }

    @Transactional(readOnly = true)
    public Erreurs validate(Patient p, String motDePasse, Erreurs erreurs) {
        if (p.getId() != null && !repository.existsById(p.getId())) {
            return erreurs.ajouter("Patient introuvable (id=" + p.getId() + ").");
        }
        if (p.getDateNaissance() != null && p.getDateNaissance().isBefore(NAISSANCE_MIN)) {
            erreurs.ajouter("dateNaissance", "La date de naissance doit être postérieure au 01/01/1900.");
        }
        if (!isBlank(p.getCin())) {
            boolean taken = p.getId() == null
                    ? repository.existsByCin(p.getCin())
                    : repository.existsByCinAndIdNot(p.getCin(), p.getId());
            if (taken) erreurs.ajouter("cin", "Ce numéro CIN est déjà attribué à un autre patient.");
        }
        if (!isBlank(p.getLogin())) {
            String login = p.getLogin().trim();
            boolean taken = p.getId() == null
                    ? utilisateurRepository.existsByLogin(login)
                    : utilisateurRepository.existsByLoginAndIdNot(login, p.getId());
            if (taken) erreurs.ajouter("login", "Ce login est déjà utilisé par un autre utilisateur.");

            boolean aDejaMotDePasse = p.getId() != null && repository.findById(p.getId())
                    .map(Patient::getMotDePasse).filter(m -> m != null).isPresent();
            if (isBlank(motDePasse) && !aDejaMotDePasse) {
                erreurs.ajouter("motDePasse", "Un mot de passe est obligatoire avec un login.");
            }
        } else if (!isBlank(motDePasse)) {
            erreurs.ajouter("login", "Un login est obligatoire pour définir un mot de passe.");
        }
        if (!isBlank(motDePasse) && motDePasse.length() < 6) {
            erreurs.ajouter("motDePasse", "Le mot de passe doit contenir au moins 6 caractères.");
        }
        return erreurs;
    }

    public Patient save(Patient p, String motDePasse) {
        String action = p.getId() == null ? PatientEvent.CREATION : PatientEvent.MODIFICATION;
        if (isBlank(p.getCin())) p.setCin(null);
        p.setLogin(isBlank(p.getLogin()) ? null : p.getLogin().trim());

        p.setRole(roleRepository.findByCode(Role.PATIENT)
                .orElseThrow(() -> new IllegalStateException("Rôle PATIENT absent en base")));

        if (!isBlank(motDePasse)) {
            p.setMotDePasse(AuthService.sha256(motDePasse));
        } else if (p.getId() != null) {
            p.setMotDePasse(repository.findById(p.getId())
                    .map(Patient::getMotDePasse).orElse(null));
        } else {
            p.setMotDePasse(null);
        }
        if (p.getLogin() == null) p.setMotDePasse(null);

        Patient enregistre = repository.save(p);
        publierApresCommit(new PatientEvent(action, enregistre));
        return enregistre;
    }

    public void delete(Long id) {
        Patient patient = findById(id);
        repository.deleteById(id);
        supprimerQrCodeApresCommit(id);
        if (patient != null) publierApresCommit(new PatientEvent(PatientEvent.SUPPRESSION, patient));
    }

    private void publierApresCommit(PatientEvent evenement) {
        apresCommit(() -> evenements.publier(evenement));
    }

    /** Supprime le QR code du patient une fois la suppression en base validée. */
    private void supprimerQrCodeApresCommit(Long id) {
        if (id == null) return;
        apresCommit(() -> supprimerQrCode(id));
    }

    private static void apresCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private void supprimerQrCode(Long id) {
        String dossier = Proprietes.get("qrcode.directory");
        String modele = Proprietes.get("qrcode.path");
        if (dossier == null || modele == null) return;

        Path racine = Path.of(dossier).toAbsolutePath().normalize();
        Path fichier = racine.resolve(modele
                .replace("{id}", String.valueOf(id))
                .replace("{ext}", Proprietes.get("qrcode.extension") == null ? "png" : Proprietes.get("qrcode.extension")))
                .normalize();
        if (!fichier.startsWith(racine)) return;
        try {
            Files.deleteIfExists(fichier);
            // retire les dossiers devenus vides (patient/{id}/qrcode puis patient/{id})
            for (Path d = fichier.getParent(); d != null && !d.equals(racine) && d.startsWith(racine); d = d.getParent()) {
                try {
                    Files.delete(d);
                } catch (java.nio.file.DirectoryNotEmptyException e) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Suppression du QR code du patient " + id + " impossible : " + e.getMessage());
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String blankToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }
}
