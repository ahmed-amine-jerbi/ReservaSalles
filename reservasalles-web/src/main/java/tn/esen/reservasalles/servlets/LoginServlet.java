package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.esen.reservasalles.model.Utilisateur;
import tn.esen.reservasalles.service.AuthService;
import tn.esen.reservasalles.service.PlanningService;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final int DUREE_SESSION_SECONDES = 30 * 60;

    // Le service ne garde aucune donnée d'utilisateur : il peut être partagé entre les requêtes.
    private final AuthService authService = new AuthService();
    private final PlanningService planningService = new PlanningService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("utilisateur") != null) {
            Vues.rediriger(req, resp, "/");
            return;
        }
        afficherConnexion(req, resp);
    }

    /** La page de connexion montre aussi le tableau des salles « en ce moment ». */
    private void afficherConnexion(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("tableau", planningService.tableauDesSalles());
        req.setAttribute("heure", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        Vues.afficher(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Parametres.texte(req, "email");
        String motDePasse = req.getParameter("motDePasse");

        Optional<Utilisateur> utilisateur = authService.connecter(email, motDePasse);
        if (utilisateur.isEmpty()) {
            // Rien n'a été écrit : on réaffiche le formulaire (forward) avec l'email déjà saisi.
            req.setAttribute("erreur", "Email ou mot de passe incorrect.");
            req.setAttribute("email", email);
            afficherConnexion(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        req.changeSessionId(); // nouvel identifiant de session : protège contre la fixation de session
        session.setAttribute("utilisateur", new UtilisateurConnecte(utilisateur.get()));
        session.setMaxInactiveInterval(DUREE_SESSION_SECONDES);

        // Retour à la page qui avait été demandée avant la connexion (posée par AuthFilter), sinon l'accueil.
        String pageDemandee = (String) session.getAttribute(AuthFilter.PAGE_DEMANDEE);
        session.removeAttribute(AuthFilter.PAGE_DEMANDEE);
        Vues.rediriger(req, resp, pageDemandee != null ? pageDemandee : "/");
    }
}
