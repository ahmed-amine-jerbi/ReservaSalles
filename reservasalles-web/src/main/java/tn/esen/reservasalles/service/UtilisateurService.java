package tn.esen.reservasalles.service;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.dao.UtilisateurDao;
import tn.esen.reservasalles.model.Role;
import tn.esen.reservasalles.model.Utilisateur;

import java.util.List;

/** Gestion des comptes par l'administrateur. */
public class UtilisateurService {

    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 6;

    private final UtilisateurDao utilisateurDao = UtilisateurDao.getInstance();

    public List<Utilisateur> lister() {
        return JpaUtil.lecture(utilisateurDao::listerTous);
    }

    public Utilisateur creer(String nom, String prenom, String email, String motDePasse, Role role) {
        String nomPropre = obligatoire(nom, "Le nom");
        String prenomPropre = obligatoire(prenom, "Le prénom");
        String emailPropre = obligatoire(email, "L'email").toLowerCase();
        if (!emailPropre.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new RegleMetierException("L'email n'est pas valide.");
        }
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new RegleMetierException(
                    "Le mot de passe doit contenir au moins " + LONGUEUR_MIN_MOT_DE_PASSE + " caractères.");
        }
        if (role == null) {
            throw new RegleMetierException("Choisissez un rôle.");
        }

        return JpaUtil.dansUneTransaction(em -> {
            if (utilisateurDao.trouverParEmail(em, emailPropre).isPresent()) {
                throw new RegleMetierException("Un compte existe déjà avec cet email.");
            }
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setNom(nomPropre);
            utilisateur.setPrenom(prenomPropre);
            utilisateur.setEmail(emailPropre);
            utilisateur.setMotDePasse(AuthService.hacher(motDePasse));
            utilisateur.setRole(role);
            utilisateur.setActif(true);
            utilisateurDao.ajouter(em, utilisateur);
            return utilisateur;
        });
    }

    /** Active ou désactive un compte. Un administrateur ne peut pas se désactiver lui-même. */
    public void changerActif(Long utilisateurId, Long adminConnecteId) {
        if (utilisateurId.equals(adminConnecteId)) {
            throw new RegleMetierException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        JpaUtil.dansUneTransaction(em -> {
            Utilisateur utilisateur = trouver(em, utilisateurId);
            // L'objet est "géré" par l'EntityManager : la modification est enregistrée au commit.
            utilisateur.setActif(!utilisateur.isActif());
            return null;
        });
    }

    /** Passe un compte d'utilisateur à administrateur, ou l'inverse. */
    public void changerRole(Long utilisateurId, Long adminConnecteId) {
        if (utilisateurId.equals(adminConnecteId)) {
            throw new RegleMetierException("Vous ne pouvez pas changer votre propre rôle.");
        }
        JpaUtil.dansUneTransaction(em -> {
            Utilisateur utilisateur = trouver(em, utilisateurId);
            utilisateur.setRole(utilisateur.isAdmin() ? Role.UTILISATEUR : Role.ADMINISTRATEUR);
            return null;
        });
    }

    private Utilisateur trouver(EntityManager em, Long id) {
        Utilisateur utilisateur = utilisateurDao.trouverParId(em, id);
        if (utilisateur == null) {
            throw new IntrouvableException("Utilisateur introuvable.");
        }
        return utilisateur;
    }

    private static String obligatoire(String valeur, String libelle) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(libelle + " est obligatoire.");
        }
        return valeur.trim();
    }
}
