package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.service.Creneau;
import tn.esen.reservasalles.service.EquipementService;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.ReservationService;
import tn.esen.reservasalles.service.SalleService;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Formulaire de réservation d'une salle sur un créneau, avec le matériel souhaité.
 * GET : affiche le formulaire. POST : crée la demande (statut EN_ATTENTE).
 */
@WebServlet("/reservations/nouvelle")
public class NouvelleReservationServlet extends HttpServlet {

    private static final String PREFIXE_QUANTITE = "qte_";

    private final SalleService salleService = new SalleService();
    private final EquipementService equipementService = new EquipementService();
    private final ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            afficherFormulaire(req, resp);
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
            Vues.rediriger(req, resp, "/salles");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            reservationService.creer(
                    Vues.utilisateur(req).getId(),
                    Parametres.identifiant(req, "salleId"),
                    lireCreneau(req),
                    Parametres.entier(req, "participants", 0),
                    Parametres.texte(req, "motif"),
                    lireQuantites(req));
            Vues.succes(req, "Demande envoyée : elle attend la validation d'un administrateur.");
            Vues.rediriger(req, resp, "/reservations");
        } catch (RegleMetierException | IntrouvableException e) {
            // Rien n'a été enregistré (rollback) : on réaffiche le formulaire avec l'erreur
            // et les valeurs saisies (elles sont relues dans ${param...} par la JSP).
            req.setAttribute("erreur", e.getMessage());
            try {
                afficherFormulaire(req, resp);
            } catch (RegleMetierException | IntrouvableException e2) {
                Vues.erreur(req, e.getMessage());
                Vues.rediriger(req, resp, "/salles");
            }
        }
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Creneau creneau = lireCreneau(req);
        req.setAttribute("salle", salleService.trouver(Parametres.identifiant(req, "salleId")));
        req.setAttribute("equipements", equipementService.disponibilites(creneau));
        req.setAttribute("jourTexte", Vues.jourEnTexte(creneau.getDebut().toLocalDate()));
        Vues.afficher(req, resp, "reservations/formulaire");
    }

    private static Creneau lireCreneau(HttpServletRequest req) {
        return new Creneau(Parametres.date(req, "date"), Parametres.heure(req, "debut"), Parametres.heure(req, "fin"));
    }

    /** Lit les champs qte_{idEquipement} du formulaire. */
    private static Map<Long, Integer> lireQuantites(HttpServletRequest req) {
        Map<Long, Integer> quantites = new HashMap<>();
        for (String nom : Collections.list(req.getParameterNames())) {
            if (nom.startsWith(PREFIXE_QUANTITE)) {
                try {
                    Long equipementId = Long.valueOf(nom.substring(PREFIXE_QUANTITE.length()));
                    quantites.put(equipementId, Parametres.entier(req, nom, 0));
                } catch (NumberFormatException e) {
                    throw new RegleMetierException("Équipement invalide.");
                }
            }
        }
        return quantites;
    }
}
