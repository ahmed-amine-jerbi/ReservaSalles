package tn.esen.reservasalles.stats.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esen.reservasalles.stats.dto.EquipementPopulaire;
import tn.esen.reservasalles.stats.dto.OccupationSalle;
import tn.esen.reservasalles.stats.dto.SalleLibre;
import tn.esen.reservasalles.stats.model.Reservation;
import tn.esen.reservasalles.stats.model.Salle;
import tn.esen.reservasalles.stats.repository.LigneEquipementRepository;
import tn.esen.reservasalles.stats.repository.ReservationRepository;
import tn.esen.reservasalles.stats.repository.SalleRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculs des statistiques. Spring crée une seule instance (@Service) et lui injecte
 * les repositories par le constructeur. readOnly = true : aucune écriture possible.
 */
@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    /** Les salles sont ouvertes de 8 h à 20 h, comme dans l'application web. */
    private static final int HEURES_OUVERTURE_PAR_JOUR = 12;

    private final SalleRepository salleRepository;
    private final ReservationRepository reservationRepository;
    private final LigneEquipementRepository ligneEquipementRepository;

    public StatistiquesService(SalleRepository salleRepository, ReservationRepository reservationRepository,
                               LigneEquipementRepository ligneEquipementRepository) {
        this.salleRepository = salleRepository;
        this.reservationRepository = reservationRepository;
        this.ligneEquipementRepository = ligneEquipementRepository;
    }

    /**
     * Taux d'occupation de chaque salle active entre du et au (inclus) :
     * heures confirmées sur la période / heures d'ouverture de la période.
     */
    public List<OccupationSalle> occupation(LocalDate du, LocalDate au) {
        LocalDateTime debutPeriode = du.atStartOfDay();
        LocalDateTime finPeriode = au.plusDays(1).atStartOfDay();
        long jours = ChronoUnit.DAYS.between(du, au) + 1;
        double heuresOuvertes = jours * HEURES_OUVERTURE_PAR_JOUR;

        // Minutes réservées par salle (une réservation à cheval sur la période n'est comptée qu'en partie).
        Map<Long, Long> minutesParSalle = new HashMap<>();
        for (Reservation r : reservationRepository.confirmeesSurPeriode(debutPeriode, finPeriode)) {
            LocalDateTime debut = r.getDebut().isBefore(debutPeriode) ? debutPeriode : r.getDebut();
            LocalDateTime fin = r.getFin().isAfter(finPeriode) ? finPeriode : r.getFin();
            minutesParSalle.merge(r.getSalle().getId(), Duration.between(debut, fin).toMinutes(), Long::sum);
        }

        List<OccupationSalle> resultat = new ArrayList<>();
        for (Salle salle : salleRepository.findByActiveTrueOrderByNom()) {
            double heures = minutesParSalle.getOrDefault(salle.getId(), 0L) / 60.0;
            double taux = arrondir(heures * 100 / heuresOuvertes);
            resultat.add(new OccupationSalle(salle.getId(), salle.getNom(), arrondir(heures), heuresOuvertes, taux));
        }
        // Les salles les plus occupées en premier.
        resultat.sort((a, b) -> Double.compare(b.tauxOccupation(), a.tauxOccupation()));
        return resultat;
    }

    public List<EquipementPopulaire> equipementsPopulaires(int limite) {
        return ligneEquipementRepository.plusDemandes(PageRequest.of(0, limite));
    }

    public List<SalleLibre> sallesLibres(LocalDateTime debut, LocalDateTime fin, int capacite) {
        return salleRepository.rechercherLibres(debut, fin, capacite).stream().map(SalleLibre::depuis).toList();
    }

    private static double arrondir(double valeur) {
        return Math.round(valeur * 10) / 10.0;
    }
}
