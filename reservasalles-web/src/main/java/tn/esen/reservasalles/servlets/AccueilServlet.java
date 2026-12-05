package tn.esen.reservasalles.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Page d'accueil ("" = la racine de l'application) : envoie chaque profil vers sa page principale. */
@WebServlet("")
public class AccueilServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Vues.utilisateur(req).isAdmin()) {
            Vues.rediriger(req, resp, "/admin/reservations");
        } else {
            Vues.rediriger(req, resp, "/salles");
        }
    }
}
