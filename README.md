> Version française : [README.fr.md](README.fr.md)

# RéservaSalles

A web application for booking rooms and equipment in a school, with an approval step for the administrator and occupancy reports.

![Booking a free slot from the schedule, then the administrator approving the request](docs/images/reservasalles-preview.webp)

https://github.com/user-attachments/assets/3a28d539-adb8-43b4-b9d0-35ac243bf89a

<p>
  <img alt="Monday's schedule: rooms as rows, hours as columns, with confirmed bookings and bookings waiting for approval." src="docs/images/reservasalles-planning.png" width="49%">
  <img alt="Occupancy reports: hours booked, average occupancy rate, the busiest room, then the rate for each room." src="docs/images/reservasalles-reports.png" width="49%">
</p>

I built this as my project for the Jakarta EE development course at ESEN (3BIS, 2026-2027). The assignment asked for two parts: a web application on Tomcat, and a separate Spring Boot service on the same database. The interface, the code identifiers and the documents in `docs/` are in French, because the project is graded in French.

## The problem

A school shares a small number of rooms and a small stock of equipment between teachers, students and clubs. When bookings are handled by hand, four things go wrong:

- two groups are given the same room at the same time;
- a group is given a room that is too small for it;
- the same projector or microphone is promised to two events in the same hour;
- nobody can see how much each room is used.

RéservaSalles refuses the first three at the moment of the request and reports on the fourth.

## What the application does

### User

- Sees the schedule for a day, one row per room, from 08:00 to 20:00, and clicks a free slot to open the booking form with the room, date and hours already filled in.
- Searches for the rooms that are free for a date, a time range and a number of participants.
- Books a room with equipment. The form shows how many units of each item are left for that slot.
- Follows requests in "Mes réservations" and cancels one until its start time.

### Administrator

- Approves or refuses pending requests. A booking goes from `EN_ATTENTE` to `CONFIRMEE` or `REFUSEE`; the author can set it to `ANNULEE`.
- Manages rooms, equipment stock and accounts (create, deactivate, change role).
- Sees the purpose and author of every booking on the schedule.
- Reads the reports: occupancy rate per room over a period, and the most requested equipment.
- Uses a JSON API on rooms (`/api/salles`: GET, POST, PUT, DELETE), reserved for the administrator role.

The login page also shows which rooms are free right now and until what time the others are taken, like the board in the hall of a building.

## Architecture

```mermaid
flowchart LR
    browser["Browser"]
    client["curl / Postman"]

    subgraph web["Tomcat 10.1 application (reservasalles-web, port 8080)"]
        filters["Filters: EncodingFilter, AuthFilter"]
        servlets["Servlets and JSP/JSTL views"]
        api["JAX-RS API: /api/salles"]
        services["Services: business rules and transactions"]
        dao["DAO and JPA entities (Hibernate)"]
    end

    stats["Spring Boot stats service (reservasalles-stats, port 8081)"]
    db[("PostgreSQL database: reservasalles")]

    browser -->|"HTML"| filters
    client -->|"JSON"| filters
    filters --> servlets
    filters --> api
    servlets --> services
    api --> services
    services --> dao
    dao -->|"read and write"| db
    services -->|"HTTP GET, JSON"| stats
    stats -->|"read only"| db
```

Each layer calls only the layer below it. A servlet never touches the `EntityManager`, and a DAO holds no business rule. The data model has five entities: `Utilisateur`, `Salle`, `Equipement`, `Reservation` and `LigneEquipement` (one equipment item and a quantity on one booking).

| Part | Technology |
|---|---|
| Web application | Java 17, Servlet 6.0, JSP and JSTL, on Tomcat 10.1 |
| Persistence | JPA with Hibernate 7.4, JPQL queries with named parameters |
| REST API | JAX-RS with Jersey 3.1, JSON-B |
| Stats service | Spring Boot 4.2, Spring Web MVC, Spring Data JPA |
| Database | PostgreSQL, tables created by [database/schema.sql](database/schema.sql) |
| Passwords | BCrypt (jBCrypt 0.4) |
| Front end | One CSS file, plain JavaScript, GSAP 3.12 stored in the repo |
| Build and run | Maven wrapper in each module, Docker Compose |

[docs/architecture.md](docs/architecture.md) (in French) has the layer diagram, the data model, the path of a booking request through the code and the list of security measures.

## Technical challenges

### Two people request the same room at the same moment

Checking for an overlap and then inserting is not safe on its own. Two requests can both run the check before either one inserts, and both pass.

I put every check and the insert in one database transaction, and the transaction starts by locking the room's row. [`SalleDao.trouverEtVerrouiller`](reservasalles-web/src/main/java/tn/esen/reservasalles/dao/SalleDao.java) reads the room with `LockModeType.PESSIMISTIC_WRITE`, which is `SELECT ... FOR UPDATE` in PostgreSQL, so a second request for the same room waits until the first one commits or rolls back. Then [`ReservationService.creer`](reservasalles-web/src/main/java/tn/esen/reservasalles/service/ReservationService.java) checks that the room is active, that it holds the number of participants, and that no pending or confirmed booking overlaps the slot ([`ReservationDao.compterChevauchements`](reservasalles-web/src/main/java/tn/esen/reservasalles/dao/ReservationDao.java)).

If a rule fails, the service throws `RegleMetierException`. [`JpaUtil.dansUneTransaction`](reservasalles-web/src/main/java/tn/esen/reservasalles/dao/JpaUtil.java) rolls back and closes the `EntityManager`, and nothing is saved.

### Equipment stock depends on the time slot

A school with 3 wireless microphones can lend them to a morning event and again to an afternoon event. Stock is a quantity per slot, so a simple counter on the item is wrong.

For each requested item, `ReservationService.ajouterEquipements` locks the item's row ([`EquipementDao.trouverEtVerrouiller`](reservasalles-web/src/main/java/tn/esen/reservasalles/dao/EquipementDao.java)), then `EquipementDao.quantiteReservee` sums the quantities held by pending and confirmed bookings that overlap the slot. That query joins equipment lines to their bookings. The request is refused if it asks for more than the total minus that sum. This runs in the same transaction as the room checks, so a booking is saved with all its equipment or not saved.

### A second service on the same database that cannot write

The reports come from a separate Spring Boot service. It reads the tables that the web application owns, and a bug there must not be able to change a booking.

I closed the write path at three levels. The connection pool opens read-only connections and Hibernate only validates the schema ([application.properties](reservasalles-stats/src/main/resources/application.properties): `spring.datasource.hikari.read-only=true`, `spring.jpa.hibernate.ddl-auto=validate`). The four entities in [stats/model](reservasalles-stats/src/main/java/tn/esen/reservasalles/stats/model) are marked `@Immutable`. [`StatistiquesService`](reservasalles-stats/src/main/java/tn/esen/reservasalles/stats/service/StatistiquesService.java) is annotated `@Transactional(readOnly = true)`.

On the web side, [`RapportService`](reservasalles-web/src/main/java/tn/esen/reservasalles/service/RapportService.java) calls the service with `java.net.http.HttpClient`, with a 3 second connection timeout and a 5 second request timeout. If the service is down, the Reports page shows an error message and the rest of the application keeps working.

### Access rights that change during a session

A session created at login can outlive the rights it was given: an administrator may deactivate the account or remove the admin role while the session is still open.

[`AuthFilter.doFilter`](reservasalles-web/src/main/java/tn/esen/reservasalles/servlets/AuthFilter.java) reads the account from the database on every request (`AuthService.compteActif`). A deactivated account loses its session on its next request, and a role change applies from the next request too. The filter decides on the path that Tomcat has already normalised (`getServletPath()` plus `getPathInfo()`), so `/static/../admin/salles` is treated as `/admin/salles`. `/admin/*` and `/api/*` require the administrator role. The API answers 401 or 403 in JSON, and pages redirect to the login form or show a 403 page.

Passwords are stored as BCrypt hashes ([`AuthService`](reservasalles-web/src/main/java/tn/esen/reservasalles/service/AuthService.java)). [`LoginServlet.doPost`](reservasalles-web/src/main/java/tn/esen/reservasalles/servlets/LoginServlet.java) changes the session id at login, the session cookie is `HttpOnly` and `SameSite=Lax`, and logout accepts POST only. When a visitor opens a protected page without a session, the filter stores that page and the login sends them back to it. It stores the page for GET requests only, and only as a path inside the application, so a POST is never replayed and the redirect cannot point to another site.

### Demo data that stays current

A demo with fixed dates goes stale: a week later every booking is in the past and there is nothing left to approve.

Every date in [database/seed.sql](database/seed.sql) is an offset from `CURRENT_DATE`. The 12 hand-written bookings run from 7 days ago to 7 days ahead and cover the four statuses. A `generate_series` query adds a weekly timetable of confirmed classes from 14 days before today to 14 days after. Whenever the seed is loaded, the schedule has past bookings, upcoming ones and pending requests. One pending booking takes all 3 wireless microphones, so the "out of stock" case is always there to show.

## Testing

Neither module has unit tests yet. `mvnw test` compiles both modules on JDK 17 and reports "No tests to run". The checks that exist run against a started application with the demo data loaded:

| Check | What it covers | Where |
|---|---|---|
| curl script | 14 numbered steps on `/api/salles`. Each prints the expected HTTP code next to the code received: 401 without a session, 200, 201 with a `Location` header, 204, 400, 404, 409 when deleting a room that has bookings, 403 for a non-admin user | [tests-api/tester-api-salles.cmd](tests-api/tester-api-salles.cmd) |
| Postman collection | 15 requests, each with a test on the HTTP status: 11 on the rooms API and 4 on the stats service | [tests-api/RéservaSalles-API.postman_collection.json](tests-api/RéservaSalles-API.postman_collection.json) |
| Manual scenarios | 14 scenarios with the expected result of each: access without login, wrong password, capacity refusal, overlap refusal with rollback, equipment out of stock, HTML typed in the purpose field shown as text, cancellation, 403 for a user on an admin page, approval, room and account management, reports with the stats service stopped | [docs/conformite-et-tests.md](docs/conformite-et-tests.md#4-scénarios-de-démonstration-tests-manuels) (in French) |

The repository records the expected result of each check. It does not contain a run log or a CI pipeline, so these checks have to be run by hand. The same French document maps every requirement of the assignment to the class that meets it.

The first thing I would add is a JUnit test that sends two concurrent requests for the same room and asserts that one is refused, because the row lock is the part that manual testing covers least.

## Run it

There is no hosted instance. The video above shows the application, and it runs locally in two ways.

### With Docker

```sh
docker compose up --build -d
```

This starts PostgreSQL 17 with the demo data, Tomcat and the stats service. The application is at <http://localhost:9080/reservasalles> and the stats service at <http://localhost:9081/api/stats/occupation>. `docker compose down -v` stops everything and deletes the database.

### Without Docker

You need JDK 17, PostgreSQL 14 or later on port 5432 and Tomcat 10.1 in `C:\tomcat10`. The scripts are Windows `.cmd` files.

1. Create the role and the database once, as `postgres`:

   ```sql
   CREATE ROLE reservasalles LOGIN PASSWORD 'reservasalles';
   CREATE DATABASE reservasalles OWNER reservasalles ENCODING 'UTF8';
   ```

2. Run `scripts\reinitialiser-base.cmd` to create the tables and load the demo data. It deletes all existing data, and it expects `psql` in `C:\Program Files\PostgreSQL\19\bin` (edit the `PSQL` variable for another version).
3. Start Tomcat, then run `scripts\deployer-web.cmd`. It builds the WAR and copies it to `C:\tomcat10\webapps`.
4. Run `scripts\demarrer-stats.cmd` and leave its window open. The stats service listens on port 8081.
5. Open <http://localhost:8080/reservasalles>.

[README.fr.md](README.fr.md) has the longer French version of these steps, the API tables and notes on the interface.

### Demo accounts

| Email | Password | Role |
|---|---|---|
| `admin@esen.tn` | `admin123` | Administrator |
| `user1@esen.tn`, `user2@esen.tn`, `user3@esen.tn` | `user1234` | User |
| `user4@esen.tn` | `user1234` | Deactivated account (login is refused) |
