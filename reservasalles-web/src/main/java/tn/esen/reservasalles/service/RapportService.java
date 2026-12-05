package tn.esen.reservasalles.service;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Rapports de l'administrateur. Les statistiques sont calculées par le service Spring Boot (partie B) :
 * l'application web l'appelle en HTTP et convertit le JSON reçu en objets Java (JSON-B).
 */
public class RapportService {

    private final String urlService;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final Jsonb jsonb = JsonbBuilder.create();

    /** @param urlService adresse du service B, par exemple http://localhost:8081 */
    public RapportService(String urlService) {
        this.urlService = urlService;
    }

    public List<OccupationSalle> occupation(LocalDate du, LocalDate au) {
        if (du == null || au == null || au.isBefore(du)) {
            throw new RegleMetierException("Choisissez une période valide.");
        }
        String json = lire("/api/stats/occupation?du=" + du + "&au=" + au);
        return Arrays.asList(jsonb.fromJson(json, OccupationSalle[].class));
    }

    public List<EquipementPopulaire> equipementsPopulaires(int limite) {
        String json = lire("/api/stats/equipements-populaires?limite=" + limite);
        return Arrays.asList(jsonb.fromJson(json, EquipementPopulaire[].class));
    }

    private String lire(String chemin) {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(urlService + chemin))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() != 200) {
                throw new RegleMetierException("Le service de statistiques a répondu avec le code "
                        + reponse.statusCode() + ".");
            }
            return reponse.body();
        } catch (IOException e) {
            throw new RegleMetierException("Le service de statistiques (Spring Boot, " + urlService
                    + ") ne répond pas. Est-il démarré ?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RegleMetierException("Requête vers le service de statistiques interrompue.");
        }
    }
}
