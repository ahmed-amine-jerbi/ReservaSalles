# Architecture de RéservaSalles

## Vue d'ensemble

```
                        Navigateur                       curl / Postman
                            │  HTML (JSP)                     │  JSON
                            ▼                                 ▼
┌──────────────────────── PARTIE A : Tomcat 10.1, port 8080 ─────────────────────────┐
│                                                                                    │
│  Filtres (web.xml, dans cet ordre)                                                 │
│    EncodingFilter ─► AuthFilter  (session ? rôle ADMINISTRATEUR pour /admin, /api) │
│                                                                                    │
│  PRÉSENTATION          servlets/  servlets/admin/        rest/ (JAX-RS)            │
│                        contrôleurs ─forward─► JSP        SalleResource  /api/salles│
│                        (WEB-INF/views, JSTL, c:out)                                │
│                              │                                  │                  │
│  MÉTIER                service/  ReservationService, SalleService, …               │
│                        règles métier + transactions (commit / rollback)            │
│                              │                                                     │
│  DONNÉES               dao/  JpaUtil (une seule EntityManagerFactory)              │
│                        DAO : requêtes JPQL paramétrées                             │
│                        model/  5 entités JPA                                       │
│                              │                   AdminRapportServlet ──HTTP/JSON─┐ │
└──────────────────────────────┼─────────────────────────────────────────────────┼─┘
                               │ Hibernate (lecture/écriture)                    │
                               ▼                                                 ▼
                     ┌───────────────────┐        ┌────── PARTIE B : Spring Boot, port 8081 ──┐
                     │    PostgreSQL     │◄───────│ web/        StatistiquesController (REST) │
                     │   reservasalles   │lecture │ service/    StatistiquesService           │
                     └───────────────────┘ seule  │ repository/ Spring Data JPA               │
                                                  │ model/      entités @Immutable            │
                                                  └───────────────────────────────────────────┘
```

Chaque couche n'appelle que la couche du dessous : une Servlet ne touche jamais
l'EntityManager, un DAO ne contient pas de règle métier.

## Modèle de données

```
Utilisateur 1 ────< Reservation >──── 1 Salle
                        │ 1
                        │
                        ^ *
                  LigneEquipement >──── 1 Equipement
```

- `Reservation` → `Utilisateur` et `Reservation` → `Salle` : `@ManyToOne` (chargement LAZY).
- `Reservation` → `LigneEquipement` : `@OneToMany(mappedBy = "reservation", cascade = ALL,
  orphanRemoval = true)`. Une ligne = un équipement + une quantité sur une réservation.
- Les tables sont créées par `database/schema.sql` ; Hibernate vérifie seulement qu'elles
  correspondent aux entités (`hbm2ddl.auto = validate`).

## Parcours d'une requête : « réserver une salle »

1. Le formulaire `reservations/formulaire.jsp` envoie un **POST** `/reservations/nouvelle`.
2. **EncodingFilter** passe la requête en UTF-8 ; **AuthFilter** vérifie qu'un utilisateur
   est en session (sinon redirection vers `/login`).
3. **NouvelleReservationServlet.doPost** lit les paramètres (`Parametres`) et appelle
   `ReservationService.creer(...)`.
4. **ReservationService.creer** ouvre une transaction avec `JpaUtil.dansUneTransaction` :
   - `SalleDao.trouverEtVerrouiller` : `SELECT … FOR UPDATE` sur la salle, pour que deux
     demandes simultanées sur la même salle passent l'une après l'autre ;
   - contrôle de la salle active et de la capacité ;
   - `ReservationDao.compterChevauchements` (JPQL paramétrée) : refus si une réservation
     en attente ou confirmée chevauche le créneau ;
   - pour chaque équipement : `EquipementDao.trouverEtVerrouiller`, puis
     `quantiteReservee` (JPQL avec **jointure** ligne → réservation) ; refus si le stock
     restant est insuffisant ;
   - `em.persist(reservation)` : les lignes suivent grâce à la cascade.
5. Si une règle échoue, le service lance `RegleMetierException` : `dansUneTransaction`
   fait **rollback**, ferme l'EntityManager, et rien n'est enregistré.
6. Retour dans la Servlet :
   - **succès** : message flash en session, puis **redirection** vers `/reservations`
     (Post/Redirect/Get : un F5 ne renvoie pas le formulaire) ;
   - **erreur** : forward vers le formulaire avec le message et les valeurs saisies.
     Rien n'ayant été écrit, renvoyer le formulaire est sans danger, et l'utilisateur
     n'a pas à tout ressaisir.

## Points de sécurité

| Risque                   | Protection                                                        |
|--------------------------|-------------------------------------------------------------------|
| Mots de passe volés      | BCrypt (`AuthService`), jamais stockés en clair ni en session     |
| Accès non autorisé       | `AuthFilter` : session obligatoire, rôle admin pour `/admin/*` et `/api/*` |
| Contournement par l'URL (`/static/../admin`) | `AuthFilter` décide sur le chemin normalisé par Tomcat (`getServletPath()` + `getPathInfo()`), pas sur l'URL brute |
| Compte désactivé ou rôle retiré pendant une session | `AuthFilter` relit le compte en base à chaque requête : session fermée si désactivé, rôle mis à jour sinon |
| Injection SQL            | uniquement des requêtes JPQL avec paramètres nommés (`:debut`)    |
| XSS                      | `<c:out>` pour tout texte saisi ; scriptlets interdites (web.xml) |
| Vol / fixation de session| `changeSessionId()` à la connexion, cookie HttpOnly et SameSite=Lax |
| Déconnexion forcée (CSRF)| `/logout` n'accepte que POST                                      |
| Partie B                 | connexions en lecture seule, entités `@Immutable`                 |

## Partie A ↔ Partie B

`AdminRapportServlet` appelle `RapportService`, qui interroge la partie B avec
`java.net.http.HttpClient` et convertit le JSON en objets avec JSON-B. L'adresse de B est
un paramètre de `web.xml` (`urlServiceStatistiques`). Si B est arrêté, la page Rapports
affiche un message d'erreur, le reste de l'application continue de fonctionner.
