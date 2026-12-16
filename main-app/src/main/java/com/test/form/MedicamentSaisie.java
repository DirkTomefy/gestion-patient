package com.test.form;

public class MedicamentSaisie {
    private Long id;
    private String libelle;
    private Long typeId;

    public MedicamentSaisie() {}

    public MedicamentSaisie(Long id, String libelle, Long typeId) {
        this.id = id;
        this.libelle = libelle;
        this.typeId = typeId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public Long getTypeId() { return typeId; }
    public void setTypeId(Long typeId) { this.typeId = typeId; }
}
