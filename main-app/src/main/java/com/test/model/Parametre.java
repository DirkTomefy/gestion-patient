package com.test.model;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "parametre")
public class Parametre implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "consultation_id", nullable = false, unique = true)
    private Consultation consultation;

    @Column(nullable = false)
    private Integer pouls;

    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(name = "tension_systolique", nullable = false, precision = 3, scale = 1)
    private BigDecimal tensionSystolique;

    @Column(name = "tension_diastolique", nullable = false, precision = 3, scale = 1)
    private BigDecimal tensionDiastolique;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal poids;

    public Parametre() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Consultation getConsultation() { return consultation; }
    public void setConsultation(Consultation consultation) { this.consultation = consultation; }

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

    public String getTension() {
        return court(tensionSystolique) + "/" + court(tensionDiastolique);
    }

    private static String court(BigDecimal valeur) {
        return valeur == null ? "" : valeur.stripTrailingZeros().toPlainString();
    }
}
