package tn.esen.reservasalles.service;

/** Taux d'occupation d'une salle, tel que renvoyé en JSON par le service Spring Boot (partie B). */
public class OccupationSalle {

    private Long salleId;
    private String salle;
    private double heuresReservees;
    private double heuresOuvertes;
    private double tauxOccupation;

    public OccupationSalle() {
    }

    public Long getSalleId() { return salleId; }
    public void setSalleId(Long salleId) { this.salleId = salleId; }

    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }

    public double getHeuresReservees() { return heuresReservees; }
    public void setHeuresReservees(double heuresReservees) { this.heuresReservees = heuresReservees; }

    public double getHeuresOuvertes() { return heuresOuvertes; }
    public void setHeuresOuvertes(double heuresOuvertes) { this.heuresOuvertes = heuresOuvertes; }

    public double getTauxOccupation() { return tauxOccupation; }
    public void setTauxOccupation(double tauxOccupation) { this.tauxOccupation = tauxOccupation; }
}
