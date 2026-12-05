package tn.esen.reservasalles.service;

import tn.esen.reservasalles.model.Reservation;

import java.time.LocalTime;

/**
 * Un morceau de la journée d'une salle dans le planning : soit une réservation, soit un créneau libre.
 * La position (gauche) et la taille (largeur) sont en pourcentage de la journée 8 h - 20 h :
 * la JSP s'en sert directement dans le style CSS, sans aucun calcul.
 */
public class BlocPlanning {

    private final LocalTime debut;
    private final LocalTime fin;
    private final Reservation reservation;
    private final boolean reservable;
    private final LocalTime finProposee;

    private BlocPlanning(LocalTime debut, LocalTime fin, Reservation reservation, boolean reservable,
                         LocalTime finProposee) {
        this.debut = debut;
        this.fin = fin;
        this.reservation = reservation;
        this.reservable = reservable;
        this.finProposee = finProposee;
    }

    public static BlocPlanning occupe(LocalTime debut, LocalTime fin, Reservation reservation) {
        return new BlocPlanning(debut, fin, reservation, false, null);
    }

    /**
     * @param reservable  false si le créneau libre est déjà passé
     * @param finProposee fin du créneau proposé quand on clique (au plus 2 h)
     */
    public static BlocPlanning libre(LocalTime debut, LocalTime fin, boolean reservable, LocalTime finProposee) {
        return new BlocPlanning(debut, fin, null, reservable, finProposee);
    }

    public double getGauche() {
        return pourcentage(Creneau.OUVERTURE, debut);
    }

    public double getLargeur() {
        return pourcentage(debut, fin);
    }

    private static double pourcentage(LocalTime de, LocalTime a) {
        double minutesJournee = (Creneau.FERMETURE.toSecondOfDay() - Creneau.OUVERTURE.toSecondOfDay()) / 60.0;
        double minutes = (a.toSecondOfDay() - de.toSecondOfDay()) / 60.0;
        return Math.round(minutes * 10000 / minutesJournee) / 100.0;
    }

    public boolean isLibre() { return reservation == null; }
    public LocalTime getDebut() { return debut; }
    public LocalTime getFin() { return fin; }
    public Reservation getReservation() { return reservation; }
    public boolean isReservable() { return reservable; }
    public LocalTime getFinProposee() { return finProposee; }
}
