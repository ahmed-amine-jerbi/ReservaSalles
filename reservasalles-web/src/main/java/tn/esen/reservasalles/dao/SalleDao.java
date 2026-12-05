package tn.esen.reservasalles.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import tn.esen.reservasalles.model.Salle;
import tn.esen.reservasalles.model.StatutReservation;

import java.time.LocalDateTime;
import java.util.List;

public class SalleDao {

    private static final SalleDao INSTANCE = new SalleDao();

    private SalleDao() {
    }

    public static SalleDao getInstance() {
        return INSTANCE;
    }

    public Salle trouverParId(EntityManager em, Long id) {
        return em.find(Salle.class, id);
    }

    /**
     * Lit la salle en la verrouillant (SELECT ... FOR UPDATE) jusqu'à la fin de la transaction.
     * Deux réservations simultanées de la même salle sont ainsi traitées l'une après l'autre,
     * et le contrôle de chevauchement reste juste.
     */
    public Salle trouverEtVerrouiller(EntityManager em, Long id) {
        return em.find(Salle.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Salle> listerToutes(EntityManager em) {
        return em.createQuery("SELECT s FROM Salle s ORDER BY s.nom", Salle.class).getResultList();
    }

    public List<Salle> listerActives(EntityManager em) {
        return em.createQuery("SELECT s FROM Salle s WHERE s.active = true ORDER BY s.nom", Salle.class)
                .getResultList();
    }

    public boolean nomExiste(EntityManager em, String nom, Long idAExclure) {
        Long nombre = em.createQuery(
                        "SELECT COUNT(s) FROM Salle s WHERE LOWER(s.nom) = LOWER(:nom) AND s.id <> :id", Long.class)
                .setParameter("nom", nom)
                .setParameter("id", idAExclure == null ? -1L : idAExclure)
                .getSingleResult();
        return nombre > 0;
    }

    /**
     * Salles actives, assez grandes, sans réservation active qui chevauche [debut, fin[.
     * Deux créneaux se chevauchent si l'un commence avant la fin de l'autre et inversement.
     */
    public List<Salle> rechercherLibres(EntityManager em, LocalDateTime debut, LocalDateTime fin,
                                        int capaciteMin) {
        return em.createQuery(
                        "SELECT s FROM Salle s "
                                + "WHERE s.active = true AND s.capacite >= :capacite "
                                + "AND NOT EXISTS (SELECT r FROM Reservation r "
                                + "                WHERE r.salle = s AND r.statut IN :statuts "
                                + "                AND r.debut < :fin AND r.fin > :debut) "
                                + "ORDER BY s.capacite, s.nom", Salle.class)
                .setParameter("capacite", capaciteMin)
                .setParameter("statuts", StatutReservation.bloquants())
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    public boolean aDesReservations(EntityManager em, Long salleId) {
        Long nombre = em.createQuery(
                        "SELECT COUNT(r) FROM Reservation r WHERE r.salle.id = :salleId", Long.class)
                .setParameter("salleId", salleId)
                .getSingleResult();
        return nombre > 0;
    }

    public void ajouter(EntityManager em, Salle salle) {
        em.persist(salle);
    }

    public void supprimer(EntityManager em, Salle salle) {
        em.remove(salle);
    }
}
