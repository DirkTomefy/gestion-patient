package com.test.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "menu_dynamique")
public class MenuDynamique implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(length = 255)
    private String href;

    @Column(length = 40)
    private String icone;

    @Column(nullable = false)
    private int niveau = 1;

    @Column(nullable = false)
    private int ordre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmenu_parent")
    private MenuDynamique parent;

    public MenuDynamique() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }

    public int getNiveau() { return niveau; }
    public void setNiveau(int niveau) { this.niveau = niveau; }

    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }

    public MenuDynamique getParent() { return parent; }
    public void setParent(MenuDynamique parent) { this.parent = parent; }

    public Long getIdParent() { return parent == null ? null : parent.getId(); }
}
