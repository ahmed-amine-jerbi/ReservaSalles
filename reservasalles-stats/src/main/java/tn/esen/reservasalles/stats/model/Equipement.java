package tn.esen.reservasalles.stats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "equipement")
public class Equipement {

    @Id
    private Long id;
    private String nom;

    @Column(name = "quantite_totale")
    private int quantiteTotale;

    protected Equipement() {
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public int getQuantiteTotale() { return quantiteTotale; }
}
