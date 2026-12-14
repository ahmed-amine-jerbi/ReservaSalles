> English version: [README.md](README.md)

# RéservaSalles

Réservation de salles et d'équipements pour une école. C'est mon projet du module
« Développement JEE » (ESEN, 3BIS, 2026-2027), en deux parties comme le demande l'énoncé :

- `reservasalles-web/` (partie A) : l'application web sur Tomcat 10.1, avec Servlets, JSP/JSTL,
  JPA/Hibernate et une API REST JAX-RS.
- `reservasalles-stats/` (partie B) : un service Spring Boot séparé, en lecture seule, qui calcule
  les statistiques sur la même base PostgreSQL. La page Rapports de l'administrateur l'appelle en HTTP.

L'architecture et le parcours complet d'une requête sont dans [docs/architecture.md](docs/architecture.md).

![Réserver un créneau libre depuis le planning, puis la validation de la demande par l'administrateur](docs/images/reservasalles-preview.webp)

https://github.com/user-attachments/assets/3a28d539-adb8-43b4-b9d0-35ac243bf89a

<p>
  <img alt="Le planning du lundi : les salles en lignes, les heures en colonnes, les réservations confirmées et celles en attente de validation." src="docs/images/reservasalles-planning.png" width="49%">
  <img alt="Les rapports d'occupation : heures réservées, taux d'occupation moyen, salle la plus occupée, puis le taux de chaque salle." src="docs/images/reservasalles-reports.png" width="49%">
</p>

## Prérequis

- JDK 17, avec `JAVA_HOME` défini.
- PostgreSQL 14+ sur le port 5432.
- Tomcat 10.1 installé dans `C:\tomcat10` (port 8080).
- Pas besoin d'installer Maven : chaque projet a son wrapper `mvnw.cmd`.

La base s'appelle `reservasalles`, avec un rôle du même nom (mot de passe `reservasalles`). À créer
une seule fois, en tant que `postgres` :

```sql
CREATE ROLE reservasalles LOGIN PASSWORD 'reservasalles';
CREATE DATABASE reservasalles OWNER reservasalles ENCODING 'UTF8';
```

## Lancer la démo

Depuis le dossier `scripts/` :

1. `reinitialiser-base.cmd` recrée les tables (`database/schema.sql`) et charge le jeu de démo
   (`database/seed.sql`). Attention, il efface toutes les données de la base. Les dates du jeu de
   démo sont calculées à partir du jour courant, donc il y a toujours des réservations passées, à
   venir et en attente. Le script appelle le `psql` de PostgreSQL 19
   (`C:\Program Files\PostgreSQL\19\bin`) : avec une autre version, corrigez la variable `PSQL`.
2. Démarrer Tomcat (`C:\tomcat10\bin\startup.bat`), puis lancer `deployer-web.cmd`, qui compile la
   partie A et copie `reservasalles.war` dans `C:\tomcat10\webapps`.
3. `demarrer-stats.cmd` démarre la partie B sur le port 8081. Laissez la fenêtre ouverte.
4. Ouvrir <http://localhost:8080/reservasalles>.

### Avec Docker (facultatif)

Avec Docker Desktop démarré, depuis la racine du projet :

```sh
docker compose up --build -d
```

PostgreSQL (avec le jeu de démo), Tomcat et Spring Boot démarrent ensemble. J'ai mis d'autres ports
que l'installation locale pour que les deux puissent tourner en même temps : l'application est sur
<http://localhost:9080/reservasalles>, le service B sur <http://localhost:9081> et PostgreSQL sur le
port 5433. Après une modification du code, gardez `--build`, sinon Docker reprend l'ancienne image.
`docker compose down -v` arrête tout et efface la base. Plus de détails dans
[docs/conformite-et-tests.md](docs/conformite-et-tests.md#3-lancer-avec-docker-option).

## Comptes de démonstration

| Email | Mot de passe | Profil |
|---|---|---|
| `admin@esen.tn` | `admin123` | Administrateur |
| `user1@esen.tn`, `user2@esen.tn`, `user3@esen.tn` | `user1234` | Utilisateur |
| `user4@esen.tn` | `user1234` | Compte désactivé (connexion refusée) |

## Tester

`tests-api/tester-api-salles.cmd` envoie les 14 requêtes curl sur l'API des salles et affiche le code
HTTP de chacune. Il vise le port 8080 par défaut ; avec Docker, lancez `tester-api-salles.cmd 9080`.
La collection Postman `tests-api/RéservaSalles-API.postman_collection.json` couvre l'API de la
partie A et les statistiques de la partie B.

[docs/conformite-et-tests.md](docs/conformite-et-tests.md) reprend chaque exigence de l'énoncé avec le
code qui la réalise, et 14 scénarios de démonstration avec le résultat attendu.

## Ce que fait l'application

Un utilisateur voit le planning du jour (une ligne par salle, de 8 h à 20 h) et peut cliquer sur un
créneau libre pour ouvrir le formulaire de réservation déjà rempli. Il peut aussi chercher les salles
libres sur un créneau (date, heures, nombre de participants), réserver une salle avec du matériel en
voyant le stock disponible sur le créneau, et suivre ou annuler ses réservations dans « Mes
réservations ».

L'administrateur valide ou refuse les demandes en attente, gère les salles, les équipements et les
comptes (activation, rôle), et consulte les rapports : taux d'occupation par salle et équipements les
plus demandés, fournis par la partie B.

La page de connexion affiche un tableau des salles « en ce moment » (libre, ou occupée jusqu'à quelle
heure), comme le panneau d'accueil d'un bâtiment. Après la connexion, on revient sur la page demandée.

### Règles métier

Elles sont dans `ReservationService`, et pour les horaires dans `Creneau` :

- un créneau tient dans une journée, entre 8 h et 20 h, et commence dans le futur ;
- deux réservations *en attente* ou *confirmées* d'une même salle ne se chevauchent pas (la salle est
  verrouillée pendant la vérification, pour que deux demandes simultanées ne passent pas toutes les
  deux) ;
- le nombre de participants ne dépasse pas la capacité de la salle, et la salle est active ;
- chaque équipement demandé est disponible en quantité suffisante sur tout le créneau ;
- statuts : `EN_ATTENTE` → `CONFIRMEE` ou `REFUSEE` (par l'administrateur), ou `ANNULEE` (par
  l'auteur, seulement avant le début du créneau).

### Interface

Une seule feuille de style (`static/css/style.css`) avec toutes les couleurs, polices et arrondis en
variables au début. Le thème est sombre, inspiré de la signalétique d'un campus la nuit : plaques de
porte avec un repère jaune, tableau du hall lumineux, jaune pour les actions principales, bleu pétrole
pour les liens et les réservations confirmées. Les titres utilisent Bahnschrift, une police du
système Windows, donc rien à télécharger. Sur téléphone, les tableaux et le planning défilent dans
leur cadre.

Le JavaScript est réparti en trois fichiers :

- `static/js/app.js` (sans bibliothèque) : aperçu du créneau qui suit la souris par pas de 30 min sur
  le planning, touches ← → pour changer de jour et T pour aujourd'hui, filtre et tri des tableaux,
  récapitulatif en direct dans le formulaire de réservation, « Réserver de nouveau », confirmation
  avant les actions destructives, formulaires protégés contre le double envoi.
- `static/js/animations.js` : une animation d'entrée par page avec GSAP 3.12. GSAP est copié dans
  `static/vendor/gsap.min.js`, donc la démo marche sans connexion Internet.
- `static/js/effets.js` : boutons aimantés, lumière qui suit la souris, cartes qui penchent. Le
  script ne fait que mesurer la souris et écrire des variables CSS ; c'est `style.css` (partie 10)
  qui dessine. Ces effets ne tournent qu'avec une souris.

Animations et effets sont coupés si le système demande de réduire les animations, et toutes les
pages fonctionnent sans JavaScript.

## API REST

**Partie A** : la ressource `/api/salles`, réservée à l'administrateur (il faut une session).

| Méthode | URL | Réponses |
|---|---|---|
| GET | `/api/salles` | 200 |
| GET | `/api/salles/{id}` | 200, 404 |
| POST | `/api/salles` | 201 + en-tête `Location`, 400 |
| PUT | `/api/salles/{id}` | 200, 400, 404 |
| DELETE | `/api/salles/{id}` | 204, 404, 409 (salle déjà réservée) |

Sans session la réponse est 401, et 403 pour un utilisateur qui n'est pas administrateur. Le filtre
d'authentification recharge le compte depuis la base à chaque requête : un compte désactivé perd sa
session tout de suite, et un changement de rôle s'applique dès la requête suivante.

**Partie B** (port 8081, lecture seule) :

| URL | Résultat |
|---|---|
| `/api/stats/occupation?du=2026-12-01&au=2026-12-31` | taux d'occupation par salle (sans paramètres : le mois en cours) |
| `/api/stats/equipements-populaires?limite=5` | équipements les plus demandés |
| `/api/salles/libres?debut=2026-12-10T09:00&fin=2026-12-10T11:00&capacite=20` | salles libres sur un créneau |

Des paramètres incohérents (fin avant le début, limite hors de 1 à 50) renvoient 400 avec un message
en français. Le service se connecte en lecture seule, et Hibernate y vérifie seulement que les tables
correspondent aux entités sans jamais les modifier.

## Organisation du code

```
database/                 schema.sql, seed.sql
scripts/                  réinitialiser la base, déployer A, démarrer B
tests-api/                tests curl et collection Postman de l'API REST
reservasalles-web/        partie A  (package tn.esen.reservasalles)
  model/                  entités JPA + énumérations
  dao/                    JpaUtil (fabrique unique) + DAO (requêtes JPQL)
  service/                règles métier, transactions
  servlets/               contrôleurs, filtres, écouteur de démarrage
  servlets/admin/         contrôleurs de l'administrateur
  rest/                   API JAX-RS
  webapp/WEB-INF/views/   JSP (aucune scriptlet)
reservasalles-stats/      partie B  (package tn.esen.reservasalles.stats)
  model/ repository/ service/ web/ dto/
```

Les fichiers `.cmd` restent sans accents et en fins de ligne CRLF : `cmd.exe` lit mal l'UTF-8 et les
fins de ligne LF.
