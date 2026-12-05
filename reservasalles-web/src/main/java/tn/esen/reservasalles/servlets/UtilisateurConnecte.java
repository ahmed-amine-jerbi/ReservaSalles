package tn.esen.reservasalles.servlets;

import tn.esen.reservasalles.model.Role;
import tn.esen.reservasalles.model.Utilisateur;

import java.io.Serializable;

/**
 * Ce qui est gardé en session pour l'utilisateur connecté.
 * On ne met pas l'entité Utilisateur en session : elle contient le hash du mot de passe,
 * qui serait lisible depuis les JSP (${sessionScope.utilisateur.motDePasse}).
 */
public class UtilisateurConnecte implements Serializable {

    private final Long id;
    private final String nomComplet;
    private final Role role;

    public UtilisateurConnecte(Utilisateur utilisateur) {
        this.id = utilisateur.getId();
        this.nomComplet = utilisateur.getNomComplet();
        this.role = utilisateur.getRole();
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == Role.ADMINISTRATEUR;
    }
}
