package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.service.PlanningService;
import tn.esen.reservasalles.service.RegleMetierException;

import java.io.IOException;
import java.time.LocalDate;

/** Planning visuel d'une journée, pour les deux profils : /planning?date=2027-01-12 */
@WebServlet("/planning")
public class PlanningServlet extends HttpServlet {

    private final PlanningService planningService = new PlanningService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate jour;
        try {
            jour = Parametres.date(req, "date");
        } catch (RegleMetierException e) {
            jour = null;
            req.setAttribute("erreur", e.getMessage());
        }
        if (jour == null) {
            jour = LocalDate.now();
        }

        req.setAttribute("jour", jour);
        req.setAttribute("jourPrecedent", jour.minusDays(1));
        req.setAttribute("jourSuivant", jour.plusDays(1));
        req.setAttribute("aujourdHui", LocalDate.now());
        req.setAttribute("jourTexte", Vues.jourEnTexte(jour));   // ex. "mardi 12 janvier 2027"
        req.setAttribute("estAujourdHui", jour.equals(LocalDate.now()));
        req.setAttribute("lignes", planningService.planning(jour));
        Vues.afficher(req, resp, "planning");
    }
}
