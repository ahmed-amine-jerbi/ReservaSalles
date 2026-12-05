package tn.esen.reservasalles.stats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "ligne_equipement")
public class LigneEquipement {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipement_id")
    private Equipement equipement;

    private int quantite;

    protected LigneEquipement() {
    }

    public Long getId() { return id; }
    public Reservation getReservation() { return reservation; }
    public Equipement getEquipement() { return equipement; }
    public int getQuantite() { return quantite; }
}
