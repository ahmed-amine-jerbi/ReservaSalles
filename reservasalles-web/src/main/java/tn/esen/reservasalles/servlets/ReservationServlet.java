package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.ReservationService;

import java.io.IOException;

/** « Mes réservations » : liste et annulation (profil Utilisateur). */
@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {

    private final ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long utilisateurId = Vues.utilisateur(req).getId();
        req.setAttribute("reservations", reservationService.listerPourUtilisateur(utilisateurId));
        Vues.afficher(req, resp, "reservations/liste");
    }

    /** Annulation d'une réservation, puis redirect vers la liste (Post-Redirect-Get). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long reservationId = Parametres.identifiant(req, "id");
            reservationService.annuler(reservationId, Vues.utilisateur(req).getId());
            Vues.succes(req, "Réservation annulée.");
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
        }
        Vues.rediriger(req, resp, "/reservations");
    }
}
