package com.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Evenement {
    private String action;
    private Long patientId;
    private String nom;
    private String prenom;
    private String date;

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    @Override
    public String toString() {
        return action + " patient " + patientId + " (" + nom + " " + prenom + ") " + date;
    }
}
