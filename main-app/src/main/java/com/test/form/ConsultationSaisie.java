package com.test.form;

import java.time.LocalDateTime;

public class ConsultationSaisie {
    private Long patientId;
    private Long etablissementId;
    private LocalDateTime dateHeure;

    public ConsultationSaisie() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Long etablissementId) { this.etablissementId = etablissementId; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
}
