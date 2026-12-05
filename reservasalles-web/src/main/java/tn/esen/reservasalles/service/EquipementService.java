package tn.esen.reservasalles.service;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.dao.EquipementDao;
import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.model.Equipement;

import java.util.ArrayList;
import java.util.List;

/** Gestion du matériel et calcul du stock disponible sur un créneau. */
public class EquipementService {

    private final EquipementDao equipementDao = EquipementDao.getInstance();

    public List<Equipement> lister() {
        return JpaUtil.lecture(equipementDao::listerTous);
    }

    public Equipement trouver(Long id) {
        return JpaUtil.lecture(em -> trouver(em, id));
    }

    /** Pour chaque équipement : stock total moins ce qui est déjà réservé sur le créneau. */
    public List<EquipementDisponible> disponibilites(Creneau creneau) {
        return JpaUtil.lecture(em -> {
            List<EquipementDisponible> resultat = new ArrayList<>();
            for (Equipement equipement : equipementDao.listerTous(em)) {
                int reserve = equipementDao.quantiteReservee(
                        em, equipement.getId(), creneau.getDebut(), creneau.getFin());
                int disponible = Math.max(0, equipement.getQuantiteTotale() - reserve);
                resultat.add(new EquipementDisponible(equipement, disponible));
            }
            return resultat;
        });
    }

    public Equipement creer(Equipement donnees) {
        verifier(donnees);
        return JpaUtil.dansUneTransaction(em -> {
            verifierNomUnique(em, donnees.getNom(), null);
            Equipement equipement = new Equipement();
            copier(donnees, equipement);
            equipementDao.ajouter(em, equipement);
            return equipement;
        });
    }

    public Equipement modifier(Long id, Equipement donnees) {
        verifier(donnees);
        return JpaUtil.dansUneTransaction(em -> {
            Equipement equipement = trouver(em, id);
            verifierNomUnique(em, donnees.getNom(), id);
            copier(donnees, equipement);
            return equipement;
        });
    }

    public void supprimer(Long id) {
        JpaUtil.dansUneTransaction(em -> {
            Equipement equipement = trouver(em, id);
            if (equipementDao.estUtilise(em, id)) {
                throw new RegleMetierException("« " + equipement.getNom()
                        + " » figure dans des réservations : mettez plutôt son stock à 0.");
            }
            equipementDao.supprimer(em, equipement);
            return null;
        });
    }

    private Equipement trouver(EntityManager em, Long id) {
        Equipement equipement = id == null ? null : equipementDao.trouverParId(em, id);
        if (equipement == null) {
            throw new IntrouvableException("Équipement introuvable.");
        }
        return equipement;
    }

    private void verifier(Equipement donnees) {
        if (donnees.getNom() == null || donnees.getNom().isBlank()) {
            throw new RegleMetierException("Le nom de l'équipement est obligatoire.");
        }
        if (donnees.getQuantiteTotale() < 0) {
            throw new RegleMetierException("Le stock ne peut pas être négatif.");
        }
    }

    private void verifierNomUnique(EntityManager em, String nom, Long idAExclure) {
        if (equipementDao.nomExiste(em, nom.trim(), idAExclure)) {
            throw new RegleMetierException("Un équipement porte déjà le nom « " + nom.trim() + " ».");
        }
    }

    private static void copier(Equipement source, Equipement cible) {
        cible.setNom(source.getNom().trim());
        String description = source.getDescription();
        cible.setDescription(description == null || description.isBlank() ? null : description.trim());
        cible.setQuantiteTotale(source.getQuantiteTotale());
    }
}
