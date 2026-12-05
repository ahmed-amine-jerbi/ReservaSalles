package tn.esen.reservasalles.stats.dto;

/** Taux d'occupation d'une salle sur une période : heures réservées / heures d'ouverture. */
public record OccupationSalle(Long salleId, String salle, double heuresReservees, double heuresOuvertes,
                              double tauxOccupation) {
}
