package tn.esen.reservasalles.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.service.RapportService;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.servlets.Parametres;
import tn.esen.reservasalles.servlets.Vues;

import java.io.IOException;
import java.time.LocalDate;

/** Rapports d'occupation, calculés par le service Spring Boot (profil Administrateur). */
@WebServlet("/admin/rapports")
public class AdminRapportServlet extends HttpServlet {

    private static final int NOMBRE_EQUIPEMENTS = 5;

    private RapportService rapportService;

    /**
     * L'adresse du service B est un paramètre de l'application, déclaré dans web.xml.
     * La variable d'environnement URL_STATS la remplace si elle existe (utilisée avec
     * Docker, où le service B s'appelle "stats" et non "localhost").
     */
    @Override
    public void init() {
        String url = System.getenv("URL_STATS");
        if (url == null || url.isBlank()) {
            url = getServletContext().getInitParameter("urlServiceStatistiques");
        }
        rapportService = new RapportService(url);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Période par défaut : le mois en cours.
        LocalDate aujourdHui = LocalDate.now();
        try {
            LocalDate du = Parametres.date(req, "du");
            LocalDate au = Parametres.date(req, "au");
            if (du == null) {
                du = aujourdHui.withDayOfMonth(1);
            }
            if (au == null) {
                au = aujourdHui.withDayOfMonth(aujourdHui.lengthOfMonth());
            }
            req.setAttribute("du", du);
            req.setAttribute("au", au);
            req.setAttribute("occupations", rapportService.occupation(du, au));
            req.setAttribute("equipementsPopulaires", rapportService.equipementsPopulaires(NOMBRE_EQUIPEMENTS));
        } catch (RegleMetierException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        Vues.afficher(req, resp, "admin/rapports");
    }
}
