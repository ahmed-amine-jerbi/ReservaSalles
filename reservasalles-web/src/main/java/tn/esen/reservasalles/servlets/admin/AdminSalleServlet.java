package tn.esen.reservasalles.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.model.Salle;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.service.SalleService;
import tn.esen.reservasalles.servlets.Parametres;
import tn.esen.reservasalles.servlets.Vues;

import java.io.IOException;
import java.util.List;

/** Gestion des salles : liste, ajout, modification, activation, suppression (profil Administrateur). */
@WebServlet("/admin/salles")
public class AdminSalleServlet extends HttpServlet {

    private final SalleService salleService = new SalleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // ?modifier=3 pré-remplit le formulaire avec la salle 3.
        try {
            Long idAModifier = Parametres.identifiant(req, "modifier");
            if (idAModifier != null) {
                req.setAttribute("salleAModifier", salleService.trouver(idAModifier));
            }
        } catch (RegleMetierException | IntrouvableException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        List<Salle> salles = salleService.lister();
        req.setAttribute("salles", salles);
        // Bâtiments déjà connus, sans doublon : suggestions du champ « Bâtiment »
        req.setAttribute("batiments", salles.stream().map(Salle::getBatiment).distinct().sorted().toList());
        Vues.afficher(req, resp, "admin/salles");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = Parametres.texte(req, "action");
        try {
            switch (action) {
                case "creer" -> {
                    Salle salle = salleService.creer(lireFormulaire(req));
                    Vues.succes(req, "Salle « " + salle.getNom() + " » ajoutée.");
                }
                case "modifier" -> {
                    Salle salle = salleService.modifier(Parametres.identifiant(req, "id"), lireFormulaire(req));
                    Vues.succes(req, "Salle « " + salle.getNom() + " » modifiée.");
                }
                case "activer" -> {
                    salleService.changerActive(Parametres.identifiant(req, "id"));
                    Vues.succes(req, "Disponibilité de la salle modifiée.");
                }
                case "supprimer" -> {
                    salleService.supprimer(Parametres.identifiant(req, "id"));
                    Vues.succes(req, "Salle supprimée.");
                }
                default -> Vues.erreur(req, "Action inconnue.");
            }
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
        }
        Vues.rediriger(req, resp, "/admin/salles");
    }

    private static Salle lireFormulaire(HttpServletRequest req) {
        Salle salle = new Salle();
        salle.setNom(Parametres.texte(req, "nom"));
        salle.setBatiment(Parametres.texte(req, "batiment"));
        salle.setCapacite(Parametres.entier(req, "capacite", 0));
        salle.setDescription(Parametres.texte(req, "description"));
        salle.setActive(req.getParameter("active") != null); // case à cocher : absente si non cochée
        return salle;
    }
}
