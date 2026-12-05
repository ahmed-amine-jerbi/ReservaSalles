package tn.esen.reservasalles.dao;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.model.Utilisateur;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données des utilisateurs.
 * Les DAO reçoivent l'EntityManager de la couche métier : c'est elle qui décide
 * de l'ouverture de l'EntityManager et de la transaction.
 */
public class UtilisateurDao {

    private static final UtilisateurDao INSTANCE = new UtilisateurDao();

    private UtilisateurDao() {
    }

    public static UtilisateurDao getInstance() {
        return INSTANCE;
    }

    /** Requête JPQL paramétrée : le paramètre :email empêche l'injection SQL. */
    public Optional<Utilisateur> trouverParEmail(EntityManager em, String email) {
        return em.createQuery(
                        "SELECT u FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)", Utilisateur.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst();
    }

    public Utilisateur trouverParId(EntityManager em, Long id) {
        return em.find(Utilisateur.class, id);
    }

    public List<Utilisateur> listerTous(EntityManager em) {
        return em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.nom, u.prenom", Utilisateur.class)
                .getResultList();
    }

    public void ajouter(EntityManager em, Utilisateur utilisateur) {
        em.persist(utilisateur);
    }
}
