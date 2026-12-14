# Conformité à l'énoncé et plan de test

Chaque exigence de l'énoncé (section 4), l'endroit du code qui la réalise, et comment la
montrer pendant la soutenance. Les chemins partent de
`reservasalles-web/src/main/java/tn/esen/reservasalles/` (partie A) ou
`reservasalles-stats/src/main/java/tn/esen/reservasalles/stats/` (partie B).

## 1. Exigences de l'énoncé

### Sujet (section 3)

| Exigence                         | Réalisation                                                                 |
|----------------------------------|-----------------------------------------------------------------------------|
| ≥ 4 entités liées                | 5 : `Utilisateur`, `Salle`, `Equipement`, `Reservation`, `LigneEquipement` (`model/`) |
| ≥ 2 profils                      | `Role.UTILISATEUR`, `Role.ADMINISTRATEUR`                                    |
| Règles de gestion réelles        | chevauchement, capacité, stock sur le créneau, plage 8 h–20 h, cycle de statuts, annulation avant le début (`service/ReservationService`) ; taux d'occupation (partie B) |

### Exigences techniques (section 4)

| Notion | Exigence | Où dans le code | Comment le montrer |
|---|---|---|---|
| Environnement | JDK 17, Maven, Tomcat 10.1, PostgreSQL | `pom.xml` (`<maven.compiler.release>17`), `mvnw.cmd`, imports `jakarta.*` | `"%JAVA_HOME%\bin\java" -version` (JDK 17 : c'est lui que Tomcat et `mvnw` utilisent), page Tomcat, pgAdmin |
| Multi-tiers | 3 couches en packages | `servlets/` + `rest/` (présentation), `service/` (métier), `dao/` + `model/` (données) | schéma de `docs/architecture.md` |
| Servlets | ≥ 3 contrôleurs | 12 Servlets (`servlets/`, `servlets/admin/`) | — |
| | filtre d'authentification | `servlets/AuthFilter` (déclaré dans `web.xml`) | ouvrir `/reservasalles/salles` sans être connecté → page de connexion |
| | session | `LoginServlet` met un `UtilisateurConnecte` en session ; `LogoutServlet` l'invalide | nom affiché en haut à droite |
| | forward vers la vue | `Vues.afficher` → `getRequestDispatcher(...).forward` | — |
| | redirect après POST | `Vues.rediriger` après chaque écriture réussie | après une réservation, F5 ne renvoie pas le formulaire |
| JSP | sous `WEB-INF`, sans scriptlet | `WEB-INF/views/` ; `<scripting-invalid>true` dans `web.xml` | — |
| | `c:forEach`, `c:choose`/`c:if` | toutes les listes ; menu selon le rôle dans `fragments/header.jsp` | — |
| | `c:out` pour tout texte saisi | motifs, noms, descriptions… | réserver avec le motif `<script>alert(1)</script>` : le texte s'affiche tel quel |
| | entête et pied communs | `fragments/header.jsp`, `fragments/footer.jsp` | — |
| JPA | ≥ 4 entités sur PostgreSQL | `model/` + `persistence.xml` | — |
| | un-à-plusieurs, plusieurs-à-un | `Reservation.lignes` (`@OneToMany`) ; `Reservation.salle`, `.utilisateur`, `LigneEquipement.equipement` (`@ManyToOne`) | — |
| | un EntityManager par opération, une seule fabrique | `dao/JpaUtil` : `lecture` et `dansUneTransaction` ouvrent et ferment un EntityManager ; fabrique créée une fois par `servlets/JpaListener` | — |
| Métier | services avec les règles | `service/ReservationService`, `SalleService`, `EquipementService`, `UtilisateurService` | messages d'erreur des règles (scénarios 3 à 7 ci-dessous) |
| | ≥ 3 JPQL paramétrées dont une jointure | `ReservationDao.compterChevauchements`, `SalleDao.rechercherLibres`, `UtilisateurDao.trouverParEmail`, `EquipementDao.quantiteReservee` (**JOIN** ligne → réservation), `ReservationDao.listerParStatut` (JOIN FETCH) | — |
| | transaction + rollback | `JpaUtil.dansUneTransaction` : `commit`, `rollback` dans le `catch`, `close` dans le `finally` | scénario 5 : une réservation refusée n'enregistre rien |
| REST (A) | ressource complète GET/POST/PUT/DELETE en JSON | `rest/SalleResource` (`/api/salles`) | `tests-api/` |
| | bons codes HTTP | 200, 201 + `Location`, 204, 400, 401, 403, 404, 409 | — |
| | requêtes de test | `tests-api/tester-api-salles.cmd` (curl, 14 tests) et `tests-api/RéservaSalles-API.postman_collection.json` | — |
| Sécurité | authentification, BCrypt | `service/AuthService` (`BCrypt.checkpw`, `hashpw`) ; colonne `mot_de_passe` = `$2a$10$…` | `SELECT email, mot_de_passe FROM utilisateur;` |
| | ≥ 2 rôles contrôlés par le filtre | `AuthFilter` : `/admin/*` et `/api/*` réservés à l'administrateur ; décision sur le chemin normalisé (`getServletPath()` + `getPathInfo()`) ; compte relu en base à chaque requête (`AuthService.compteActif`) | utilisateur qui ouvre `/admin/salles` → page 403 ; `curl --path-as-is .../static/../admin/salles` sans session → 302 vers `/login` ; désactiver un compte connecté → sa requête suivante renvoie vers `/login` |
| | requêtes paramétrées | uniquement `:parametre` + `setParameter`, aucune concaténation de valeurs | — |
| | XSS | `c:out` + scriptlets interdites | voir JSP ci-dessus |
| Spring Boot (B) | service indépendant, ≥ 3 GET, Spring Data JPA, même base | `web/StatistiquesController` (3 GET), `repository/` (interfaces `JpaRepository`), même base `reservasalles` | page Rapports, ou les URL de la partie B dans un navigateur |
| Docker | **facultatif** | `docker-compose.yml` + un `Dockerfile` par partie | section 3 ci-dessous |

### Bibliothèques utilisées (section 6)

L'énoncé demande que chaque bibliothèque puisse être présentée. Liste complète, d'après les
deux `pom.xml` et `static/vendor/` :

| Bibliothèque | Version | Partie | Rôle dans le projet |
|---|---|---|---|
| Jakarta Servlet API | 6.0.0 | A | Servlets, filtres, session (fournie par Tomcat, scope `provided`) |
| Jakarta JSTL (API + implémentation) | 3.0.x | A | `c:forEach`, `c:if`, `c:choose`, `c:out`, `c:url` dans les JSP |
| Hibernate ORM + HikariCP | 7.4.17 | A | implémentation de JPA ; HikariCP garde un petit groupe de connexions ouvertes |
| Pilote JDBC PostgreSQL | 42.7.15 | A et B | connexion à la base `reservasalles` |
| Jersey (servlet, hk2, json-binding) | 3.1.12 | A | implémentation de JAX-RS pour `/api/salles` ; json-binding convertit objets ↔ JSON |
| jBCrypt | 0.4 | A | hachage des mots de passe (`BCrypt.hashpw`, `BCrypt.checkpw`) |
| Spring Boot (webmvc, data-jpa) | 4.2.0 | B | serveur web intégré, contrôleur REST, dépôts Spring Data JPA |
| GSAP | 3.12 | A (navigateur) | animations d'entrée des pages, copiées dans `static/vendor/` ; l'application marche sans |

### Soutenance (section 5)

| Attendu                                       | Préparé                                                   |
|-----------------------------------------------|-----------------------------------------------------------|
| PostgreSQL, Tomcat et B démarrés avant        | `scripts/` (ou Docker en une commande)                    |
| jeu de données déjà chargé                    | `database/seed.sql` : 5 comptes, 8 salles, 6 équipements, ~400 réservations datées par rapport au jour J : emploi du temps du lundi au vendredi jusqu'au 1er février 2027 au moins, week-ends libres |
| démonstration des deux profils                | scénarios ci-dessous                                      |
| schéma d'architecture                         | `docs/architecture.md`                                    |

## 2. Tests automatiques de l'API

**curl** (Tomcat et le service B démarrés) :

```
tests-api\tester-api-salles.cmd          installation locale (port 8080)
tests-api\tester-api-salles.cmd 9080     version Docker
```

Chaque test affiche le code attendu puis `[HTTP xxx]` : les 14 codes doivent correspondre.

**Postman** : Import → `tests-api/RéservaSalles-API.postman_collection.json`, puis clic droit
sur la collection → *Run collection*. Les 15 requêtes ont chacune un test sur le code HTTP.
Pour Docker, changer les variables `baseUrl` (port 9080) et `statsUrl` (port 9081).

## 3. Lancer avec Docker (option)

Docker Desktop démarré, depuis le dossier du projet :

```
docker compose up --build -d      construit les images et démarre db, web, stats
docker compose ps                 les 3 conteneurs doivent être "running"
docker compose logs web           journal de Tomcat en cas de problème
docker compose down -v            tout arrêter et effacer la base (rechargée au prochain up)
```

Application : <http://localhost:9080/reservasalles>, service B : <http://localhost:9081>.
Les ports 9080, 9081 et 5433 évitent tout conflit avec l'installation locale : les deux
versions peuvent tourner en même temps.

Ce que fait `docker-compose.yml` :
- **db** : image `postgres:17`. Au premier démarrage, elle exécute `schema.sql` puis
  `seed.sql`. Les données sont gardées dans le volume `donnees`.
- **web** : le `Dockerfile` compile le WAR avec Maven (étape 1), puis le copie dans une
  image Tomcat 10.1 / JDK 17 (étape 2).
- **stats** : même principe ; l'étape 2 lance `java -jar`.
- Les variables d'environnement `DB_URL` et `URL_STATS` remplacent `localhost` par les noms
  des conteneurs (`db`, `stats`). Le code lit ces variables dans `JpaUtil` et
  `AdminRapportServlet` ; Spring Boot les lit dans `application.properties`.
- `depends_on … service_healthy` : web et stats attendent que PostgreSQL accepte les
  connexions (`pg_isready`).

Les dates du jeu de démo sont calculées le jour du premier démarrage : la veille de la
soutenance, faire `docker compose down -v` puis `up` pour les recaler.

## 4. Scénarios de démonstration (tests manuels)

À dérouler dans l'ordre après `scripts\reinitialiser-base.cmd`. Chaque ligne indique le
résultat attendu.

**Sécurité et accès**
1. Ouvrir `/reservasalles/reservations` sans être connecté → redirection vers la connexion.
2. `user1@esen.tn` avec un mauvais mot de passe → « Email ou mot de passe incorrect ».
   `user4@esen.tn` / `user1234` (compte désactivé) → même message : on ne révèle
   pas quels comptes existent.

**Profil Utilisateur** (`user1@esen.tn` / `user1234`)
3. *Planning* → jour ouvré suivant : survoler une ligne, cliquer sur « Réserver » dans un
   créneau libre → le formulaire est rempli (salle, date, heures).
4. Mettre plus de participants que la capacité → refus « capacité ».
5. Le 2e jour ouvré après le chargement (week-ends sautés), Amphi A de 10 h à 12 h est déjà demandé (en attente). Choisir Amphi A ce
   jour-là, de 11 h à 13 h → refus « … est déjà réservée sur ce créneau ». Dans *Mes réservations*,
   rien n'a été ajouté (rollback).
6. Le même jour, une autre salle de 10 h à 12 h : les micros sans fil affichent
   « Épuisé » (les 3 sont pris par la journée portes ouvertes).
7. Réservation correcte avec un motif `<b>test</b>` → redirection vers *Mes réservations*,
   statut « En attente », motif affiché en texte brut. F5 ne crée pas de doublon.
8. Annuler cette réservation → statut « Annulée ». Les réservations passées, refusées ou
   annulées n'ont pas de bouton Annuler.
9. Taper `/reservasalles/admin/salles` dans la barre d'adresse → page 403.

**Profil Administrateur** (`admin@esen.tn` / `admin123`)
10. *Demandes* : 4 demandes en attente. En valider une, en refuser une ; vérifier les
    onglets Confirmée / Refusée.
11. *Planning* : l'administrateur voit le motif et l'auteur de chaque réservation.
12. *Salles* : ajouter une salle, la modifier, la désactiver : elle disparaît de la
    recherche de l'utilisateur.
13. *Équipements* : baisser le stock d'un équipement ; *Comptes* : créer un compte,
    le désactiver, changer un rôle.
14. *Rapports* : taux d'occupation par salle et classement des équipements, calculés par la
    partie B. Arrêter le service B puis recharger → message d'erreur propre, le reste de
    l'application fonctionne.

**API** : lancer `tests-api\tester-api-salles.cmd` (ou la collection Postman).
