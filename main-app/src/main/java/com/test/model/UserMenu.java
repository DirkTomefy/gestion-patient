package com.test.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_menu")
public class UserMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idmenu", nullable = false)
    private MenuDynamique menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idrole")
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idutilisateur")
    private Utilisateur utilisateur;

    public UserMenu() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MenuDynamique getMenu() { return menu; }
    public void setMenu(MenuDynamique menu) { this.menu = menu; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}
