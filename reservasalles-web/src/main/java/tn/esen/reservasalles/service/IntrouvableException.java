package tn.esen.reservasalles.service;

/** Levée quand l'objet demandé (salle, réservation...) n'existe pas. */
public class IntrouvableException extends RuntimeException {

    public IntrouvableException(String message) {
        super(message);
    }
}
