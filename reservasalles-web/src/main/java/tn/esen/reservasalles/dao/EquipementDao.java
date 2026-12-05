package tn.esen.reservasalles.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import tn.esen.reservasalles.model.Equipement;
import tn.esen.reservasalles.model.StatutReservation;

import java.time.LocalDateTime;
import java.util.List;

public class EquipementDao {

    private static final EquipementDao INSTANCE = new EquipementDao();

    private EquipementDao() {
    }

    public static EquipementDao getInstance() {
        return INSTANCE;
    }

    public Equipement trouverParId(EntityManager em, Long id) {
        return em.find(Equipement.class, id);
    }

    /** Verrouille l'équipement pendant la transaction (même raison que pour la salle). */
    public Equipement trouverEtVerrouiller(EntityManager em, Long id) {
        return em.find(Equipement.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Equipement> listerTous(EntityManager em) {
        return em.createQuery("SELECT e FROM Equipement e ORDER BY e.nom", Equipement.class).getResultList();
    }

    /**
     * Quantité d'un équipement déjà prise par les réservations actives qui chevauchent [debut, fin[.
     * Requête JPQL avec jointure entre LigneEquipement et Reservation.
     */
    public int quantiteReservee(EntityManager em, Long equipementId, LocalDateTime debut, LocalDateTime fin) {
        Long total = em.createQuery(
                        "SELECT COALESCE(SUM(l.quantite), 0) FROM LigneEquipement l "
                                + "JOIN l.reservation r "
                                + "WHERE l.equipement.id = :equipementId AND r.statut IN :statuts "
                                + "AND r.debut < :fin AND r.fin > :debut", Long.class)
                .setParameter("equipementId", equipementId)
                .setParameter("statuts", StatutReservation.bloquants())
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
        return total.intValue();
    }

    public boolean nomExiste(EntityManager em, String nom, Long idAExclure) {
        Long nombre = em.createQuery(
                        "SELECT COUNT(e) FROM Equipement e WHERE LOWER(e.nom) = LOWER(:nom) AND e.id <> :id",
                        Long.class)
                .setParameter("nom", nom)
                .setParameter("id", idAExclure == null ? -1L : idAExclure)
                .getSingleResult();
        return nombre > 0;
    }

    public boolean estUtilise(EntityManager em, Long equipementId) {
        Long nombre = em.createQuery(
                        "SELECT COUNT(l) FROM LigneEquipement l WHERE l.equipement.id = :id", Long.class)
                .setParameter("id", equipementId)
                .getSingleResult();
        return nombre > 0;
    }

    public void ajouter(EntityManager em, Equipement equipement) {
        em.persist(equipement);
    }

    public void supprimer(EntityManager em, Equipement equipement) {
        em.remove(equipement);
    }
}
