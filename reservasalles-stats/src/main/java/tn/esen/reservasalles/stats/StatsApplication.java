package tn.esen.reservasalles.stats;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Spring Boot (partie B).
 * @SpringBootApplication active la configuration automatique et la recherche des composants
 * (@RestController, @Service, interfaces Repository) dans ce package et ses sous-packages.
 */
@SpringBootApplication
public class StatsApplication {

    public static void main(String[] args) {
        SpringApplication.run(StatsApplication.class, args);
    }
}
