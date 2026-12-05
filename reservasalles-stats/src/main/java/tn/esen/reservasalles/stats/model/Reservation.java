package tn.esen.reservasalles.stats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "reservation")
public class Reservation {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salle_id")
    private Salle salle;

    private LocalDateTime debut;
    private LocalDateTime fin;

    /** EN_ATTENTE, CONFIRMEE, REFUSEE ou ANNULEE (texte, comme dans la base). */
    private String statut;

    protected Reservation() {
    }

    public Long getId() { return id; }
    public Salle getSalle() { return salle; }
    public LocalDateTime getDebut() { return debut; }
    public LocalDateTime getFin() { return fin; }
    public String getStatut() { return statut; }
}
