package com.test.form;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ConsultationSaisie {
    private Long patientId;
    private Long etablissementId;
    private LocalDateTime dateHeure;
    private Integer pouls;
    private BigDecimal temperature;
    private BigDecimal tensionSystolique;
    private BigDecimal tensionDiastolique;
    private BigDecimal poids;

    public ConsultationSaisie() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Long etablissementId) { this.etablissementId = etablissementId; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public Integer getPouls() { return pouls; }
    public void setPouls(Integer pouls) { this.pouls = pouls; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public BigDecimal getTensionSystolique() { return tensionSystolique; }
    public void setTensionSystolique(BigDecimal tensionSystolique) { this.tensionSystolique = tensionSystolique; }

    public BigDecimal getTensionDiastolique() { return tensionDiastolique; }
    public void setTensionDiastolique(BigDecimal tensionDiastolique) { this.tensionDiastolique = tensionDiastolique; }

    public BigDecimal getPoids() { return poids; }
    public void setPoids(BigDecimal poids) { this.poids = poids; }
}
