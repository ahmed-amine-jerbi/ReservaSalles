package tn.esen.reservasalles.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.reservasalles.model.Equipement;
import tn.esen.reservasalles.service.EquipementService;
import tn.esen.reservasalles.service.IntrouvableException;
import tn.esen.reservasalles.service.RegleMetierException;
import tn.esen.reservasalles.servlets.Parametres;
import tn.esen.reservasalles.servlets.Vues;

import java.io.IOException;

/** Gestion du matériel et de son stock (profil Administrateur). */
@WebServlet("/admin/equipements")
public class AdminEquipementServlet extends HttpServlet {

    private final EquipementService equipementService = new EquipementService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long idAModifier = Parametres.identifiant(req, "modifier");
            if (idAModifier != null) {
                req.setAttribute("equipementAModifier", equipementService.trouver(idAModifier));
            }
        } catch (RegleMetierException | IntrouvableException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.setAttribute("equipements", equipementService.lister());
        Vues.afficher(req, resp, "admin/equipements");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = Parametres.texte(req, "action");
        try {
            switch (action) {
                case "creer" -> {
                    Equipement equipement = equipementService.creer(lireFormulaire(req));
                    Vues.succes(req, "« " + equipement.getNom() + " » ajouté.");
                }
                case "modifier" -> {
                    Equipement equipement = equipementService.modifier(
                            Parametres.identifiant(req, "id"), lireFormulaire(req));
                    Vues.succes(req, "« " + equipement.getNom() + " » modifié.");
                }
                case "supprimer" -> {
                    equipementService.supprimer(Parametres.identifiant(req, "id"));
                    Vues.succes(req, "Équipement supprimé.");
                }
                default -> Vues.erreur(req, "Action inconnue.");
            }
        } catch (RegleMetierException | IntrouvableException e) {
            Vues.erreur(req, e.getMessage());
        }
        Vues.rediriger(req, resp, "/admin/equipements");
    }

    private static Equipement lireFormulaire(HttpServletRequest req) {
        Equipement equipement = new Equipement();
        equipement.setNom(Parametres.texte(req, "nom"));
        equipement.setDescription(Parametres.texte(req, "description"));
        equipement.setQuantiteTotale(Parametres.entier(req, "quantiteTotale", -1));
        return equipement;
    }
}
