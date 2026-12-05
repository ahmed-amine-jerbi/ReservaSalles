package tn.esen.reservasalles.stats.dto;

import tn.esen.reservasalles.stats.model.Salle;

/** Salle libre sur un créneau (réponse JSON de /api/salles/libres). */
public record SalleLibre(Long id, String nom, String batiment, int capacite) {

    public static SalleLibre depuis(Salle salle) {
        return new SalleLibre(salle.getId(), salle.getNom(), salle.getBatiment(), salle.getCapacite());
    }
}
