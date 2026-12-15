package com.test.form;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.test.model.Consultation;
import com.test.model.Patient;

public class FichePatientApi {
    private final Patient patient;
    private final List<Consultation> consultations;

    public FichePatientApi(Patient patient, List<Consultation> consultations) {
        this.patient = patient;
        this.consultations = consultations;
    }

    public Patient getPatient() { return patient; }

    @JsonIgnoreProperties("patient")
    public List<Consultation> getConsultations() { return consultations; }
}
