package tn.esen.reservasalles.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.model.StatutReservation;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.ReservationService;
import tn.esen.reservasalles.servlets.Parametres;
import tn.esen.reservasalles.servlets.Vues;

import java.io.IOException;

/** Traitement des demandes : liste filtrée par statut, validation et refus (profil Administrateur). */
@WebServlet("/admin/reservations")
public class AdminReservationServlet extends HttpServlet {

    private final ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Par défaut, on montre les demandes en attente ; "TOUS" affiche tout.
        String filtre = Parametres.texte(req, "statut");
        if (filtre.isEmpty()) {
            filtre = StatutReservation.EN_ATTENTE.name();
        }
        StatutReservation statut = null;
        if (!filtre.equals("TOUS")) {
            try {
                statut = StatutReservation.valueOf(filtre);
            } catch (IllegalArgumentException e) {
                filtre = "TOUS";
            }
        }
        req.setAttribute("filtre", filtre);
        req.setAttribute("statuts", StatutReservation.values());
        req.setAttribute("reservations", reservationService.listerParStatut(statut));
        Vues.afficher(req, resp, "admin/reservations");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = Parametres.texte(req, "action");
        try {
            Long id = Parametres.identifiant(req, "id");
            if (action.equals("valider")) {
                reservationService.valider(id);
                Vues.succes(req, "Réservation confirmée.");
            } else if (action.equals("refuser")) {
                reservationService.refuser(id);
                Vues.succes(req, "Réservation refusée.");
            }
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
        }
        Vues.rediriger(req, resp, "/admin/reservations");
    }
}
