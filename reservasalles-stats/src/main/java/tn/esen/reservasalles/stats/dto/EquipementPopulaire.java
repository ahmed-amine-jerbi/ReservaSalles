package tn.esen.reservasalles.stats.dto;

/** Ligne du classement des équipements (sérialisée en JSON par Spring). */
public record EquipementPopulaire(Long equipementId, String equipement, long quantiteDemandee,
                                  long nombreReservations) {
}
