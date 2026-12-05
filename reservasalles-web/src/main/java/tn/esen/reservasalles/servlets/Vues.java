package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Petites méthodes communes aux Servlets :
 * afficher une JSP (forward), rediriger après un POST, et gérer les messages « flash ».
 */
public final class Vues {

    private Vues() {
    }

    /**
     * Forward vers /WEB-INF/views/{vue}.jsp.
     * Avant cela, le message flash éventuel passe de la session à la requête :
     * il ne s'affiche qu'une seule fois.
     */
    public static void afficher(HttpServletRequest req, HttpServletResponse resp, String vue)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            transfererFlash(session, req, "succes");
            transfererFlash(session, req, "erreur");
        }
        req.getRequestDispatcher("/WEB-INF/views/" + vue + ".jsp").forward(req, resp);
    }

    /** Redirect (motif Post-Redirect-Get) : le navigateur refait un GET sur chemin. */
    public static void rediriger(HttpServletRequest req, HttpServletResponse resp, String chemin)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + chemin);
    }

    /** Message de réussite à afficher sur la prochaine page. */
    public static void succes(HttpServletRequest req, String message) {
        req.getSession().setAttribute("succes", message);
    }

    /** Message d'erreur à afficher sur la prochaine page. */
    public static void erreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("erreur", message);
    }

    /** Une date en toutes lettres, ex. "mardi 12 janvier 2027". */
    public static String jourEnTexte(LocalDate jour) {
        return jour.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH) + " "
                + jour.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH));
    }

    public static UtilisateurConnecte utilisateur(HttpServletRequest req) {
        return (UtilisateurConnecte) req.getSession().getAttribute("utilisateur");
    }

    private static void transfererFlash(HttpSession session, HttpServletRequest req, String cle) {
        Object message = session.getAttribute(cle);
        if (message != null) {
            // Un message posé par la Servlet pour CETTE page reste prioritaire.
            if (req.getAttribute(cle) == null) {
                req.setAttribute(cle, message);
            }
            session.removeAttribute(cle);
        }
    }
}
