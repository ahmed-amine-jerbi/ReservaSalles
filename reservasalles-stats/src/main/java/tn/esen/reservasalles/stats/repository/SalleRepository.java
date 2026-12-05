package tn.esen.reservasalles.stats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esen.reservasalles.stats.model.Salle;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA écrit l'implémentation de cette interface au démarrage :
 * findAll(), findById()... sont fournis par JpaRepository.
 */
public interface SalleRepository extends JpaRepository<Salle, Long> {

    /** Requête dérivée du nom de la méthode : Spring génère le JPQL tout seul. */
    List<Salle> findByActiveTrueOrderByNom();

    /** Salles actives, assez grandes, sans réservation en attente ou confirmée qui chevauche le créneau. */
    @Query("SELECT s FROM Salle s "
            + "WHERE s.active = true AND s.capacite >= :capacite "
            + "AND NOT EXISTS (SELECT r FROM Reservation r "
            + "                WHERE r.salle = s AND r.statut IN ('EN_ATTENTE', 'CONFIRMEE') "
            + "                AND r.debut < :fin AND r.fin > :debut) "
            + "ORDER BY s.capacite, s.nom")
    List<Salle> rechercherLibres(@Param("debut") LocalDateTime debut,
                                 @Param("fin") LocalDateTime fin,
                                 @Param("capacite") int capacite);
}
