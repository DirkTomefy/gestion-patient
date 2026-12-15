package com.test.form;

import java.math.BigDecimal;

public class MesureSaisie {
    private Long parametreId;
    private BigDecimal valeur;

    public MesureSaisie() {}

    public MesureSaisie(Long parametreId) {
        this.parametreId = parametreId;
    }

    public Long getParametreId() { return parametreId; }
    public void setParametreId(Long parametreId) { this.parametreId = parametreId; }

    public BigDecimal getValeur() { return valeur; }
    public void setValeur(BigDecimal valeur) { this.valeur = valeur; }
}
