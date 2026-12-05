package tn.esen.reservasalles.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.model.Role;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.UtilisateurService;
import tn.esen.reservasalles.servlets.Parametres;
import tn.esen.reservasalles.servlets.Vues;

import java.io.IOException;

/** Gestion des comptes : création, activation, changement de rôle (profil Administrateur). */
@WebServlet("/admin/utilisateurs")
public class AdminUtilisateurServlet extends HttpServlet {

    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("utilisateurs", utilisateurService.lister());
        req.setAttribute("roles", Role.values());
        Vues.afficher(req, resp, "admin/utilisateurs");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = Parametres.texte(req, "action");
        Long adminId = Vues.utilisateur(req).getId();
        try {
            switch (action) {
                case "creer" -> {
                    utilisateurService.creer(
                            Parametres.texte(req, "nom"),
                            Parametres.texte(req, "prenom"),
                            Parametres.texte(req, "email"),
                            req.getParameter("motDePasse"),
                            lireRole(req));
                    Vues.succes(req, "Compte créé.");
                }
                case "activer" -> {
                    utilisateurService.changerActif(Parametres.identifiant(req, "id"), adminId);
                    Vues.succes(req, "Compte modifié.");
                }
                case "role" -> {
                    utilisateurService.changerRole(Parametres.identifiant(req, "id"), adminId);
                    Vues.succes(req, "Rôle modifié.");
                }
                default -> Vues.erreur(req, "Action inconnue.");
            }
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
        }
        Vues.rediriger(req, resp, "/admin/utilisateurs");
    }

    private static Role lireRole(HttpServletRequest req) {
        try {
            return Role.valueOf(Parametres.texte(req, "role"));
        } catch (IllegalArgumentException e) {
            return null; // le service répondra « Choisissez un rôle. »
        }
    }
}
