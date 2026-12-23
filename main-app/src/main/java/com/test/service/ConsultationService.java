package com.test.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.form.ConsultationSaisie;
import com.test.form.LigneSaisie;
import com.test.form.MesureSaisie;
import com.test.form.OrdonnanceSaisie;
import com.test.model.Consultation;
import com.test.model.Etablissement;
import com.test.model.LigneOrdonnance;
import com.test.model.Medicament;
import com.test.model.Ordonnance;
import com.test.model.ConsultationFille;
import com.test.model.Patient;
import com.test.model.Parametre;
import com.test.repository.ConsultationRepository;
import com.test.repository.EtablissementRepository;
import com.test.repository.MedecinRepository;
import com.test.repository.MedicamentRepository;
import com.test.repository.PatientRepository;
import com.test.repository.ParametreRepository;
import com.test.view.Erreurs;

@Service("consultationService")
@Transactional
public class ConsultationService {
    public static final int JOURS_MAX = 365;
    public static final int POSOLOGIE_MAX = 255;

    private final ConsultationRepository repository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final EtablissementRepository etablissementRepository;
    private final MedicamentRepository medicamentRepository;
    private final ParametreRepository parametreRepository;

    @Autowired
    public ConsultationService(ConsultationRepository repository,
                               PatientRepository patientRepository,
                               MedecinRepository medecinRepository,
                               EtablissementRepository etablissementRepository,
                               MedicamentRepository medicamentRepository,
                               ParametreRepository parametreRepository) {
        this.repository = repository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
        this.etablissementRepository = etablissementRepository;
        this.medicamentRepository = medicamentRepository;
        this.parametreRepository = parametreRepository;
    }

    @Transactional(readOnly = true)
    public List<Consultation> findAll() {
        return repository.findAllByOrderByDateHeureDesc();
    }

    @Transactional(readOnly = true)
    public Consultation findById(Long id) {
        return id == null ? null : repository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> nombreParPatient() {
        Map<Long, Long> nombres = new HashMap<>();
        for (Object[] ligne : repository.compterParPatient()) {
            nombres.put((Long) ligne[0], (Long) ligne[1]);
        }
        return nombres;
    }

    @Transactional(readOnly = true)
    public List<Consultation> findByPatient(Long patientId) {
        return repository.findByPatientIdOrderByDateHeureDescIdDesc(patientId);
    }

    @Transactional(readOnly = true)
    public Map<String, String> patients() {
        Map<String, String> m = new LinkedHashMap<>();
        for (Patient p : patientRepository.findAllByOrderByNomAscPrenomAsc()) {
            m.put(String.valueOf(p.getId()), p.getNomComplet() + (p.getCin() == null ? "" : " — " + p.getCin()));
        }
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, String> etablissements() {
        Map<String, String> m = new LinkedHashMap<>();
        for (Etablissement e : etablissementRepository.findAllByOrderByNomAsc()) {
            m.put(String.valueOf(e.getId()), e.getNom());
        }
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, String> medicaments() {
        Map<String, String> m = new LinkedHashMap<>();
        for (Medicament med : medicamentRepository.findAllByOrderByLibelleAsc()) {
            m.put(String.valueOf(med.getId()),
                    med.getLibelle() + (med.getType() == null ? "" : " — " + med.getType().getLibelle()));
        }
        return m;
    }

    @Transactional(readOnly = true)
    public List<Parametre> parametres() {
        return parametreRepository.findAllByOrderByOrdreAscIdAsc();
    }

    @Transactional(readOnly = true)
    public Erreurs validate(ConsultationSaisie s, List<MesureSaisie> mesures, Erreurs erreurs) {
        if (s.getPatientId() != null && !patientRepository.existsById(s.getPatientId())) {
            erreurs.ajouter("patientId", "Patient introuvable.");
        }
        if (s.getEtablissementId() != null && !etablissementRepository.existsById(s.getEtablissementId())) {
            erreurs.ajouter("etablissementId", "Établissement introuvable.");
        }
        if (s.getDateHeure() != null && s.getDateHeure().isAfter(LocalDateTime.now())) {
            erreurs.ajouter("dateHeure", "La consultation ne peut pas être dans le futur.");
        }
        validerMesures(mesures, erreurs);
        return erreurs;
    }

    public Consultation save(ConsultationSaisie s, List<MesureSaisie> mesures, Long medecinId) {
        Consultation c = new Consultation();
        c.setPatient(patientRepository.getReferenceById(s.getPatientId()));
        c.setMedecin(medecinRepository.getReferenceById(medecinId));
        c.setEtablissement(etablissementRepository.getReferenceById(s.getEtablissementId()));
        c.setDateHeure(s.getDateHeure());

        Map<Long, BigDecimal> valeurs = valeurs(mesures);
        for (Parametre type : parametres()) {
            BigDecimal v = valeurs.get(type.getId());
            if (v != null) c.ajouter(new ConsultationFille(type, v));
        }
        return repository.save(c);
    }

    @Transactional(readOnly = true)
    public Erreurs validerOrdonnance(Consultation consultation, OrdonnanceSaisie s, List<LigneSaisie> lignes,
                                     Erreurs erreurs) {
        if (consultation.getOrdonnance() != null) {
            erreurs.ajouter("Cette consultation a déjà une ordonnance.");
        }
        if (s.getDateHeure() != null) {
            if (s.getDateHeure().isAfter(LocalDateTime.now())) {
                erreurs.ajouter("dateHeure", "L'ordonnance ne peut pas être dans le futur.");
            } else if (s.getDateHeure().isBefore(consultation.getDateHeure())) {
                erreurs.ajouter("dateHeure", "L'ordonnance ne peut pas être antérieure à la consultation.");
            }
        }
        if (lignes.isEmpty()) {
            erreurs.ajouter("Ajouter au moins un médicament.");
        }
        for (int i = 0; i < lignes.size(); i++) {
            LigneSaisie l = lignes.get(i);
            String n = "Médicament " + (i + 1) + " : ";
            if (l.getMedicamentId() == null) {
                erreurs.ajouter(n + "choisir un médicament.");
            } else if (!medicamentRepository.existsById(l.getMedicamentId())) {
                erreurs.ajouter(n + "médicament introuvable.");
            }
            if (l.getPosologie() == null || l.getPosologie().isBlank()) {
                erreurs.ajouter(n + "la posologie est obligatoire.");
            } else if (l.getPosologie().length() > POSOLOGIE_MAX) {
                erreurs.ajouter(n + "la posologie fait " + POSOLOGIE_MAX + " caractères au maximum.");
            }
            if (l.getNbJours() == null || l.getNbJours() < 1 || l.getNbJours() > JOURS_MAX) {
                erreurs.ajouter(n + "le nombre de jours doit être entre 1 et " + JOURS_MAX + ".");
            }
        }
        return erreurs;
    }

    public Ordonnance enregistrerOrdonnance(Long consultationId, OrdonnanceSaisie s, List<LigneSaisie> lignes,
                                            Long medecinId) {
        Consultation c = repository.findById(consultationId).orElseThrow();
        Ordonnance o = new Ordonnance();
        o.setMedecin(medecinRepository.getReferenceById(medecinId));
        o.setDateHeure(s.getDateHeure());
        for (LigneSaisie l : lignes) {
            LigneOrdonnance ligne = new LigneOrdonnance();
            ligne.setMedicament(medicamentRepository.getReferenceById(l.getMedicamentId()));
            ligne.setPosologie(l.getPosologie().strip());
            ligne.setNbJours(l.getNbJours());
            o.ajouter(ligne);
        }
        c.setOrdonnance(o);
        return repository.save(c).getOrdonnance();
    }

    public void deleteByPatient(Long patientId) {
        repository.deleteAll(repository.findByPatientId(patientId));
    }

    private void validerMesures(List<MesureSaisie> mesures, Erreurs erreurs) {
        Map<Long, BigDecimal> valeurs = valeurs(mesures);
        Map<String, BigDecimal> parCode = new HashMap<>();

        for (Parametre type : parametres()) {
            BigDecimal v = valeurs.remove(type.getId());
            if (v == null) {
                if (type.isObligatoire()) erreurs.ajouter(type.getCode(), type.getLibelle() + " est obligatoire.");
                continue;
            }
            if (v.compareTo(type.getValeurMin()) < 0 || v.compareTo(type.getValeurMax()) > 0) {
                erreurs.ajouter(type.getCode(), type.getLibelle() + " doit être entre "
                        + Parametre.court(type.getValeurMin()) + " et "
                        + Parametre.court(type.getValeurMax()) + " " + type.getUnite() + ".");
            } else if (v.stripTrailingZeros().scale() > type.getDecimales()) {
                erreurs.ajouter(type.getCode(), type.getDecimales() == 0
                        ? type.getLibelle() + " doit être un nombre entier."
                        : type.getLibelle() + " : " + type.getDecimales() + " chiffre(s) après la virgule au maximum.");
            }
            parCode.put(type.getCode(), v);
        }
        if (!valeurs.isEmpty()) {
            erreurs.ajouter("Paramètre inconnu (id=" + valeurs.keySet() + ").");
        }

        BigDecimal systolique = parCode.get(Parametre.TENSION_SYSTOLIQUE);
        BigDecimal diastolique = parCode.get(Parametre.TENSION_DIASTOLIQUE);
        if (systolique != null && diastolique != null && diastolique.compareTo(systolique) >= 0) {
            erreurs.ajouter(Parametre.TENSION_DIASTOLIQUE,
                    "La tension diastolique doit être inférieure à la systolique.");
        }
    }

    private static Map<Long, BigDecimal> valeurs(List<MesureSaisie> mesures) {
        Map<Long, BigDecimal> valeurs = new HashMap<>();
        for (MesureSaisie m : mesures) {
            if (m.getParametreId() != null && m.getValeur() != null) valeurs.put(m.getParametreId(), m.getValeur());
        }
        return valeurs;
    }
}
