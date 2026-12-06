package com.test.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.test.model.Patient;

public record PatientEvent(String action, Long patientId, String nom, String prenom, String date) {
    public static final String CREATION = "CREATION";
    public static final String MODIFICATION = "MODIFICATION";
    public static final String SUPPRESSION = "SUPPRESSION";

    public static PatientEvent de(String action, Patient p) {
        return new PatientEvent(action, p.getId(), p.getNom(), p.getPrenom(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
    }
}
