package tn.esen.reservasalles.stats.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esen.reservasalles.stats.dto.EquipementPopulaire;
import tn.esen.reservasalles.stats.model.LigneEquipement;

import java.util.List;

public interface LigneEquipementRepository extends JpaRepository<LigneEquipement, Long> {

    /**
     * Équipements classés par quantité demandée (demandes annulées exclues).
     * "SELECT new ..." construit directement les objets résultat ; le Pageable limite le nombre de lignes.
     */
    @Query("SELECT new tn.esen.reservasalles.stats.dto.EquipementPopulaire("
            + "       e.id, e.nom, SUM(l.quantite), COUNT(DISTINCT r.id)) "
            + "FROM LigneEquipement l JOIN l.equipement e JOIN l.reservation r "
            + "WHERE r.statut <> 'ANNULEE' "
            + "GROUP BY e.id, e.nom "
            + "ORDER BY SUM(l.quantite) DESC, e.nom")
    List<EquipementPopulaire> plusDemandes(Pageable limite);
}
