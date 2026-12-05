package tn.esen.reservasalles.stats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esen.reservasalles.stats.model.Reservation;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Réservations confirmées qui touchent la période [debut, fin[, avec leur salle (JOIN FETCH). */
    @Query("SELECT r FROM Reservation r JOIN FETCH r.salle "
            + "WHERE r.statut = 'CONFIRMEE' AND r.debut < :fin AND r.fin > :debut")
    List<Reservation> confirmeesSurPeriode(@Param("debut") LocalDateTime debut,
                                           @Param("fin") LocalDateTime fin);
}
