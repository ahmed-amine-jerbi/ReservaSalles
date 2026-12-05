package tn.esen.reservasalles.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Détient l'unique EntityManagerFactory de l'application (coûteuse à créer,
 * partageable entre threads) et fabrique les EntityManager (légers, à ne pas
 * partager entre threads : un par opération, toujours fermé).
 *
 * La fabrique est créée au démarrage et fermée à l'arrêt par servlets.JpaListener.
 */
public final class JpaUtil {

    private static final String UNITE = "reservasalles";
    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized void demarrer() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(UNITE, surcharges());
        }
    }

    public static synchronized EntityManager creerEntityManager() {
        demarrer();
        return emf.createEntityManager();
    }

    public static synchronized void arreter() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }

    /**
     * Exécute une lecture avec son propre EntityManager, fermé dans tous les cas.
     * Les lectures n'ont pas besoin de transaction.
     */
    public static <T> T lecture(Function<EntityManager, T> travail) {
        EntityManager em = creerEntityManager();
        try {
            return travail.apply(em);
        } finally {
            em.close();
        }
    }

    /**
     * Exécute un travail dans une transaction : validation (commit) si tout réussit,
     * annulation (rollback) à la moindre exception, et fermeture garantie.
     *
     * La couche métier l'utilise pour qu'une opération complète (vérifications + écritures
     * sur plusieurs entités) soit validée ou annulée d'un seul bloc.
     */
    public static <T> T dansUneTransaction(Function<EntityManager, T> travail) {
        EntityManager em = creerEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultat = travail.apply(em);
            tx.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // Les paramètres de connexion de persistence.xml peuvent être remplacés par des
    // variables d'environnement : on évite ainsi d'imposer un mot de passe écrit dans le code.
    private static Map<String, Object> surcharges() {
        Map<String, Object> proprietes = new HashMap<>();
        ajouter(proprietes, "jakarta.persistence.jdbc.url", "DB_URL");
        ajouter(proprietes, "jakarta.persistence.jdbc.user", "DB_USER");
        ajouter(proprietes, "jakarta.persistence.jdbc.password", "DB_PASSWORD");
        return proprietes;
    }

    private static void ajouter(Map<String, Object> proprietes, String cle, String variable) {
        String valeur = System.getenv(variable);
        if (valeur != null && !valeur.isBlank()) {
            proprietes.put(cle, valeur);
        }
    }
}
