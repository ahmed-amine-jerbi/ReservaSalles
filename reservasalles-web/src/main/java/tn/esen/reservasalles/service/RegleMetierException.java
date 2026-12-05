package tn.esen.reservasalles.service;

/**
 * Levée quand une règle de gestion n'est pas respectée (salle déjà prise, stock insuffisant...).
 * Le message est destiné à l'utilisateur et s'affiche tel quel dans la page.
 * Levée dans JpaUtil.dansUneTransaction(), elle provoque l'annulation (rollback) de la transaction.
 */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
