package com.test.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.test.model.Patient;

public class PatientEvent {
    public static final String CREATION = "CREATION";
    public static final String MODIFICATION = "MODIFICATION";
    public static final String SUPPRESSION = "SUPPRESSION";

    private final String action;
    private final Long patientId;
    private final String nom;
    private final String prenom;
    private final String date;

    public PatientEvent(String action, Patient patient) {
        this.action = action;
        this.patientId = patient.getId();
        this.nom = patient.getNom();
        this.prenom = patient.getPrenom();
        this.date = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

    public String getAction() { return action; }

    public Long getPatientId() { return patientId; }

    public String getNom() { return nom; }

    public String getPrenom() { return prenom; }

    public String getDate() { return date; }

    @Override
    public String toString() {
        return action + " patient " + patientId + " (" + nom + " " + prenom + ") " + date;
    }
}
