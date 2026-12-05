package tn.esen.reservasalles.service;

import org.mindrot.jbcrypt.BCrypt;
import tn.esen.reservasalles.dao.JpaUtil;
import tn.esen.reservasalles.dao.UtilisateurDao;
import tn.esen.reservasalles.model.Utilisateur;

import java.util.Optional;

/** Authentification : vérifie l'email et le mot de passe haché avec BCrypt. */
public class AuthService {

    private final UtilisateurDao utilisateurDao = UtilisateurDao.getInstance();

    /**
     * Renvoie l'utilisateur si l'email existe, que le compte est actif
     * et que le mot de passe correspond au hash enregistré ; sinon un Optional vide.
     */
    public Optional<Utilisateur> connecter(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            return Optional.empty();
        }
        Optional<Utilisateur> trouve = JpaUtil.lecture(em -> utilisateurDao.trouverParEmail(em, email.trim()));
        return trouve.filter(u -> u.isActif() && BCrypt.checkpw(motDePasse, u.getMotDePasse()));
    }

    /** Hache un mot de passe ; le "sel" aléatoire est inclus dans le résultat. */
    public static String hacher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt());
    }
}
