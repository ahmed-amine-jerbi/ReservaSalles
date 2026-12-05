package tn.esen.reservasalles.dao;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.model.Reservation;
import tn.esen.reservasalles.model.StatutReservation;

import java.time.LocalDateTime;
import java.util.List;

public class ReservationDao {

    private static final ReservationDao INSTANCE = new ReservationDao();

    private ReservationDao() {
    }

    public static ReservationDao getInstance() {
        return INSTANCE;
    }

    /*
     * Les relations sont en chargement paresseux (LAZY). Les JSP s'affichent après la fermeture
     * de l'EntityManager : les requêtes destinées à l'affichage chargent donc tout de suite
     * (JOIN FETCH) la salle, l'utilisateur et les équipements.
     */
    private static final String SELECT_AVEC_DETAILS =
            "SELECT DISTINCT r FROM Reservation r "
                    + "JOIN FETCH r.salle "
                    + "JOIN FETCH r.utilisateur "
                    + "LEFT JOIN FETCH r.lignes l "
                    + "LEFT JOIN FETCH l.equipement ";

    public Reservation trouverParId(EntityManager em, Long id) {
        return em.find(Reservation.class, id);
    }

    /** Nombre de réservations actives de la salle qui chevauchent [debut, fin[. */
    public long compterChevauchements(EntityManager em, Long salleId, LocalDateTime debut, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT COUNT(r) FROM Reservation r "
                                + "WHERE r.salle.id = :salleId AND r.statut IN :statuts "
                                + "AND r.debut < :fin AND r.fin > :debut", Long.class)
                .setParameter("salleId", salleId)
                .setParameter("statuts", StatutReservation.bloquants())
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
    }

    /** Nombre de réservations dans un statut (ex. les demandes en attente, pour le menu). */
    public long compterParStatut(EntityManager em, StatutReservation statut) {
        return em.createQuery("SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut", Long.class)
                .setParameter("statut", statut)
                .getSingleResult();
    }

    /** Réservations d'un utilisateur, les plus récentes d'abord. */
    public List<Reservation> listerParUtilisateur(EntityManager em, Long utilisateurId) {
        return em.createQuery(SELECT_AVEC_DETAILS
                        + "WHERE r.utilisateur.id = :utilisateurId ORDER BY r.debut DESC", Reservation.class)
                .setParameter("utilisateurId", utilisateurId)
                .getResultList();
    }

    /** Toutes les réservations, ou seulement celles d'un statut si statut n'est pas null. */
    public List<Reservation> listerParStatut(EntityManager em, StatutReservation statut) {
        if (statut == null) {
            return em.createQuery(SELECT_AVEC_DETAILS + "ORDER BY r.debut DESC", Reservation.class)
                    .getResultList();
        }
        return em.createQuery(SELECT_AVEC_DETAILS
                        + "WHERE r.statut = :statut ORDER BY r.debut", Reservation.class)
                .setParameter("statut", statut)
                .getResultList();
    }

    /** Réservations actives (en attente ou confirmées) qui touchent [debut, fin[, avec leur salle et demandeur. */
    public List<Reservation> listerActivesSurPeriode(EntityManager em, LocalDateTime debut, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT r FROM Reservation r JOIN FETCH r.salle JOIN FETCH r.utilisateur "
                                + "WHERE r.statut IN :statuts AND r.debut < :fin AND r.fin > :debut "
                                + "ORDER BY r.debut", Reservation.class)
                .setParameter("statuts", StatutReservation.bloquants())
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    public void ajouter(EntityManager em, Reservation reservation) {
        em.persist(reservation);
    }
}
