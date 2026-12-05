package tn.esen.reservasalles.servlets;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.esen.reservasalles.service.ReservationService;

import java.io.IOException;

/**
 * Filtre d'authentification et de contrôle des rôles, appliqué à toutes les URL (voir web.xml).
 *
 * - /login et /static/* : accessibles à tous ;
 * - toute autre page : il faut être connecté, sinon redirection vers /login ;
 * - /admin/* et l'API REST /api/* : réservés au rôle ADMINISTRATEUR, sinon erreur 403.
 *
 * Pour l'API, on répond en JSON (401 / 403) au lieu de rediriger vers une page HTML.
 */
public class AuthFilter implements Filter {

    /** Attribut de session : la page à ouvrir après la connexion. */
    public static final String PAGE_DEMANDEE = "pageDemandee";

    private final ReservationService reservationService = new ReservationService();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String chemin = req.getRequestURI().substring(req.getContextPath().length());
        if (chemin.equals("/login") || chemin.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        UtilisateurConnecte utilisateur =
                session == null ? null : (UtilisateurConnecte) session.getAttribute("utilisateur");
        boolean api = chemin.startsWith("/api/");

        if (utilisateur == null) {
            if (api) {
                repondreJson(resp, HttpServletResponse.SC_UNAUTHORIZED, "Authentification requise.");
            } else {
                // On retient la page demandée : après la connexion, LoginServlet y renvoie.
                // Seulement pour un GET (on ne rejoue jamais un POST) et en gardant le chemin
                // interne à l'application (jamais une adresse externe).
                if ("GET".equals(req.getMethod()) && !chemin.isEmpty() && !chemin.equals("/")) {
                    String requete = req.getQueryString();
                    req.getSession().setAttribute(PAGE_DEMANDEE, requete == null ? chemin : chemin + "?" + requete);
                }
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        boolean reserveAdmin = api || chemin.startsWith("/admin/");
        if (reserveAdmin && !utilisateur.isAdmin()) {
            if (api) {
                repondreJson(resp, HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            } else {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }

        // Menu de l'administrateur : nombre de demandes en attente, affiché à côté de « Demandes ».
        if (utilisateur.isAdmin() && !api) {
            req.setAttribute("nbEnAttente", reservationService.compterEnAttente());
        }

        chain.doFilter(request, response); // laisser passer
    }

    private static void repondreJson(HttpServletResponse resp, int code, String message) throws IOException {
        resp.setStatus(code);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"erreur\":\"" + message + "\"}");
    }
}
