package com.test.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
    private final ConsultationService consultations;

    @Autowired
    public PatientService(PatientRepository repository,
                          UtilisateurRepository utilisateurRepository,
                          RoleRepository roleRepository,
                          PatientEventPublisher evenements,
                          ConsultationService consultations) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.evenements = evenements;
        this.consultations = consultations;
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
    public List<Patient> rechercher(String texte) {
        return repository.rechercher(blankToNull(texte));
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
        boolean creation = p.getId() == null;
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
        if (creation) apresCommit(() -> evenements.creation(enregistre.getId()));
        return enregistre;
    }

    public void delete(Long id) {
        consultations.deleteByPatient(id);
        repository.deleteById(id);
        apresCommit(() -> evenements.suppression(id));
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

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String blankToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }
}
