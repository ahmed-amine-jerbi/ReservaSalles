package tn.esen.reservasalles.service;

import tn.esen.reservasalles.model.Salle;

import java.time.LocalTime;
import java.util.List;

/**
 * État d'une salle à un instant donné, pour le tableau d'affichage de la page de connexion :
 * « Libre jusqu'à 10:00 », « Occupée jusqu'à 12:00 » ou « Fermée ».
 */
public class EtatSalle {

    private final Salle salle;
    private final boolean ouverte;
    private final boolean libre;
    private final LocalTime jusqua;

    private EtatSalle(Salle salle, boolean ouverte, boolean libre, LocalTime jusqua) {
        this.salle = salle;
        this.ouverte = ouverte;
        this.libre = libre;
        this.jusqua = jusqua;
    }

    /**
     * Calcule l'état de la salle à l'heure donnée, à partir des blocs de son planning du jour.
     * Seuls les blocs occupés comptent : entre deux, la salle est libre.
     */
    public static EtatSalle calculer(Salle salle, List<BlocPlanning> blocs, LocalTime heure) {
        if (heure.isBefore(Creneau.OUVERTURE) || !heure.isBefore(Creneau.FERMETURE)) {
            return new EtatSalle(salle, false, false, null);
        }
        LocalTime prochaineReservation = Creneau.FERMETURE;
        for (BlocPlanning bloc : blocs) {
            if (bloc.isLibre()) {
                continue;
            }
            boolean enCours = !heure.isBefore(bloc.getDebut()) && heure.isBefore(bloc.getFin());
            if (enCours) {
                return new EtatSalle(salle, true, false, bloc.getFin());
            }
            // Les blocs sont triés : le premier qui commence après "heure" est la prochaine réservation.
            if (bloc.getDebut().isAfter(heure) && bloc.getDebut().isBefore(prochaineReservation)) {
                prochaineReservation = bloc.getDebut();
            }
        }
        return new EtatSalle(salle, true, true, prochaineReservation);
    }

    public Salle getSalle() { return salle; }
    public boolean isOuverte() { return ouverte; }
    public boolean isLibre() { return libre; }
    public LocalTime getJusqua() { return jusqua; }
}
