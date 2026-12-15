package com.test.model;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parametre")
public class Parametre implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TENSION_SYSTOLIQUE = "TENSION_SYSTOLIQUE";
    public static final String TENSION_DIASTOLIQUE = "TENSION_DIASTOLIQUE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(nullable = false, length = 30)
    private String unite;

    @Column(length = 50)
    private String icone;

    @Column(name = "valeur_min", nullable = false, precision = 7, scale = 2)
    private BigDecimal valeurMin;

    @Column(name = "valeur_max", nullable = false, precision = 7, scale = 2)
    private BigDecimal valeurMax;

    @Column(nullable = false)
    private int decimales;

    @Column(nullable = false)
    private boolean obligatoire;

    @Column(nullable = false)
    private int ordre;

    public Parametre() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }

    public BigDecimal getValeurMin() { return valeurMin; }
    public void setValeurMin(BigDecimal valeurMin) { this.valeurMin = valeurMin; }

    public BigDecimal getValeurMax() { return valeurMax; }
    public void setValeurMax(BigDecimal valeurMax) { this.valeurMax = valeurMax; }

    public int getDecimales() { return decimales; }
    public void setDecimales(int decimales) { this.decimales = decimales; }

    public boolean isObligatoire() { return obligatoire; }
    public void setObligatoire(boolean obligatoire) { this.obligatoire = obligatoire; }

    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }

    public String getPas() {
        return decimales <= 0 ? "1" : BigDecimal.ONE.movePointLeft(decimales).toPlainString();
    }

    public static String court(BigDecimal valeur) {
        return valeur == null ? "" : valeur.stripTrailingZeros().toPlainString();
    }
}
