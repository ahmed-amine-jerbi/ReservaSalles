package tn.esen.reservasalles.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Un créneau horaire [debut, fin[ dans une même journée, pendant les heures d'ouverture.
 * Le constructeur vérifie les règles : un objet Creneau est donc toujours valide.
 */
public class Creneau {

    public static final LocalTime OUVERTURE = LocalTime.of(8, 0);
    public static final LocalTime FERMETURE = LocalTime.of(20, 0);

    private final LocalDateTime debut;
    private final LocalDateTime fin;

    public Creneau(LocalDate jour, LocalTime heureDebut, LocalTime heureFin) {
        if (jour == null || heureDebut == null || heureFin == null) {
            throw new RegleMetierException("Indiquez la date, l'heure de début et l'heure de fin.");
        }
        if (!heureFin.isAfter(heureDebut)) {
            throw new RegleMetierException("L'heure de fin doit être après l'heure de début.");
        }
        if (heureDebut.isBefore(OUVERTURE) || heureFin.isAfter(FERMETURE)) {
            throw new RegleMetierException("Les salles sont ouvertes de " + OUVERTURE + " à " + FERMETURE + ".");
        }
        this.debut = jour.atTime(heureDebut);
        this.fin = jour.atTime(heureFin);
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public LocalDateTime getFin() {
        return fin;
    }
}
