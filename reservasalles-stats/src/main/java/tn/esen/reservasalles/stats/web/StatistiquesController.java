package tn.esen.reservasalles.stats.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tn.esen.reservasalles.stats.dto.EquipementPopulaire;
import tn.esen.reservasalles.stats.dto.OccupationSalle;
import tn.esen.reservasalles.stats.dto.SalleLibre;
import tn.esen.reservasalles.stats.service.StatistiquesService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Les trois points d'accès REST en lecture du service B.
 * @RestController : les objets renvoyés sont convertis en JSON automatiquement.
 *
 *   GET /api/stats/occupation?du=2027-01-01&au=2027-01-31
 *   GET /api/stats/equipements-populaires?limite=5
 *   GET /api/salles/libres?debut=2027-01-12T09:00&fin=2027-01-12T11:00&capacite=20
 */
@RestController
@RequestMapping("/api")
public class StatistiquesController {

    private static final int LIMITE_MAX = 50;

    private final StatistiquesService statistiquesService;

    public StatistiquesController(StatistiquesService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    /** Sans paramètres : le mois en cours. */
    @GetMapping("/stats/occupation")
    public List<OccupationSalle> occupation(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate debut = du != null ? du : aujourdHui.withDayOfMonth(1);
        LocalDate fin = au != null ? au : aujourdHui.withDayOfMonth(aujourdHui.lengthOfMonth());
        if (fin.isBefore(debut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date 'au' doit suivre la date 'du'.");
        }
        return statistiquesService.occupation(debut, fin);
    }

    @GetMapping("/stats/equipements-populaires")
    public List<EquipementPopulaire> equipementsPopulaires(@RequestParam(defaultValue = "5") int limite) {
        if (limite < 1 || limite > LIMITE_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La limite doit être entre 1 et " + LIMITE_MAX + ".");
        }
        return statistiquesService.equipementsPopulaires(limite);
    }

    @GetMapping("/salles/libres")
    public List<SalleLibre> sallesLibres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin,
            @RequestParam(defaultValue = "1") int capacite) {
        if (!fin.isAfter(debut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fin doit être après le début.");
        }
        return statistiquesService.sallesLibres(debut, fin, capacite);
    }
}
