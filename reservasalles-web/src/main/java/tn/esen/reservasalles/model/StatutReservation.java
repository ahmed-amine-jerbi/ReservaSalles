package tn.esen.reservasalles.model;

import java.util.List;

/**
 * Cycle de vie d'une réservation :
 * EN_ATTENTE -> CONFIRMEE ou REFUSEE (par l'administrateur),
 * EN_ATTENTE ou CONFIRMEE -> ANNULEE (par l'utilisateur, avant le début du créneau).
 */
public enum StatutReservation {
    EN_ATTENTE("En attente"),
    CONFIRMEE("Confirmée"),
    REFUSEE("Refusée"),
    ANNULEE("Annulée");

    /** Texte affiché dans les pages : ${reservation.statut.libelle}. */
    private final String libelle;

    StatutReservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Statuts qui occupent le créneau : une demande en attente bloque déjà la salle. */
    public static List<StatutReservation> bloquants() {
        return List.of(EN_ATTENTE, CONFIRMEE);
    }
}
