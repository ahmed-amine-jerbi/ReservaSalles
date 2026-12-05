package tn.esen.reservasalles.service;

import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.dao.ReservationDao;
import tn.esen.reservasalles.dao.SalleDao;
import tn.esen.reservasalles.model.Reservation;
import tn.esen.reservasalles.model.Salle;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Planning d'une journée : pour chaque salle active, la suite des créneaux occupés et libres
 * entre l'ouverture (8 h) et la fermeture (20 h).
 */
public class PlanningService {

    /** On ne propose pas les trous de moins de 30 minutes. */
    private static final Duration CRENEAU_LIBRE_MIN = Duration.ofMinutes(30);
    /** Un clic sur un créneau libre propose au plus 2 h de réservation. */
    private static final Duration DUREE_PROPOSEE = Duration.ofHours(2);

    private final SalleDao salleDao = SalleDao.getInstance();
    private final ReservationDao reservationDao = ReservationDao.getInstance();

    public List<LignePlanning> planning(LocalDate jour) {
        LocalDateTime ouverture = jour.atTime(Creneau.OUVERTURE);
        LocalDateTime fermeture = jour.atTime(Creneau.FERMETURE);
        LocalDateTime maintenant = LocalDateTime.now();

        return JpaUtil.lecture(em -> {
            List<Reservation> reservations = reservationDao.listerActivesSurPeriode(em, ouverture, fermeture);
            List<LignePlanning> lignes = new ArrayList<>();

            for (Salle salle : salleDao.listerActives(em)) {
                List<BlocPlanning> blocs = new ArrayList<>();
                LocalTime curseur = Creneau.OUVERTURE; // fin du dernier bloc placé

                // Les réservations arrivent triées par heure de début.
                for (Reservation r : reservations) {
                    if (!r.getSalle().getId().equals(salle.getId())) {
                        continue;
                    }
                    LocalTime debut = r.getDebut().toLocalTime();
                    LocalTime fin = r.getFin().toLocalTime();
                    ajouterLibre(blocs, jour, curseur, debut, maintenant);
                    blocs.add(BlocPlanning.occupe(debut, fin, r));
                    curseur = fin;
                }
                ajouterLibre(blocs, jour, curseur, Creneau.FERMETURE, maintenant);
                lignes.add(new LignePlanning(salle, blocs));
            }
            return lignes;
        });
    }

    /**
     * Tableau d'affichage « en ce moment » : l'état de chaque salle active, regroupé par bâtiment.
     * TreeMap : les bâtiments sont triés par nom (Bâtiment A, B, C...).
     */
    public Map<String, List<EtatSalle>> tableauDesSalles() {
        LocalDateTime maintenant = LocalDateTime.now();
        Map<String, List<EtatSalle>> parBatiment = new TreeMap<>();
        for (LignePlanning ligne : planning(maintenant.toLocalDate())) {
            EtatSalle etat = EtatSalle.calculer(ligne.getSalle(), ligne.getBlocs(), maintenant.toLocalTime());
            parBatiment.computeIfAbsent(ligne.getSalle().getBatiment(), b -> new ArrayList<>()).add(etat);
        }
        return parBatiment;
    }

    /** Ajoute le créneau libre [debut, fin[ s'il est assez long. */
    private void ajouterLibre(List<BlocPlanning> blocs, LocalDate jour, LocalTime debut, LocalTime fin,
                              LocalDateTime maintenant) {
        if (Duration.between(debut, fin).compareTo(CRENEAU_LIBRE_MIN) < 0) {
            return;
        }
        boolean reservable = jour.atTime(debut).isAfter(maintenant);
        LocalTime finProposee = debut.plus(DUREE_PROPOSEE).isBefore(fin) ? debut.plus(DUREE_PROPOSEE) : fin;
        blocs.add(BlocPlanning.libre(debut, fin, reservable, finProposee));
    }
}
