-- paiement-service : paiements, quittances, échéancier, décaissements, décompte de caution, audit.
-- Montants en FCFA entiers (BIGINT), dates en UTC (TIMESTAMPTZ).

-- Grand livre : deux comptes (COLLECTE = argent détenu, BAILLEUR = soldes virtuels).
-- reference_operateur reste unique : seules les écritures de COLLECTE la portent (RG-09).
ALTER TABLE ecriture_grand_livre
    ADD COLUMN compte       VARCHAR(10) NOT NULL DEFAULT 'COLLECTE' CHECK (compte IN ('COLLECTE', 'BAILLEUR')),
    ADD COLUMN reference    VARCHAR(100),
    ADD COLUMN operation_id UUID;
ALTER TABLE ecriture_grand_livre ALTER COLUMN compte DROP DEFAULT;
CREATE INDEX ecriture_bailleur_idx ON ecriture_grand_livre (compte, bailleur_id, cree_le DESC);

CREATE SEQUENCE quittance_numero_seq;

CREATE TABLE paiement (
    id                  UUID PRIMARY KEY,
    type                VARCHAR(12)  NOT NULL CHECK (type IN ('INSCRIPTION', 'CAUTION', 'LOYER')),
    statut              VARCHAR(12)  NOT NULL CHECK (statut IN ('EN_ATTENTE', 'CONFIRME', 'ECHEC', 'REMBOURSE')),
    etudiant_id         UUID         NOT NULL,
    bailleur_id         UUID,
    logement_id         UUID,
    bail_id             UUID,
    montant_fcfa        BIGINT       NOT NULL CHECK (montant_fcfa > 0),
    penalite_fcfa       BIGINT       NOT NULL DEFAULT 0 CHECK (penalite_fcfa >= 0),
    operateur           VARCHAR(6)   NOT NULL CHECK (operateur IN ('MTN', 'ORANGE')),
    -- Numéro complet : nécessaire au remboursement ; jamais renvoyé ni journalisé en clair.
    numero_payeur       VARCHAR(15)  NOT NULL,
    nom_complet         VARCHAR(120),
    periode             VARCHAR(5)   CHECK (periode IN ('MOIS', 'ANNEE')),
    mois_couverts       VARCHAR(100),
    reference_operateur VARCHAR(100) UNIQUE,
    quittance_numero    VARCHAR(20)  UNIQUE,
    motif_echec         VARCHAR(300),
    cle_idempotence     UUID         NOT NULL,
    cree_le             TIMESTAMPTZ  NOT NULL,
    traite_le           TIMESTAMPTZ,
    UNIQUE (etudiant_id, cle_idempotence)
);
CREATE INDEX paiement_etudiant_idx ON paiement (etudiant_id, cree_le DESC);
-- RG-01 : une seule inscription en attente ou confirmée par étudiant.
CREATE UNIQUE INDEX paiement_inscription_unique ON paiement (etudiant_id)
    WHERE type = 'INSCRIPTION' AND statut IN ('EN_ATTENTE', 'CONFIRME');
-- Une seule caution en attente ou confirmée par étudiant et par logement.
CREATE UNIQUE INDEX paiement_caution_unique ON paiement (etudiant_id, logement_id)
    WHERE type = 'CAUTION' AND statut IN ('EN_ATTENTE', 'CONFIRME');

CREATE TABLE quittance (
    numero              VARCHAR(20)  PRIMARY KEY,
    paiement_id         UUID         NOT NULL UNIQUE REFERENCES paiement (id),
    etudiant_id         UUID         NOT NULL,
    type                VARCHAR(12)  NOT NULL,
    montant_fcfa        BIGINT       NOT NULL CHECK (montant_fcfa > 0),
    reference_operateur VARCHAR(100) NOT NULL,
    logement_id         UUID,
    bail_id             UUID,
    mois_couverts       VARCHAR(100),
    emise_le            TIMESTAMPTZ  NOT NULL
);
CREATE INDEX quittance_etudiant_idx ON quittance (etudiant_id, emise_le DESC);

-- Copie locale des conditions du bail, reçue par bail.signe.
CREATE TABLE bail_suivi (
    bail_id              UUID PRIMARY KEY,
    logement_id          UUID        NOT NULL,
    etudiant_id          UUID        NOT NULL,
    bailleur_id          UUID        NOT NULL,
    loyer_mensuel_fcfa   BIGINT      NOT NULL CHECK (loyer_mensuel_fcfa >= 0),
    caution_fcfa         BIGINT      NOT NULL CHECK (caution_fcfa >= 0),
    penalite_retard_fcfa BIGINT      NOT NULL DEFAULT 0 CHECK (penalite_retard_fcfa >= 0),
    date_debut           DATE        NOT NULL,
    duree_mois           INTEGER     NOT NULL CHECK (duree_mois > 0),
    termine              BOOLEAN     NOT NULL DEFAULT FALSE,
    cree_le              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE echeance (
    bail_id          UUID        NOT NULL REFERENCES bail_suivi (bail_id),
    mois             CHAR(7)     NOT NULL,
    date_echeance    DATE        NOT NULL,
    montant_fcfa     BIGINT      NOT NULL CHECK (montant_fcfa >= 0),
    payee            BOOLEAN     NOT NULL DEFAULT FALSE,
    quittance_numero VARCHAR(20),
    PRIMARY KEY (bail_id, mois)
);
CREATE INDEX echeance_impayee_idx ON echeance (date_echeance) WHERE NOT payee;

CREATE TABLE relance_envoyee (
    bail_id    UUID        NOT NULL,
    mois       CHAR(7)     NOT NULL,
    etape      VARCHAR(10) NOT NULL,
    envoyee_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (bail_id, mois, etape)
);

-- Sorties d'argent : retraits du bailleur, remboursements et restitutions de caution.
CREATE TABLE decaissement (
    id                  UUID PRIMARY KEY,
    nature              VARCHAR(25)  NOT NULL CHECK (nature IN ('RETRAIT', 'REMBOURSEMENT_CAUTION', 'RESTITUTION_CAUTION')),
    statut              VARCHAR(12)  NOT NULL CHECK (statut IN ('EN_ATTENTE', 'CONFIRME', 'ECHEC')),
    beneficiaire_id     UUID         NOT NULL,
    bailleur_id         UUID         NOT NULL,
    logement_id         UUID,
    bail_id             UUID,
    paiement_id         UUID REFERENCES paiement (id),
    montant_fcfa        BIGINT       NOT NULL CHECK (montant_fcfa > 0),
    operateur           VARCHAR(6)   NOT NULL CHECK (operateur IN ('MTN', 'ORANGE')),
    numero              VARCHAR(15)  NOT NULL,
    reference_operateur VARCHAR(100) UNIQUE,
    motif_echec         VARCHAR(300),
    cle_idempotence     UUID         NOT NULL,
    demande_le          TIMESTAMPTZ  NOT NULL,
    traite_le           TIMESTAMPTZ,
    UNIQUE (beneficiaire_id, cle_idempotence)
);
CREATE INDEX decaissement_bailleur_idx ON decaissement (bailleur_id, nature, demande_le DESC);
CREATE UNIQUE INDEX decaissement_remboursement_unique ON decaissement (paiement_id)
    WHERE nature = 'REMBOURSEMENT_CAUTION' AND statut <> 'ECHEC';

CREATE TABLE decompte_caution (
    bail_id                UUID PRIMARY KEY REFERENCES bail_suivi (bail_id),
    caution_fcfa           BIGINT      NOT NULL,
    degradations_fcfa      BIGINT      NOT NULL,
    loyers_impayes_fcfa    BIGINT      NOT NULL,
    montant_restitue_fcfa  BIGINT      NOT NULL CHECK (montant_restitue_fcfa >= 0),
    statut                 VARCHAR(8)  NOT NULL CHECK (statut IN ('CALCULE', 'VERSE')),
    date_sortie            DATE        NOT NULL,
    date_limite_versement  DATE        NOT NULL,
    calcule_le             TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Journal d'audit des paiements et retraits (EF-60) : insertions seulement.
CREATE TABLE audit_paiement (
    id           UUID PRIMARY KEY,
    action       VARCHAR(40)  NOT NULL,
    acteur       VARCHAR(60)  NOT NULL,
    cible_id     UUID,
    montant_fcfa BIGINT,
    details      VARCHAR(500),
    le           TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX audit_paiement_le_idx ON audit_paiement (le DESC);

CREATE TRIGGER audit_paiement_insertion_seule
    BEFORE UPDATE OR DELETE ON audit_paiement
    FOR EACH ROW EXECUTE FUNCTION interdire_modification_grand_livre();
