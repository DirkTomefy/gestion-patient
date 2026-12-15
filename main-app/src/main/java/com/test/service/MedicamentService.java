package com.test.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.form.MedicamentSaisie;
import com.test.model.Medicament;
import com.test.repository.MedicamentRepository;
import com.test.view.Erreurs;

@Service("medicamentService")
@Transactional
public class MedicamentService {
    private final MedicamentRepository repository;

    @Autowired
    public MedicamentService(MedicamentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Medicament> findAll() {
        return repository.findAllByOrderByLibelleAsc();
    }

    @Transactional(readOnly = true)
    public Medicament findById(Long id) {
        return id == null ? null : repository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public long nombrePrescriptions(Long id) {
        return repository.nombrePrescriptions(id);
    }

    @Transactional(readOnly = true)
    public Erreurs validate(MedicamentSaisie s, Erreurs erreurs) {
        if (s.getId() != null && !repository.existsById(s.getId())) {
            erreurs.ajouter("Médicament introuvable (id=" + s.getId() + ").");
            return erreurs;
        }
        String libelle = s.getLibelle();
        if (libelle != null && !libelle.isBlank()) {
            boolean doublon = s.getId() == null
                    ? repository.existsByLibelleIgnoreCase(libelle)
                    : repository.existsByLibelleIgnoreCaseAndIdNot(libelle, s.getId());
            if (doublon) erreurs.ajouter("libelle", "Ce médicament existe déjà.");
        }
        return erreurs;
    }

    public Medicament save(MedicamentSaisie s) {
        Medicament m = s.getId() == null ? new Medicament() : repository.getReferenceById(s.getId());
        m.setLibelle(s.getLibelle());
        return repository.save(m);
    }

    public Erreurs delete(Long id) {
        Erreurs erreurs = new Erreurs();
        long n = repository.nombrePrescriptions(id);
        if (n > 0) {
            erreurs.ajouter("Suppression impossible : ce médicament figure dans " + n + " ordonnance(s).");
            return erreurs;
        }
        repository.deleteById(id);
        return erreurs;
    }
}
