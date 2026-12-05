package tn.esen.reservasalles.service;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.dao.SalleDao;
import tn.esen.reservasalles.model.Salle;

import java.util.List;

/** Recherche de salles libres et gestion des salles (administrateur et API REST). */
public class SalleService {

    private final SalleDao salleDao = SalleDao.getInstance();

    public List<Salle> lister() {
        return JpaUtil.lecture(salleDao::listerToutes);
    }

    public Salle trouver(Long id) {
        return JpaUtil.lecture(em -> trouver(em, id));
    }

    /** Salles actives, d'au moins capaciteMin places, libres sur tout le créneau. */
    public List<Salle> rechercherLibres(Creneau creneau, int capaciteMin) {
        if (capaciteMin < 1) {
            throw new RegleMetierException("Le nombre de participants doit être au moins 1.");
        }
        return JpaUtil.lecture(em -> salleDao.rechercherLibres(em, creneau.getDebut(), creneau.getFin(), capaciteMin));
    }

    /** Crée une salle à partir des valeurs saisies. */
    public Salle creer(Salle donnees) {
        verifier(donnees);
        return JpaUtil.dansUneTransaction(em -> {
            verifierNomUnique(em, donnees.getNom(), null);
            Salle salle = new Salle();
            copier(donnees, salle);
            salleDao.ajouter(em, salle);
            return salle;
        });
    }

    public Salle modifier(Long id, Salle donnees) {
        verifier(donnees);
        return JpaUtil.dansUneTransaction(em -> {
            Salle salle = trouver(em, id);
            verifierNomUnique(em, donnees.getNom(), id);
            copier(donnees, salle);
            return salle;
        });
    }

    /** Active ou désactive une salle (une salle désactivée ne peut plus être réservée). */
    public void changerActive(Long id) {
        JpaUtil.dansUneTransaction(em -> {
            Salle salle = trouver(em, id);
            salle.setActive(!salle.isActive());
            return null;
        });
    }

    /** Supprime une salle, seulement si elle n'a jamais été réservée (sinon on garde l'historique). */
    public void supprimer(Long id) {
        JpaUtil.dansUneTransaction(em -> {
            Salle salle = trouver(em, id);
            if (salleDao.aDesReservations(em, id)) {
                throw new RegleMetierException(
                        "La salle « " + salle.getNom() + " » a des réservations : désactivez-la plutôt.");
            }
            salleDao.supprimer(em, salle);
            return null;
        });
    }

    private Salle trouver(EntityManager em, Long id) {
        Salle salle = id == null ? null : salleDao.trouverParId(em, id);
        if (salle == null) {
            throw new IntrouvableException("Salle introuvable.");
        }
        return salle;
    }

    private void verifier(Salle donnees) {
        if (donnees.getNom() == null || donnees.getNom().isBlank()) {
            throw new RegleMetierException("Le nom de la salle est obligatoire.");
        }
        if (donnees.getBatiment() == null || donnees.getBatiment().isBlank()) {
            throw new RegleMetierException("Le bâtiment est obligatoire.");
        }
        if (donnees.getCapacite() < 1) {
            throw new RegleMetierException("La capacité doit être au moins 1.");
        }
    }

    private void verifierNomUnique(EntityManager em, String nom, Long idAExclure) {
        if (salleDao.nomExiste(em, nom.trim(), idAExclure)) {
            throw new RegleMetierException("Une salle porte déjà le nom « " + nom.trim() + " ».");
        }
    }

    private static void copier(Salle source, Salle cible) {
        cible.setNom(source.getNom().trim());
        cible.setBatiment(source.getBatiment().trim());
        cible.setCapacite(source.getCapacite());
        String description = source.getDescription();
        cible.setDescription(description == null || description.isBlank() ? null : description.trim());
        cible.setActive(source.isActive());
    }
}
