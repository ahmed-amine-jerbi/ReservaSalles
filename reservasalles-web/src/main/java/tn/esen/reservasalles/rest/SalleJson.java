package tn.esen.reservasalles.rest;

import tn.esen.reservasalles.model.Salle;

/**
 * Représentation JSON d'une salle pour l'API REST.
 * On n'expose pas directement l'entité : le format de l'API reste stable même si l'entité change.
 */
public class SalleJson {

    private Long id;
    private String nom;
    private String batiment;
    private int capacite;
    private String description;
    private boolean active = true;

    public SalleJson() {
    }

    public static SalleJson depuis(Salle salle) {
        SalleJson json = new SalleJson();
        json.id = salle.getId();
        json.nom = salle.getNom();
        json.batiment = salle.getBatiment();
        json.capacite = salle.getCapacite();
        json.description = salle.getDescription();
        json.active = salle.isActive();
        return json;
    }

    public Salle versSalle() {
        Salle salle = new Salle();
        salle.setNom(nom);
        salle.setBatiment(batiment);
        salle.setCapacite(capacite);
        salle.setDescription(description);
        salle.setActive(active);
        return salle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getBatiment() { return batiment; }
    public void setBatiment(String batiment) { this.batiment = batiment; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
