package com.test.model;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "consultation_fille",
        uniqueConstraints = @UniqueConstraint(columnNames = {"consultation_id", "parametre_id"}))
public class ConsultationFille implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "parametre_id", nullable = false)
    private Parametre parametre;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal valeur;

    public ConsultationFille() {}

    public ConsultationFille(Parametre parametre, BigDecimal valeur) {
        this.parametre = parametre;
        this.valeur = valeur;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @JsonIgnore
    public Consultation getConsultation() { return consultation; }
    public void setConsultation(Consultation consultation) { this.consultation = consultation; }

    public Parametre getParametre() { return parametre; }
    public void setParametre(Parametre parametre) { this.parametre = parametre; }

    public BigDecimal getValeur() { return valeur; }
    public void setValeur(BigDecimal valeur) { this.valeur = valeur; }

    @JsonIgnore
    public String getCode() {
        return parametre == null ? null : parametre.getCode();
    }

    public String getTexte() {
        if (valeur == null) return "";
        return Parametre.court(valeur) + (parametre == null ? "" : " " + parametre.getUnite());
    }
}
