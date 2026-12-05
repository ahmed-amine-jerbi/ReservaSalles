package tn.esen.reservasalles.stats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Vue en lecture seule de la table salle (créée et remplie par l'application web).
 * @Immutable : Hibernate n'enverra jamais d'UPDATE pour cette entité.
 * Seules les colonnes utiles aux statistiques sont mappées.
 */
@Entity
@Immutable
@Table(name = "salle")
public class Salle {

    @Id
    private Long id;
    private String nom;
    private String batiment;
    private int capacite;
    private boolean active;

    protected Salle() {
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getBatiment() { return batiment; }
    public int getCapacite() { return capacite; }
    public boolean isActive() { return active; }
}
