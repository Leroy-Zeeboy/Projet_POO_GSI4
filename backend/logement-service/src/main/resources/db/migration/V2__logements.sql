-- logement-service : biens, équipements, photos, favoris.
-- Exigences : EF-09 à EF-15, EF-20 ; RG-03, RG-05, RG-15, RG-16.
-- Aucun téléphone de bailleur ici (RG-02) : seul bailleur_id (identifiant Keycloak) est conservé.

-- Annonce (patron State : PUBLIEE, RESERVEE, LOUEE, ARCHIVEE, SUSPENDUE).
-- RG-03 : la création n'est permise qu'à un bailleur validé (contrôle synchrone vers utilisateur-service).
CREATE TABLE logement (
    id                 UUID PRIMARY KEY,
    bailleur_id        UUID         NOT NULL,
    titre              VARCHAR(120) NOT NULL,
    type               VARCHAR(15)  NOT NULL CHECK (type IN ('CHAMBRE', 'STUDIO', 'APPARTEMENT', 'MINI_CITE')),
    campus             VARCHAR(15)  NOT NULL CHECK (campus IN ('YAOUNDE_1', 'DOUALA', 'DSCHANG', 'BUEA', 'SOA')),
    adresse            VARCHAR(255) NOT NULL,
    distance_minutes   INTEGER      NOT NULL CHECK (distance_minutes >= 0),
    nombre_pieces      INTEGER      NOT NULL DEFAULT 1 CHECK (nombre_pieces >= 1),
    -- EF-09 : loyer mensuel d'au moins 1 000 FCFA ; le loyer annuel est calculé (× 12), jamais stocké.
    loyer_mensuel_fcfa BIGINT       NOT NULL CHECK (loyer_mensuel_fcfa >= 1000),
    -- RG-05 : sans caution configurée, la réservation en ligne n'est pas proposée.
    caution_fcfa       BIGINT       CHECK (caution_fcfa > 0),
    places_total       INTEGER      NOT NULL DEFAULT 1 CHECK (places_total >= 1),
    places_restantes   INTEGER      NOT NULL DEFAULT 1 CHECK (places_restantes >= 0),
    visite_disponible  BOOLEAN      NOT NULL DEFAULT true,
    -- EF-15 : position GPS facultative (le prototype utilise une distance fixe).
    position           geography(Point, 4326),
    statut             VARCHAR(15)  NOT NULL DEFAULT 'PUBLIEE'
        CHECK (statut IN ('PUBLIEE', 'RESERVEE', 'LOUEE', 'ARCHIVEE', 'SUSPENDUE')),
    cree_le            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    modifie_le         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version            BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT logement_places_coherentes CHECK (places_restantes <= places_total)
);

-- B04 « Mes annonces » et retrait du catalogue d'un bailleur suspendu (RG-16).
CREATE INDEX logement_bailleur_idx ON logement (bailleur_id);
CREATE INDEX logement_campus_statut_idx ON logement (campus, statut);
CREATE INDEX logement_position_idx ON logement USING GIST (position);

-- Équipements normalisés (EF-10), mêmes codes que le schéma annonce.publiee v1.
CREATE TABLE logement_equipement (
    logement_id UUID        NOT NULL REFERENCES logement (id) ON DELETE CASCADE,
    equipement  VARCHAR(25) NOT NULL CHECK (equipement IN (
        'EAU_INCLUSE', 'EAU_COURANTE', 'FORAGE', 'ELECTRICITE_PREPAYEE', 'COMPTEUR_INDIVIDUEL',
        'DOUCHE_INTERNE', 'ESPACE_CUISINE', 'GARDIEN', 'SECURITE_24H', 'PARKING')),
    PRIMARY KEY (logement_id, equipement)
);

-- Photos (EF-13, RG-15) : bucket MinIO « photos ». Le nombre maximal et la taille maximale
-- viennent de la configuration et sont contrôlés par l'application, avec le type réel du fichier.
CREATE TABLE photo (
    id            UUID PRIMARY KEY,
    logement_id   UUID         NOT NULL REFERENCES logement (id) ON DELETE CASCADE,
    ordre         INTEGER      NOT NULL CHECK (ordre >= 1),
    cle_originale VARCHAR(255) NOT NULL UNIQUE,
    cle_vignette  VARCHAR(255),
    cle_moyenne   VARCHAR(255),
    type_mime     VARCHAR(50)  NOT NULL CHECK (type_mime LIKE 'image/%'),
    taille_octets BIGINT       NOT NULL CHECK (taille_octets > 0),
    deposee_le    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT photo_ordre_unique UNIQUE (logement_id, ordre)
);

-- Favoris de l'étudiant inscrit (EF-20).
CREATE TABLE favori (
    etudiant_id UUID        NOT NULL,
    logement_id UUID        NOT NULL REFERENCES logement (id) ON DELETE CASCADE,
    ajoute_le   TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (etudiant_id, logement_id)
);
