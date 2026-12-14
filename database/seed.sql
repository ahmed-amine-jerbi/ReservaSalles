-- =====================================================================
-- RéservaSalles : jeu de données de démonstration.
-- À exécuter après schema.sql. Les dates sont calculées à partir
-- d'aujourd'hui (CURRENT_DATE) : la démo a toujours des réservations
-- passées, des demandes à venir et des demandes en attente.
--
-- Comptes (mot de passe entre parenthèses) :
--   admin@esen.tn            administrateur  (admin123)
--   user1@esen.tn            utilisateur     (user1234)
--   user2@esen.tn            utilisateur     (user1234)
--   user3@esen.tn            utilisateur     (user1234)
--   user4@esen.tn            compte désactivé (user1234)
-- =====================================================================

INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, role, actif) VALUES
 (1, 'ESEN',     'Admin',       'admin@esen.tn',         '$2a$10$y1R7wbbWKRxJVSqQMYO6s.0UvKAYEG8JM3vjU/RHxWId3p7HTB4Mq', 'ADMINISTRATEUR', TRUE),
 (2, '1',        'Utilisateur', 'user1@esen.tn',         '$2a$10$xMRGMt5HhWJt0qEjQBakS.qD6PYuctsmPc9IroMus3BwrA5i6WRo2', 'UTILISATEUR',    TRUE),
 (3, '2',        'Utilisateur', 'user2@esen.tn',         '$2a$10$xMRGMt5HhWJt0qEjQBakS.qD6PYuctsmPc9IroMus3BwrA5i6WRo2', 'UTILISATEUR',    TRUE),
 (4, '3',        'Utilisateur', 'user3@esen.tn',         '$2a$10$xMRGMt5HhWJt0qEjQBakS.qD6PYuctsmPc9IroMus3BwrA5i6WRo2', 'UTILISATEUR',    TRUE),
 (5, '4',        'Utilisateur', 'user4@esen.tn',         '$2a$10$xMRGMt5HhWJt0qEjQBakS.qD6PYuctsmPc9IroMus3BwrA5i6WRo2', 'UTILISATEUR',    FALSE);

INSERT INTO salle (id, nom, batiment, capacite, description, active) VALUES
 (1, 'Amphi A',            'Bâtiment A', 150, 'Amphithéâtre avec sonorisation et grand écran', TRUE),
 (2, 'Amphi B',            'Bâtiment A', 100, 'Amphithéâtre, vidéoprojecteur fixe',            TRUE),
 (3, 'Salle B12',          'Bâtiment B',  35, 'Salle de cours, tableau blanc',                  TRUE),
 (4, 'Salle B14',          'Bâtiment B',  30, 'Salle de cours, tables modulables',              TRUE),
 (5, 'Labo Info 1',        'Bâtiment C',  24, '24 postes, logiciels de développement',          TRUE),
 (6, 'Labo Info 2',        'Bâtiment C',  20, '20 postes, suite bureautique',                   TRUE),
 (7, 'Salle de réunion C01','Bâtiment C', 12, 'Table de réunion, écran mural',                  TRUE),
 (8, 'Salle B20',          'Bâtiment B',  40, 'Fermée pour travaux de rénovation',              FALSE);

INSERT INTO equipement (id, nom, description, quantite_totale) VALUES
 (1, 'Vidéoprojecteur portable',   'Avec câble HDMI et télécommande',   4),
 (2, 'PC portable',                'Windows 11, suite bureautique',    10),
 (3, 'Micro sans fil',             'Micro main, piles fournies',        3),
 (4, 'Enceinte Bluetooth',         'Pour les salles sans sonorisation', 2),
 (5, 'Caméra de visioconférence',  'Grand angle, micro intégré',        2),
 (6, 'Tableau blanc mobile',       'Avec feutres et brosse',            3);

-- Les week-ends restent libres. jour_ouvre(n) donne le n-ième jour de semaine (lundi à
-- vendredi) après aujourd'hui, ou avant si n est négatif : jour_ouvre(1) un vendredi donne le
-- lundi suivant. Fonction temporaire (schéma pg_temp) : elle disparaît à la fin du script.
CREATE FUNCTION pg_temp.jour_ouvre(n integer) RETURNS date LANGUAGE sql AS $$
    SELECT d::date
    FROM generate_series(CURRENT_DATE - 60, CURRENT_DATE + 60, INTERVAL '1 day') AS d
    WHERE EXTRACT(ISODOW FROM d) < 6
      AND ((n > 0 AND d > CURRENT_DATE) OR (n < 0 AND d < CURRENT_DATE))
    ORDER BY abs(d::date - CURRENT_DATE)
    OFFSET abs(n) - 1 LIMIT 1
$$;

-- debut/fin : jour ouvré n + heure. date_creation : quelques jours avant (week-end compris).
INSERT INTO reservation (id, utilisateur_id, salle_id, debut, fin, nb_participants, motif, statut, date_creation) VALUES
 ( 1, 2, 3, pg_temp.jour_ouvre(-7) + TIME '09:00', pg_temp.jour_ouvre(-7) + TIME '11:00',  28, 'Cours de bases de données',          'CONFIRMEE',  CURRENT_DATE - 12 + TIME '10:15'),
 ( 2, 3, 1, pg_temp.jour_ouvre(-5) + TIME '14:00', pg_temp.jour_ouvre(-5) + TIME '17:00', 120, 'Conférence métiers du numérique',    'CONFIRMEE',  CURRENT_DATE - 15 + TIME '08:40'),
 ( 3, 2, 5, pg_temp.jour_ouvre(-3) + TIME '08:00', pg_temp.jour_ouvre(-3) + TIME '12:00',  22, 'TP Développement JEE',               'CONFIRMEE',  CURRENT_DATE - 9  + TIME '16:05'),
 ( 4, 3, 7, pg_temp.jour_ouvre(-2) + TIME '10:00', pg_temp.jour_ouvre(-2) + TIME '11:00',   8, 'Réunion du club robotique',          'ANNULEE',    CURRENT_DATE - 6  + TIME '11:30'),
 ( 5, 4, 2, pg_temp.jour_ouvre(-1) + TIME '13:00', pg_temp.jour_ouvre(-1) + TIME '15:00',  90, 'Examen de statistiques',             'CONFIRMEE',  CURRENT_DATE - 10 + TIME '09:00'),
 ( 6, 2, 4, pg_temp.jour_ouvre(1) + TIME '09:00', pg_temp.jour_ouvre(1) + TIME '11:00',  25, 'Révision Développement JEE',         'CONFIRMEE',  CURRENT_DATE - 4  + TIME '14:20'),
 ( 7, 3, 1, pg_temp.jour_ouvre(2) + TIME '10:00', pg_temp.jour_ouvre(2) + TIME '12:00', 130, 'Journée portes ouvertes',            'EN_ATTENTE', CURRENT_DATE - 1  + TIME '17:45'),
 ( 8, 4, 6, pg_temp.jour_ouvre(2) + TIME '14:00', pg_temp.jour_ouvre(2) + TIME '16:00',  18, 'Atelier Spring Boot',                'EN_ATTENTE', CURRENT_DATE - 1  + TIME '09:10'),
 ( 9, 2, 7, pg_temp.jour_ouvre(3) + TIME '09:00', pg_temp.jour_ouvre(3) + TIME '10:30',  10, 'Soutenance de stage',                'EN_ATTENTE', CURRENT_DATE - 2  + TIME '13:00'),
 (10, 3, 3, pg_temp.jour_ouvre(4) + TIME '08:00', pg_temp.jour_ouvre(4) + TIME '10:00',  30, 'Cours de marketing digital',         'REFUSEE',    CURRENT_DATE - 3  + TIME '15:30'),
 (11, 4, 2, pg_temp.jour_ouvre(6) + TIME '15:00', pg_temp.jour_ouvre(6) + TIME '18:00',  80, 'Club théâtre : répétition générale', 'CONFIRMEE',  CURRENT_DATE - 2  + TIME '10:00'),
 (12, 2, 5, pg_temp.jour_ouvre(7) + TIME '14:00', pg_temp.jour_ouvre(7) + TIME '17:00',  20, 'Hackathon ESEN',                     'EN_ATTENTE', CURRENT_DATE - 1  + TIME '19:20');

INSERT INTO ligne_equipement (reservation_id, equipement_id, quantite) VALUES
 ( 1, 1, 1),
 ( 2, 3, 2), ( 2, 4, 1), ( 2, 1, 1),
 ( 3, 2, 4),
 ( 5, 3, 1),
 ( 6, 1, 1),
 ( 7, 1, 2), ( 7, 3, 3),          -- les 3 micros sont pris sur ce créneau : bon exemple de stock épuisé
 ( 8, 2, 6),
 ( 9, 5, 1),
 (11, 3, 2), (11, 4, 2),
 (12, 2, 8), (12, 1, 1);

-- Les id ont été donnés à la main : on recale les compteurs BIGSERIAL.
SELECT setval(pg_get_serial_sequence('utilisateur', 'id'), (SELECT MAX(id) FROM utilisateur));
SELECT setval(pg_get_serial_sequence('salle', 'id'), (SELECT MAX(id) FROM salle));
SELECT setval(pg_get_serial_sequence('equipement', 'id'), (SELECT MAX(id) FROM equipement));
SELECT setval(pg_get_serial_sequence('reservation', 'id'), (SELECT MAX(id) FROM reservation));
SELECT setval(pg_get_serial_sequence('ligne_equipement', 'id'), (SELECT MAX(id) FROM ligne_equipement));

-- Emploi du temps régulier (confirmé), du lundi au vendredi, de deux semaines avant
-- aujourd'hui jusqu'au 1er février 2027 (au moins deux semaines après aujourd'hui).
-- Samedi et dimanche restent libres. generate_series produit la liste des jours ;
-- EXTRACT(ISODOW) vaut 1 le lundi ... 5 le vendredi, et chaque cours liste ses jours.
-- Les horaires évitent les réservations de démonstration ci-dessus (aucun chevauchement).
INSERT INTO reservation (utilisateur_id, salle_id, debut, fin, nb_participants, motif, statut, date_creation)
SELECT cours.utilisateur_id, cours.salle_id, jour + cours.debut, jour + cours.fin,
       cours.participants, cours.motif, 'CONFIRMEE', CURRENT_DATE - 30 + TIME '09:00'
FROM generate_series(CURRENT_DATE - 14, GREATEST(CURRENT_DATE + 14, DATE '2027-02-01'),
                     INTERVAL '1 day') AS jour,
     (VALUES (4, 2, TIME '08:30', TIME '10:30', 85,  'Cours magistral d''économie',          ARRAY[1, 2, 3, 4, 5]),
             (3, 4, TIME '14:00', TIME '17:00', 28,  'Cours de comptabilité',                ARRAY[1, 2, 3, 4, 5]),
             (2, 6, TIME '10:00', TIME '12:00', 18,  'TP bureautique',                       ARRAY[1, 2, 3, 4, 5]),
             (4, 3, TIME '13:00', TIME '15:00', 32,  'Cours d''anglais des affaires',        ARRAY[1, 2, 3, 4, 5]),
             (3, 5, TIME '17:30', TIME '19:30', 15,  'Club de programmation',                ARRAY[1, 2, 3, 4, 5]),
             (4, 1, TIME '08:00', TIME '09:30', 120, 'Cours magistral de droit des affaires', ARRAY[1, 3]),
             (3, 2, TIME '11:00', TIME '12:30', 90,  'Cours magistral de microéconomie',     ARRAY[2, 4]),
             (2, 3, TIME '15:30', TIME '17:30', 30,  'TD de mathématiques financières',      ARRAY[1, 2, 3, 4, 5]),
             (4, 4, TIME '12:00', TIME '13:30', 26,  'TD de gestion de projet',              ARRAY[2, 4]),
             (2, 5, TIME '12:30', TIME '14:00', 22,  'TP de programmation Java',             ARRAY[1, 3, 5]),
             (3, 6, TIME '16:30', TIME '18:30', 18,  'TP réseaux',                           ARRAY[1, 3]),
             (4, 7, TIME '14:00', TIME '15:30', 10,  'Réunion pédagogique',                  ARRAY[2, 5])
     ) AS cours (utilisateur_id, salle_id, debut, fin, participants, motif, jours)
WHERE EXTRACT(ISODOW FROM jour) = ANY (cours.jours);
