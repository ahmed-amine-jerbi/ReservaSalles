-- =====================================================================
-- RéservaSalles : schéma de la base PostgreSQL "reservasalles".
-- Partagé par l'application web (A) et le service Spring Boot (B).
-- Ce script SUPPRIME puis recrée toutes les tables.
-- =====================================================================

DROP TABLE IF EXISTS ligne_equipement;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS equipement;
DROP TABLE IF EXISTS salle;
DROP TABLE IF EXISTS utilisateur;

CREATE TABLE utilisateur (
    id            BIGSERIAL    PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    prenom        VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(100) NOT NULL,              -- hash BCrypt, jamais le mot de passe en clair
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('UTILISATEUR', 'ADMINISTRATEUR')),
    actif         BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE salle (
    id           BIGSERIAL    PRIMARY KEY,
    nom          VARCHAR(100) NOT NULL UNIQUE,
    batiment     VARCHAR(100) NOT NULL,
    capacite     INTEGER      NOT NULL CHECK (capacite > 0),
    description  VARCHAR(500),
    active       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE equipement (
    id               BIGSERIAL    PRIMARY KEY,
    nom              VARCHAR(100) NOT NULL UNIQUE,
    description      VARCHAR(500),
    quantite_totale  INTEGER      NOT NULL CHECK (quantite_totale >= 0)
);

CREATE TABLE reservation (
    id               BIGSERIAL    PRIMARY KEY,
    utilisateur_id   BIGINT       NOT NULL REFERENCES utilisateur (id),
    salle_id         BIGINT       NOT NULL REFERENCES salle (id),
    debut            TIMESTAMP    NOT NULL,
    fin              TIMESTAMP    NOT NULL,
    nb_participants  INTEGER      NOT NULL CHECK (nb_participants > 0),
    motif            VARCHAR(255) NOT NULL,
    statut           VARCHAR(20)  NOT NULL
                     CHECK (statut IN ('EN_ATTENTE', 'CONFIRMEE', 'REFUSEE', 'ANNULEE')),
    date_creation    TIMESTAMP    NOT NULL,
    CHECK (fin > debut)
);

-- Une ligne = un équipement et la quantité demandée pour une réservation.
CREATE TABLE ligne_equipement (
    id              BIGSERIAL PRIMARY KEY,
    reservation_id  BIGINT    NOT NULL REFERENCES reservation (id) ON DELETE CASCADE,
    equipement_id   BIGINT    NOT NULL REFERENCES equipement (id),
    quantite        INTEGER   NOT NULL CHECK (quantite > 0),
    UNIQUE (reservation_id, equipement_id)
);

-- Index pour les recherches de chevauchement de créneaux.
CREATE INDEX idx_reservation_salle_creneau ON reservation (salle_id, debut, fin);
CREATE INDEX idx_reservation_utilisateur ON reservation (utilisateur_id);
