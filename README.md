# RéservaSalles

Réservation de salles et d'équipements pour une école : projet du module
« Développement JEE » (ESEN, 3BIS, 2026-2027).

- **Partie A** `reservasalles-web/` : application web Tomcat 10.1 (Servlets, JSP/JSTL,
  JPA/Hibernate, API REST JAX-RS).
- **Partie B** `reservasalles-stats/` : service Spring Boot indépendant, en lecture seule,
  qui calcule les statistiques sur la même base PostgreSQL.

L'architecture et le parcours d'une requête sont expliqués dans
[docs/architecture.md](docs/architecture.md).

## Prérequis

| Outil       | Version | Remarque                                         |
|-------------|---------|--------------------------------------------------|
| JDK         | 17      | `JAVA_HOME` défini                               |
| PostgreSQL  | 14+     | port 5432                                        |
| Tomcat      | 10.1    | installé dans `C:\tomcat10`, port 8080           |
| Maven       | —       | inutile : chaque projet contient `mvnw.cmd`      |

Base de données : `reservasalles`, propriétaire `reservasalles` (mot de passe `reservasalles`).
Création (une seule fois, en tant que `postgres`) :

```sql
CREATE ROLE reservasalles LOGIN PASSWORD 'reservasalles';
CREATE DATABASE reservasalles OWNER reservasalles ENCODING 'UTF8';
```

## Lancer la démo

Depuis le dossier `scripts/` :

1. `reinitialiser-base.cmd` : recrée les tables (`database/schema.sql`) et charge le jeu
   de démonstration (`database/seed.sql`). Les dates sont calculées à partir du jour
   courant : la démo a toujours des réservations passées, à venir et en attente.
2. Démarrer Tomcat (`C:\tomcat10\bin\startup.bat`), puis `deployer-web.cmd` : compile
   la partie A et copie `reservasalles.war` dans `C:\tomcat10\webapps`.
3. `demarrer-stats.cmd` : démarre la partie B sur le port 8081 (laisser la fenêtre ouverte).
4. Ouvrir <http://localhost:8080/reservasalles>.

### Variante Docker (facultative)

Docker Desktop démarré, depuis le dossier du projet : `docker compose up --build -d`.
Les trois parties (PostgreSQL + jeu de démo, Tomcat, Spring Boot) démarrent ensemble :
application sur <http://localhost:9080/reservasalles>, service B sur <http://localhost:9081>.
`docker compose down -v` arrête tout et efface la base. Détails dans
[docs/conformite-et-tests.md](docs/conformite-et-tests.md#3-lancer-avec-docker-option).

## Tester

[docs/conformite-et-tests.md](docs/conformite-et-tests.md) liste chaque exigence de l'énoncé
avec le code qui la réalise, les tests de l'API (curl et Postman) et 14 scénarios de
démonstration avec le résultat attendu.

## Comptes de démonstration

| Email | Mot de passe | Profil |
|---|---|---|
| `admin@esen.tn` | `admin123` | Administrateur |
| `user1@esen.tn` | `user1234` | Utilisateur |
| `user2@esen.tn` | `user1234` | Utilisateur |
| `user3@esen.tn` | `user1234` | Utilisateur |
| `user4@esen.tn` | `user1234` | Compte désactivé (refusé) |

## Fonctionnalités

**Utilisateur**
- Planning du jour : une ligne par salle, de 8 h à 20 h. Un clic sur un créneau libre
  ouvre le formulaire de réservation déjà rempli.
- Recherche des salles libres sur un créneau (date, heures, nombre de participants).
- Réservation d'une salle avec du matériel : le stock disponible sur le créneau est affiché.
- « Mes réservations » : suivi des statuts et annulation avant le début du créneau.

**Administrateur**
- Validation ou refus des demandes en attente (filtres par statut).
- Gestion des salles, des équipements et des comptes (activation, rôle).
- Rapports : taux d'occupation par salle et équipements les plus demandés, fournis
  par la partie B.

**Tout le monde**
- Page de connexion avec le tableau des salles « en ce moment » (libre / occupée jusqu'à
  quelle heure), comme le panneau d'accueil d'un bâtiment.
- Après la connexion, retour à la page qui avait été demandée.

**Confort d'utilisation** (`static/js/app.js`, sans bibliothèque)
- Planning : l'aperçu du créneau suit la souris par pas de 30 min ; ligne rouge de l'heure
  actuelle ; touches ← → pour changer de jour et T pour aujourd'hui.
- Tableaux : filtre instantané et tri en cliquant sur l'en-tête d'une colonne.
- Formulaire de réservation : récapitulatif en direct (durée, remplissage de la salle,
  matériel choisi), boutons − / + pour les quantités, compteur de caractères du motif.
- Recherche : changer l'heure de début décale l'heure de fin en gardant la durée.
- « Mes réservations » : réservations passées masquées (case à cocher) et lien
  « Réserver de nouveau » qui pré-remplit l'horaire et le nombre de participants.
- Menu de l'administrateur : nombre de demandes en attente à côté de « Demandes ».
- Confirmation avant suppression, refus, annulation ou désactivation ; un formulaire ne
  peut pas être envoyé deux fois ; messages qui se ferment seuls ; mot de passe affichable.

**Interface** (`static/css/style.css`, une seule feuille de style)
- Thème sombre inspiré de la signalétique d'un campus, la nuit : plaques de porte des salles
  avec le repère jaune, tableau du hall lumineux sur la page de connexion, jaune signalétique
  pour les actions principales, bleu pétrole pour les liens et les réservations confirmées.
- Toutes les couleurs, polices et arrondis sont des variables en haut de la feuille de style.
  Polices du système Windows (Bahnschrift pour les titres) : rien à télécharger.
- Arrondis concentriques : un élément arrondi posé dans un autre a un rayon égal au rayon
  extérieur moins l'écart entre les deux (onglets, lignes de résultats, bouton Afficher).
- Mise en page adaptée aux téléphones : les tableaux et le planning défilent dans leur cadre.

**Animations** (`static/js/animations.js` avec la bibliothèque **GSAP**)
- Une animation d'entrée par page : les réservations se déplient sur le planning, le tableau
  des salles s'écrit comme un panneau de gare, les chiffres des rapports défilent.
- GSAP 3.12 (`static/vendor/gsap.min.js`, licence standard gratuite de GreenSock) est un
  seul fichier inclus dans le projet : aucune connexion Internet n'est nécessaire.
- En CSS : fenêtre de confirmation qui apparaît et disparaît en glissant, onglet de statut
  qui glisse jusqu'au filtre choisi (transition entre les pages), voyants « libre » qui
  respirent sur le tableau du hall.

**Effets de souris** (`static/js/effets.js`, sans bibliothèque)
- Boutons aimantés : un bouton se laisse attirer par la souris, puis revient avec un rebond.
- Lumière : le quadrillage du fond s'éclaire autour de la souris, les cartes s'éclairent là
  où elle passe (lueur et bord lumineux) ; les petits panneaux penchent vers elle.
- Fond animé en continu : des traits lumineux parcourent le quadrillage, comme des
  itinéraires sur un plan.
- Le fichier ne fait que mesurer la souris et écrire des variables CSS ; c'est `style.css`
  (partie 10) qui dessine. Effets actifs seulement avec une souris.

Les animations et les effets sont désactivés si le système demande de réduire les
animations. Sans JavaScript, toutes les pages fonctionnent.

**Règles métier** (classe `ReservationService`)
- Un créneau tient dans une journée, entre 8 h et 20 h, et commence dans le futur.
- Deux réservations *en attente* ou *confirmées* d'une même salle ne se chevauchent pas.
- Le nombre de participants ne dépasse pas la capacité de la salle ; la salle est active.
- La quantité de chaque équipement est disponible sur tout le créneau.
- Statuts : `EN_ATTENTE` → `CONFIRMEE` / `REFUSEE` (administrateur), `ANNULEE`
  (auteur, seulement avant le début).

## API REST

**Partie A** : ressource complète `/api/salles` (réservée à l'administrateur, session requise).

| Méthode | URL                    | Réponses                                  |
|---------|------------------------|-------------------------------------------|
| GET     | `/api/salles`          | 200                                       |
| GET     | `/api/salles/{id}`     | 200, 404                                  |
| POST    | `/api/salles`          | 201 + en-tête `Location`, 400             |
| PUT     | `/api/salles/{id}`     | 200, 400, 404                             |
| DELETE  | `/api/salles/{id}`     | 204, 404, 409 (salle déjà réservée)       |

Sans session : 401 ; utilisateur non administrateur : 403.
Les 14 requêtes de test (curl) : `tests-api/tester-api-salles.cmd`.

**Partie B** (port 8081, lecture seule) :

| URL                                                              | Résultat                          |
|------------------------------------------------------------------|-----------------------------------|
| `/api/stats/occupation?du=2026-12-01&au=2026-12-31`              | taux d'occupation par salle       |
| `/api/stats/equipements-populaires?limite=5`                     | équipements les plus demandés     |
| `/api/salles/libres?debut=2026-12-10T09:00&fin=2026-12-10T11:00&capacite=20` | salles libres sur un créneau |

Paramètre invalide : 400 avec un message en français.

## Organisation du code

```
database/                 schema.sql, seed.sql
scripts/                  réinitialiser la base, déployer A, démarrer B
tests-api/                tests curl de l'API REST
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
