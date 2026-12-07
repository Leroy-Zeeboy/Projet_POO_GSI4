-- cite-service : sessions, candidatures, classement, attribution, états des lieux (EF-49 à 55).
-- Dates en UTC (TIMESTAMPTZ), montants en FCFA entiers (BIGINT).

CREATE TABLE session_candidatures (
    id                       UUID PRIMARY KEY,
    residence                VARCHAR(150) NOT NULL,
    annee_academique         VARCHAR(9)   NOT NULL CHECK (annee_academique ~ '^[0-9]{4}-[0-9]{4}$'),
    chambres_disponibles     INTEGER      NOT NULL CHECK (chambres_disponibles > 0),
    caution_fcfa             BIGINT       NOT NULL CHECK (caution_fcfa >= 0),
    -- Critères publiés (RG-14), figés à la création pour un classement reproductible.
    poids_inscription_active INTEGER      NOT NULL CHECK (poids_inscription_active >= 0),
    poids_eloignement        INTEGER      NOT NULL CHECK (poids_eloignement >= 0),
    poids_situation_sociale  INTEGER      NOT NULL CHECK (poids_situation_sociale >= 0),
    plafond_eloignement_km   INTEGER      NOT NULL CHECK (plafond_eloignement_km > 0),
    criteres_publies_le      TIMESTAMPTZ  NOT NULL,
    etat                     VARCHAR(20)  NOT NULL CHECK (etat IN ('FERMEE', 'OUVERTE', 'CLOTUREE', 'LISTE_VALIDEE')),
    ouverte_le               TIMESTAMPTZ,
    cloturee_le              TIMESTAMPTZ,
    liste_validee_le         TIMESTAMPTZ,
    version                  BIGINT       NOT NULL DEFAULT 0,
    CHECK (poids_inscription_active + poids_eloignement + poids_situation_sociale > 0)
);

CREATE TABLE candidature (
    id                      UUID PRIMARY KEY,
    session_id              UUID         NOT NULL REFERENCES session_candidatures (id),
    etudiant_id             VARCHAR(64)  NOT NULL,
    matricule               VARCHAR(30)  NOT NULL,
    niveau                  VARCHAR(20)  NOT NULL CHECK (niveau IN ('LICENCE_1', 'LICENCE_2', 'LICENCE_3', 'MASTER', 'DOCTORAT')),
    inscription_active      BOOLEAN      NOT NULL,
    eloignement_km          INTEGER      NOT NULL CHECK (eloignement_km >= 0),
    situation_sociale       VARCHAR(30)  NOT NULL CHECK (situation_sociale IN ('AUCUNE_DIFFICULTE', 'DIFFICULTE_MODEREE', 'GRANDE_DIFFICULTE')),
    etat                    VARCHAR(20)  NOT NULL CHECK (etat IN ('A_COMPLETER', 'DEPOSEE', 'EN_ETUDE', 'ATTRIBUEE', 'REJETEE', 'LISTE_ATTENTE', 'DESISTEE')),
    deposee_le              TIMESTAMPTZ,
    rang                    INTEGER      CHECK (rang > 0),
    score                   INTEGER      CHECK (score >= 0),
    chambre                 VARCHAR(30),
    date_limite_acceptation TIMESTAMPTZ,
    acceptee_le             TIMESTAMPTZ,
    motif_rejet             VARCHAR(500),
    version                 BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT candidature_unique_par_session UNIQUE (session_id, etudiant_id),
    CHECK (etat <> 'ATTRIBUEE' OR (chambre IS NOT NULL AND date_limite_acceptation IS NOT NULL))
);

CREATE INDEX candidature_session_etat ON candidature (session_id, etat);
CREATE INDEX candidature_etudiant ON candidature (etudiant_id);
-- Une chambre n'est attribuée qu'à une candidature à la fois dans une session (EF-53, EF-55).
CREATE UNIQUE INDEX chambre_attribuee_unique ON candidature (session_id, chambre) WHERE etat = 'ATTRIBUEE';

CREATE TABLE candidature_piece (
    candidature_id UUID         NOT NULL REFERENCES candidature (id),
    ordre          INTEGER      NOT NULL,
    cle            VARCHAR(300) NOT NULL,
    PRIMARY KEY (candidature_id, ordre)
);

CREATE TABLE etat_des_lieux (
    id                      UUID PRIMARY KEY,
    candidature_id          UUID        NOT NULL REFERENCES candidature (id),
    type                    VARCHAR(10) NOT NULL CHECK (type IN ('ENTREE', 'SORTIE')),
    statut                  VARCHAR(10) NOT NULL CHECK (statut IN ('A_FAIRE', 'SIGNE')),
    signe_le                TIMESTAMPTZ,
    caution_restituee_fcfa  BIGINT      CHECK (caution_restituee_fcfa >= 0),
    version                 BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT etat_des_lieux_unique UNIQUE (candidature_id, type)
);

CREATE TABLE etat_des_lieux_element (
    etat_des_lieux_id UUID         NOT NULL REFERENCES etat_des_lieux (id),
    ordre             INTEGER      NOT NULL,
    code              VARCHAR(40)  NOT NULL,
    libelle           VARCHAR(120) NOT NULL,
    etat              VARCHAR(20)  CHECK (etat IN ('BON', 'USAGE_NORMAL', 'DEGRADE')),
    commentaire       VARCHAR(500),
    retenue_fcfa      BIGINT       NOT NULL DEFAULT 0 CHECK (retenue_fcfa >= 0),
    PRIMARY KEY (etat_des_lieux_id, ordre)
);

CREATE TABLE etat_des_lieux_photo (
    etat_des_lieux_id UUID         NOT NULL REFERENCES etat_des_lieux (id),
    ordre             INTEGER      NOT NULL,
    cle               VARCHAR(300) NOT NULL,
    PRIMARY KEY (etat_des_lieux_id, ordre)
);
