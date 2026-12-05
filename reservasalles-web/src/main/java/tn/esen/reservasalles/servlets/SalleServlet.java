package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.service.Creneau;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.SalleService;

import java.io.IOException;
import java.time.LocalDate;

/** Recherche des salles libres sur un créneau (profil Utilisateur). */
@WebServlet("/salles")
public class SalleServlet extends HttpServlet {

    private final SalleService salleService = new SalleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Valeurs du formulaire : celles reçues, ou des valeurs par défaut (demain, 9h-11h).
        // Le lien « Réserver de nouveau » envoie l'horaire et les participants sans la date :
        // le formulaire est pré-rempli, l'utilisateur choisit le jour puis lance la recherche.
        boolean rechercheLancee = req.getParameter("date") != null;
        req.setAttribute("date", rechercheLancee ? Parametres.texte(req, "date") : LocalDate.now().plusDays(1));
        req.setAttribute("debut", valeur(req, "debut", "09:00"));
        req.setAttribute("fin", valeur(req, "fin", "11:00"));
        req.setAttribute("participants", valeur(req, "participants", "1"));

        if (rechercheLancee) {
            try {
                Creneau creneau = new Creneau(Parametres.date(req, "date"),
                        Parametres.heure(req, "debut"), Parametres.heure(req, "fin"));
                int participants = Parametres.entier(req, "participants", 1);
                req.setAttribute("salles", salleService.rechercherLibres(creneau, participants));
            } catch (RegleMetierException e) {
                req.setAttribute("erreur", e.getMessage());
            }
        }
        Vues.afficher(req, resp, "salles/recherche");
    }

    private static String valeur(HttpServletRequest req, String nom, String parDefaut) {
        String valeur = Parametres.texte(req, nom);
        return valeur == null || valeur.isEmpty() ? parDefaut : valeur;
    }
}
