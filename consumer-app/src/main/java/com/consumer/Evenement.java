package com.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Evenement(String action, Long patientId, String nom, String prenom, String date) {
}
