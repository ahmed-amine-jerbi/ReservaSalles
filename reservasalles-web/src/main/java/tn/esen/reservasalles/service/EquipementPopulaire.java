package tn.esen.reservasalles.service;

/** Un équipement et le nombre de fois où il a été demandé (JSON du service Spring Boot, partie B). */
public class EquipementPopulaire {

    private Long equipementId;
    private String equipement;
    private long quantiteDemandee;
    private long nombreReservations;

    public EquipementPopulaire() {
    }

    public Long getEquipementId() { return equipementId; }
    public void setEquipementId(Long equipementId) { this.equipementId = equipementId; }

    public String getEquipement() { return equipement; }
    public void setEquipement(String equipement) { this.equipement = equipement; }

    public long getQuantiteDemandee() { return quantiteDemandee; }
    public void setQuantiteDemandee(long quantiteDemandee) { this.quantiteDemandee = quantiteDemandee; }

    public long getNombreReservations() { return nombreReservations; }
    public void setNombreReservations(long nombreReservations) { this.nombreReservations = nombreReservations; }
}
