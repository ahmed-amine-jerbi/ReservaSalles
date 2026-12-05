package tn.esen.reservasalles.service;

import jakarta.persistence.EntityManager;
import tn.esen.reservasalles.dao.EquipementDao;
import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.dao.ReservationDao;
import tn.esen.reservasalles.dao.SalleDao;
import tn.esen.reservasalles.dao.UtilisateurDao;
import tn.esen.reservasalles.model.Equipement;
import tn.esen.reservasalles.model.LigneEquipement;
import tn.esen.reservasalles.model.Reservation;
import tn.esen.reservasalles.model.Salle;
import tn.esen.reservasalles.model.StatutReservation;
import tn.esen.reservasalles.model.Utilisateur;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Les règles de gestion des réservations. */
public class ReservationService {

    private static final int LONGUEUR_MAX_MOTIF = 255;

    private final ReservationDao reservationDao = ReservationDao.getInstance();
    private final SalleDao salleDao = SalleDao.getInstance();
    private final EquipementDao equipementDao = EquipementDao.getInstance();
    private final UtilisateurDao utilisateurDao = UtilisateurDao.getInstance();

    /**
     * Crée une demande de réservation (statut EN_ATTENTE) après avoir vérifié :
     * le créneau est dans le futur, la salle est active et assez grande,
     * aucune autre réservation active ne chevauche le créneau,
     * et le stock de chaque équipement demandé suffit sur ce créneau.
     *
     * @param quantites quantité demandée par identifiant d'équipement (les quantités 0 sont ignorées)
     */
    public Reservation creer(Long utilisateurId, Long salleId, Creneau creneau, int nbParticipants,
                             String motif, Map<Long, Integer> quantites) {
        if (!creneau.getDebut().isAfter(LocalDateTime.now())) {
            throw new RegleMetierException("Le créneau doit commencer dans le futur.");
        }
        if (nbParticipants < 1) {
            throw new RegleMetierException("Le nombre de participants doit être au moins 1.");
        }
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Indiquez le motif de la réservation.");
        }
        if (motif.trim().length() > LONGUEUR_MAX_MOTIF) {
            throw new RegleMetierException("Le motif ne doit pas dépasser " + LONGUEUR_MAX_MOTIF + " caractères.");
        }

        return JpaUtil.dansUneTransaction(em -> {
            // Verrou sur la salle : une seule réservation de cette salle est vérifiée à la fois.
            Salle salle = salleDao.trouverEtVerrouiller(em, salleId);
            if (salle == null) {
                throw new IntrouvableException("Salle introuvable.");
            }
            if (!salle.isActive()) {
                throw new RegleMetierException("La salle « " + salle.getNom() + " » n'est pas disponible.");
            }
            if (nbParticipants > salle.getCapacite()) {
                throw new RegleMetierException("La salle « " + salle.getNom() + " » accueille au plus "
                        + salle.getCapacite() + " personnes.");
            }
            if (reservationDao.compterChevauchements(em, salleId, creneau.getDebut(), creneau.getFin()) > 0) {
                throw new RegleMetierException("La salle « " + salle.getNom() + " » est déjà réservée sur ce créneau.");
            }

            Utilisateur utilisateur = utilisateurDao.trouverParId(em, utilisateurId);
            Reservation reservation = new Reservation();
            reservation.setUtilisateur(utilisateur);
            reservation.setSalle(salle);
            reservation.setDebut(creneau.getDebut());
            reservation.setFin(creneau.getFin());
            reservation.setNbParticipants(nbParticipants);
            reservation.setMotif(motif.trim());
            reservation.setStatut(StatutReservation.EN_ATTENTE);
            reservation.setDateCreation(LocalDateTime.now());

            ajouterEquipements(em, reservation, creneau, quantites);

            // cascade ALL : les lignes d'équipement sont enregistrées avec la réservation.
            reservationDao.ajouter(em, reservation);
            return reservation;
        });
    }

    private void ajouterEquipements(EntityManager em, Reservation reservation, Creneau creneau,
                                    Map<Long, Integer> quantites) {
        for (Map.Entry<Long, Integer> demande : quantites.entrySet()) {
            int quantite = demande.getValue();
            if (quantite < 0) {
                throw new RegleMetierException("Une quantité ne peut pas être négative.");
            }
            if (quantite == 0) {
                continue;
            }
            Equipement equipement = equipementDao.trouverEtVerrouiller(em, demande.getKey());
            if (equipement == null) {
                throw new IntrouvableException("Équipement introuvable.");
            }
            int dejaReserve = equipementDao.quantiteReservee(
                    em, equipement.getId(), creneau.getDebut(), creneau.getFin());
            int disponible = equipement.getQuantiteTotale() - dejaReserve;
            if (quantite > disponible) {
                throw new RegleMetierException("Stock insuffisant pour « " + equipement.getNom() + " » : "
                        + Math.max(0, disponible) + " disponible(s) sur ce créneau.");
            }
            reservation.ajouterLigne(new LigneEquipement(equipement, quantite));
        }
    }

    public List<Reservation> listerPourUtilisateur(Long utilisateurId) {
        return JpaUtil.lecture(em -> reservationDao.listerParUtilisateur(em, utilisateurId));
    }

    public long compterEnAttente() {
        return JpaUtil.lecture(em -> reservationDao.compterParStatut(em, StatutReservation.EN_ATTENTE));
    }

    /** @param statut null pour toutes les réservations */
    public List<Reservation> listerParStatut(StatutReservation statut) {
        return JpaUtil.lecture(em -> reservationDao.listerParStatut(em, statut));
    }

    /** L'utilisateur annule l'une de SES réservations, uniquement avant le début du créneau. */
    public void annuler(Long reservationId, Long utilisateurId) {
        JpaUtil.dansUneTransaction(em -> {
            Reservation reservation = trouver(em, reservationId);
            if (!reservation.getUtilisateur().getId().equals(utilisateurId)) {
                throw new RegleMetierException("Vous ne pouvez annuler que vos propres réservations.");
            }
            if (!StatutReservation.bloquants().contains(reservation.getStatut())) {
                throw new RegleMetierException("Cette réservation ne peut plus être annulée.");
            }
            if (!reservation.getDebut().isAfter(LocalDateTime.now())) {
                throw new RegleMetierException("Le créneau a déjà commencé : l'annulation n'est plus possible.");
            }
            reservation.setStatut(StatutReservation.ANNULEE);
            return null;
        });
    }

    /** L'administrateur accepte une demande en attente. */
    public void valider(Long reservationId) {
        changerStatutDepuisAttente(reservationId, StatutReservation.CONFIRMEE);
    }

    /** L'administrateur refuse une demande en attente : le créneau et le matériel sont libérés. */
    public void refuser(Long reservationId) {
        changerStatutDepuisAttente(reservationId, StatutReservation.REFUSEE);
    }

    private void changerStatutDepuisAttente(Long reservationId, StatutReservation nouveauStatut) {
        JpaUtil.dansUneTransaction(em -> {
            Reservation reservation = trouver(em, reservationId);
            if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
                throw new RegleMetierException("Seule une demande en attente peut être validée ou refusée.");
            }
            reservation.setStatut(nouveauStatut);
            return null;
        });
    }

    private Reservation trouver(EntityManager em, Long id) {
        Reservation reservation = id == null ? null : reservationDao.trouverParId(em, id);
        if (reservation == null) {
            throw new IntrouvableException("Réservation introuvable.");
        }
        return reservation;
    }
}
