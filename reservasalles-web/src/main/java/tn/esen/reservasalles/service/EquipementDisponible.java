package tn.esen.reservasalles.service;

import tn.esen.reservasalles.model.Equipement;

/** Un équipement et la quantité encore libre sur un créneau donné (pour le formulaire de réservation). */
public class EquipementDisponible {

    private final Equipement equipement;
    private final int disponible;

    public EquipementDisponible(Equipement equipement, int disponible) {
        this.equipement = equipement;
        this.disponible = disponible;
    }

    public Equipement getEquipement() {
        return equipement;
    }

    public int getDisponible() {
        return disponible;
    }
}
