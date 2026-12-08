-- bail-service : visites, dossiers de location, réservations, baux, états des lieux.
-- Exigences : EF-25 à EF-34, EF-39, EF-42, EF-43 ; RG-04 à RG-08, RG-12.
-- Montants en FCFA entiers ; dates en UTC.

-- Demande de visite gratuite (EF-25, EF-26, RG-04).
CREATE TABLE visite (
    id              UUID PRIMARY KEY,
    logement_id     UUID        NOT NULL,
    bailleur_id     UUID        NOT NULL,
    etudiant_id     UUID        NOT NULL,
    date_visite     DATE        NOT NULL,
    creneau         VARCHAR(10) NOT NULL CHECK (creneau IN ('H09_11', 'H11_13', 'H14_16', 'H16_18')),
    statut          VARCHAR(15) NOT NULL DEFAULT 'EN_ATTENTE'
        CHECK (statut IN ('EN_ATTENTE', 'CONFIRMEE', 'REPORTEE', 'REFUSEE')),
    -- Report proposé par le bailleur (EF-26).
    date_reportee   DATE,
    creneau_reporte VARCHAR(10) CHECK (creneau_reporte IN ('H09_11', 'H11_13', 'H14_16', 'H16_18')),
    cree_le         TIMESTAMPTZ NOT NULL DEFAULT now(),
    decide_le       TIMESTAMPTZ,
    version         BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX visite_etudiant_idx ON visite (etudiant_id);
CREATE INDEX visite_bailleur_idx ON visite (bailleur_id, statut);

-- Dossier de location (patron State : DEPOSE, PIECES_DEMANDEES, ACCEPTE, REFUSE, BAIL_PREPARE).
-- EF-28 : le téléphone de contact est celui de l'ÉTUDIANT, transmis au seul bailleur de l'annonce.
-- Il ne s'agit pas du téléphone du bailleur (RG-02), qui n'existe pas dans ce service.
CREATE TABLE dossier (
    id                       UUID PRIMARY KEY,
    logement_id              UUID         NOT NULL,
    bailleur_id              UUID         NOT NULL,
    etudiant_id              UUID         NOT NULL,
    contact_etudiant         VARCHAR(20)  NOT NULL,
    date_entree_souhaitee    DATE         NOT NULL,
    message                  VARCHAR(500),
    statut                   VARCHAR(20)  NOT NULL DEFAULT 'DEPOSE'
        CHECK (statut IN ('DEPOSE', 'PIECES_DEMANDEES', 'ACCEPTE', 'REFUSE', 'BAIL_PREPARE')),
    motif_decision           VARCHAR(500),
    cree_le                  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    decide_le                TIMESTAMPTZ,
    version                  BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX dossier_etudiant_idx ON dossier (etudiant_id);
CREATE INDEX dossier_bailleur_idx ON dossier (bailleur_id, statut);

-- Réservation par versement de la caution (EF-30, RG-05, RG-06).
-- Elle n'est CONFIRMEE que sur paiement.confirme (type CAUTION) ; un paiement en échec ne réserve rien.
CREATE TABLE reservation (
    id            UUID PRIMARY KEY,
    logement_id   UUID        NOT NULL,
    dossier_id    UUID        REFERENCES dossier (id),
    etudiant_id   UUID        NOT NULL,
    caution_fcfa  BIGINT      NOT NULL CHECK (caution_fcfa > 0),
    paiement_id   UUID        UNIQUE,
    statut        VARCHAR(25) NOT NULL DEFAULT 'EN_ATTENTE_PAIEMENT'
        CHECK (statut IN ('EN_ATTENTE_PAIEMENT', 'CONFIRMEE', 'ANNULEE', 'EXPIREE', 'CONVERTIE_EN_BAIL')),
    -- Délai d'expiration paramétrable (RG-06, proposition 48 h) : calculé par l'application.
    expire_le     TIMESTAMPTZ,
    cree_le       TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirme_le   TIMESTAMPTZ,
    version       BIGINT      NOT NULL DEFAULT 0
);

-- RG-07 : une seule réservation active par logement.
CREATE UNIQUE INDEX reservation_active_unique ON reservation (logement_id) WHERE statut = 'CONFIRMEE';

-- Bail (patron State : BROUILLON, EN_ATTENTE_SIGNATURES, SIGNE, ACTIF, EN_RETARD, TERMINE, RESILIE).
-- RG-08 : actif seulement après acceptation du dossier, double signature OTP et caution payée.
CREATE TABLE bail (
    id                   UUID PRIMARY KEY,
    logement_id          UUID         NOT NULL,
    dossier_id           UUID         NOT NULL UNIQUE REFERENCES dossier (id),
    etudiant_id          UUID         NOT NULL,
    bailleur_id          UUID         NOT NULL,
    loyer_mensuel_fcfa   BIGINT       NOT NULL CHECK (loyer_mensuel_fcfa >= 1000),
    caution_fcfa         BIGINT       NOT NULL CHECK (caution_fcfa >= 0),
    duree_mois           INTEGER      NOT NULL CHECK (duree_mois >= 1),
    date_debut           DATE         NOT NULL,
    -- EF-39 / RG-11 : pénalité de retard fixée dans le bail (montant en FCFA) ; délai de grâce en configuration.
    penalite_retard_fcfa BIGINT       NOT NULL DEFAULT 0 CHECK (penalite_retard_fcfa >= 0),
    statut               VARCHAR(25)  NOT NULL DEFAULT 'BROUILLON'
        CHECK (statut IN ('BROUILLON', 'EN_ATTENTE_SIGNATURES', 'SIGNE', 'ACTIF', 'EN_RETARD', 'TERMINE', 'RESILIE')),
    document_cle         VARCHAR(255),
    -- EF-34 : signature OTP horodatée de chaque partie.
    signe_etudiant_le    TIMESTAMPTZ,
    signe_bailleur_le    TIMESTAMPTZ,
    actif_le             TIMESTAMPTZ,
    date_sortie          DATE,
    termine_le           TIMESTAMPTZ,
    cree_le              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version              BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX bail_etudiant_idx ON bail (etudiant_id);
CREATE INDEX bail_bailleur_idx ON bail (bailleur_id, statut);

-- RG-07 : un seul bail en cours par logement.
CREATE UNIQUE INDEX bail_actif_unique ON bail (logement_id) WHERE statut IN ('SIGNE', 'ACTIF', 'EN_RETARD');

-- États des lieux d'entrée et de sortie (RG-12 : dégradations constatées par comparaison).
CREATE TABLE etat_des_lieux (
    id                UUID PRIMARY KEY,
    bail_id           UUID          NOT NULL REFERENCES bail (id),
    nature            VARCHAR(10)   NOT NULL CHECK (nature IN ('ENTREE', 'SORTIE')),
    observations      VARCHAR(2000),
    degradations_fcfa BIGINT        NOT NULL DEFAULT 0 CHECK (degradations_fcfa >= 0),
    realise_le        TIMESTAMPTZ   NOT NULL,
    cree_le           TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT etat_des_lieux_unique UNIQUE (bail_id, nature)
);

CREATE TABLE photo_etat_des_lieux (
    id                UUID PRIMARY KEY,
    etat_des_lieux_id UUID         NOT NULL REFERENCES etat_des_lieux (id) ON DELETE CASCADE,
    cle_objet         VARCHAR(255) NOT NULL UNIQUE,
    deposee_le        TIMESTAMPTZ  NOT NULL DEFAULT now()
);
