package tn.esen.reservasalles.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Plusieurs réservations pour un utilisateur (plusieurs-à-un). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    /** Plusieurs réservations pour une salle (plusieurs-à-un). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    @Column(nullable = false)
    private LocalDateTime debut;

    @Column(nullable = false)
    private LocalDateTime fin;

    @Column(name = "nb_participants", nullable = false)
    private int nbParticipants;

    @Column(nullable = false, length = 255)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservation statut;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    /**
     * Les équipements demandés (un-à-plusieurs).
     * cascade ALL : les lignes sont enregistrées en même temps que la réservation.
     */
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneEquipement> lignes = new ArrayList<>();

    public Reservation() {
    }

    /** Ajoute une ligne en gardant les deux côtés de la relation cohérents. */
    public void ajouterLigne(LigneEquipement ligne) {
        ligne.setReservation(this);
        lignes.add(ligne);
    }

    /*
     * La balise fmt:formatDate des JSP ne sait formater que des java.util.Date.
     * Ces trois accesseurs convertissent les dates (LocalDateTime) pour l'affichage.
     * Ils n'ont pas d'attribut associé : JPA les ignore.
     */
    public Date getDebutDate() { return Timestamp.valueOf(debut); }
    public Date getFinDate() { return Timestamp.valueOf(fin); }

    /**
     * Vrai si l'auteur peut encore annuler : demande en attente ou confirmée, créneau pas commencé.
     * Sert à la JSP (${r.annulable}) pour n'afficher le bouton qu'à bon escient ;
     * ReservationService.annuler refait les contrôles avec un message précis.
     */
    /** Vrai si le créneau est terminé (sert à masquer les réservations passées dans la liste). */
    public boolean isPassee() {
        return fin.isBefore(LocalDateTime.now());
    }

    public boolean isAnnulable() {
        boolean active = statut == StatutReservation.EN_ATTENTE || statut == StatutReservation.CONFIRMEE;
        return active && debut.isAfter(LocalDateTime.now());
    }
    public Date getDateCreationDate() { return Timestamp.valueOf(dateCreation); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }

    public LocalDateTime getDebut() { return debut; }
    public void setDebut(LocalDateTime debut) { this.debut = debut; }

    public LocalDateTime getFin() { return fin; }
    public void setFin(LocalDateTime fin) { this.fin = fin; }

    public int getNbParticipants() { return nbParticipants; }
    public void setNbParticipants(int nbParticipants) { this.nbParticipants = nbParticipants; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<LigneEquipement> getLignes() { return lignes; }
    public void setLignes(List<LigneEquipement> lignes) { this.lignes = lignes; }
}
