package tn.esen.reservasalles.servlets;

import jakarta.servlet.http.HttpServletRequest;
import tn.esen.reservasalles.service.RegleMetierException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Conversion des paramètres de requête (toujours du texte) en nombres et en dates.
 * Une valeur mal formée devient une RegleMetierException avec un message lisible.
 */
public final class Parametres {

    private Parametres() {
    }

    public static String texte(HttpServletRequest req, String nom) {
        String valeur = req.getParameter(nom);
        return valeur == null ? "" : valeur.trim();
    }

    /** null si le paramètre est absent ou vide. */
    public static Long identifiant(HttpServletRequest req, String nom) {
        String valeur = texte(req, nom);
        if (valeur.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            throw new RegleMetierException("Identifiant invalide.");
        }
    }

    public static int entier(HttpServletRequest req, String nom, int parDefaut) {
        String valeur = texte(req, nom);
        if (valeur.isEmpty()) {
            return parDefaut;
        }
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new RegleMetierException("« " + valeur + " » n'est pas un nombre entier.");
        }
    }

    /** Format des champs <input type="date"> : 2027-01-12. */
    public static LocalDate date(HttpServletRequest req, String nom) {
        String valeur = texte(req, nom);
        if (valeur.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur);
        } catch (DateTimeParseException e) {
            throw new RegleMetierException("Date invalide.");
        }
    }

    /** Format des champs <input type="time"> : 09:30. */
    public static LocalTime heure(HttpServletRequest req, String nom) {
        String valeur = texte(req, nom);
        if (valeur.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(valeur);
        } catch (DateTimeParseException e) {
            throw new RegleMetierException("Heure invalide.");
        }
    }
}
