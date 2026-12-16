package com.test.form;

import java.time.LocalDateTime;

public class OrdonnanceSaisie {
    private Long consultationId;
    private LocalDateTime dateHeure;

    public OrdonnanceSaisie() {}

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
}
