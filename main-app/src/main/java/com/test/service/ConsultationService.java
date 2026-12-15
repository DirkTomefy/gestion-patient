package com.test.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.form.ConsultationSaisie;
import com.test.form.LigneSaisie;
import com.test.model.Consultation;
import com.test.model.Etablissement;
import com.test.model.LigneOrdonnance;
import com.test.model.Medicament;
import com.test.model.Ordonnance;
import com.test.model.Parametre;
import com.test.model.Patient;
import com.test.repository.ConsultationRepository;
import com.test.repository.EtablissementRepository;
import com.test.repository.MedecinRepository;
import com.test.repository.MedicamentRepository;
import com.test.repository.PatientRepository;
import com.test.view.Erreurs;

@Service("consultationService")
@Transactional
public class ConsultationService {
    public static final int POULS_MIN = 20;
    public static final int POULS_MAX = 250;
    public static final BigDecimal TEMPERATURE_MIN = new BigDecimal("30.0");
    public static final BigDecimal TEMPERATURE_MAX = new BigDecimal("45.0");
    public static final BigDecimal SYSTOLIQUE_MIN = new BigDecimal("5.0");
    public static final BigDecimal SYSTOLIQUE_MAX = new BigDecimal("30.0");
    public static final BigDecimal DIASTOLIQUE_MIN = new BigDecimal("2.0");
    public static final BigDecimal DIASTOLIQUE_MAX = new BigDecimal("20.0");
    public static final BigDecimal POIDS_MIN = new BigDecimal("0.5");
    public static final BigDecimal POIDS_MAX = new BigDecimal("500.0");
    public static final int JOURS_MAX = 365;
    public static final int POSOLOGIE_MAX = 255;

    private final ConsultationRepository repository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final EtablissementRepository etablissementRepository;
    private final MedicamentRepository medicamentRepository;

    @Autowired
    public ConsultationService(ConsultationRepository repository,
                               PatientRepository patientRepository,
                               MedecinRepository medecinRepository,
                               EtablissementRepository etablissementRepository,
                               MedicamentRepository medicamentRepository) {
        this.repository = repository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
        this.etablissementRepository = etablissementRepository;
        this.medicamentRepository = medicamentRepository;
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
            m.put(String.valueOf(med.getId()), med.getLibelle());
        }
        return m;
    }

    @Transactional(readOnly = true)
    public Erreurs validate(ConsultationSaisie s, List<LigneSaisie> lignes, Erreurs erreurs) {
        if (s.getPatientId() != null && !patientRepository.existsById(s.getPatientId())) {
            erreurs.ajouter("patientId", "Patient introuvable.");
        }
        if (s.getEtablissementId() != null && !etablissementRepository.existsById(s.getEtablissementId())) {
            erreurs.ajouter("etablissementId", "Établissement introuvable.");
        }
        if (s.getDateHeure() != null && s.getDateHeure().isAfter(LocalDateTime.now())) {
            erreurs.ajouter("dateHeure", "La consultation ne peut pas être dans le futur.");
        }
        entre(erreurs, "pouls", "Le pouls", s.getPouls(), POULS_MIN, POULS_MAX, "battements/min");
        entre(erreurs, "temperature", "La température", s.getTemperature(), TEMPERATURE_MIN, TEMPERATURE_MAX, "°C");
        entre(erreurs, "tensionSystolique", "La tension systolique", s.getTensionSystolique(),
                SYSTOLIQUE_MIN, SYSTOLIQUE_MAX, "cmHg");
        entre(erreurs, "tensionDiastolique", "La tension diastolique", s.getTensionDiastolique(),
                DIASTOLIQUE_MIN, DIASTOLIQUE_MAX, "cmHg");
        if (s.getTensionSystolique() != null && s.getTensionDiastolique() != null
                && s.getTensionDiastolique().compareTo(s.getTensionSystolique()) >= 0) {
            erreurs.ajouter("tensionDiastolique", "La tension diastolique doit être inférieure à la systolique.");
        }
        entre(erreurs, "poids", "Le poids", s.getPoids(), POIDS_MIN, POIDS_MAX, "kg");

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

    public Consultation save(ConsultationSaisie s, List<LigneSaisie> lignes, Long medecinId) {
        Consultation c = new Consultation();
        c.setPatient(patientRepository.getReferenceById(s.getPatientId()));
        c.setMedecin(medecinRepository.getReferenceById(medecinId));
        c.setEtablissement(etablissementRepository.getReferenceById(s.getEtablissementId()));
        c.setDateHeure(s.getDateHeure());

        Parametre p = new Parametre();
        p.setPouls(s.getPouls());
        p.setTemperature(s.getTemperature());
        p.setTensionSystolique(s.getTensionSystolique());
        p.setTensionDiastolique(s.getTensionDiastolique());
        p.setPoids(s.getPoids());
        c.setParametre(p);

        if (!lignes.isEmpty()) {
            Ordonnance o = new Ordonnance();
            for (LigneSaisie l : lignes) {
                LigneOrdonnance ligne = new LigneOrdonnance();
                ligne.setMedicament(medicamentRepository.getReferenceById(l.getMedicamentId()));
                ligne.setPosologie(l.getPosologie().strip());
                ligne.setNbJours(l.getNbJours());
                o.ajouter(ligne);
            }
            c.setOrdonnance(o);
        }
        return repository.save(c);
    }

    public void deleteByPatient(Long patientId) {
        repository.deleteAll(repository.findByPatientId(patientId));
    }

    private static <T extends Comparable<T>> void entre(Erreurs erreurs, String champ, String libelle,
                                                       T valeur, T min, T max, String unite) {
        if (valeur != null && (valeur.compareTo(min) < 0 || valeur.compareTo(max) > 0)) {
            erreurs.ajouter(champ, libelle + " doit être entre " + min + " et " + max + " " + unite + ".");
        }
    }
}
