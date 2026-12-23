package com.test.form;

import java.time.LocalDate;

import com.test.model.Patient;

public class PatientResumeApi {
    private final Long id;
    private final String nom;
    private final String prenom;
    private final String sexe;
    private final LocalDate dateNaissance;
    private final String cin;
    private final long nbConsultations;

    public PatientResumeApi(Patient patient, long nbConsultations) {
        this.id = patient.getId();
        this.nom = patient.getNom();
        this.prenom = patient.getPrenom();
        this.sexe = patient.getSexe();
        this.dateNaissance = patient.getDateNaissance();
        this.cin = patient.getCin();
        this.nbConsultations = nbConsultations;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getSexe() { return sexe; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public String getCin() { return cin; }
    public long getNbConsultations() { return nbConsultations; }
}
