package tn.esen.reservasalles.servlets;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.esen.reservasalles.dao.JpaUtil;

/**
 * Crée l'unique EntityManagerFactory au démarrage de l'application et la ferme à l'arrêt.
 * Si la base est inaccessible, l'application échoue tout de suite, avec l'erreur dans les logs de Tomcat.
 */
@WebListener
public class JpaListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        JpaUtil.demarrer();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.arreter();
    }
}
