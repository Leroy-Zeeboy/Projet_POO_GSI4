-- logement-service : signalements, journal d'audit de la modération, baux connus.
-- Exigences : EF-32, EF-58, EF-60 ; RG-16.

-- Signalement d'une annonce non conforme après visite (EF-32).
CREATE TABLE signalement (
    id           UUID PRIMARY KEY,
    logement_id  UUID         NOT NULL REFERENCES logement (id),
    etudiant_id  UUID         NOT NULL,
    motif        VARCHAR(500) NOT NULL,
    statut       VARCHAR(20)  NOT NULL DEFAULT 'OUVERT'
        CHECK (statut IN ('OUVERT', 'ANNONCE_SUSPENDUE', 'CLASSE')),
    cree_le      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    traite_le    TIMESTAMPTZ
);

CREATE INDEX signalement_statut_idx ON signalement (statut, cree_le);
CREATE INDEX signalement_logement_idx ON signalement (logement_id);

-- Journal d'audit de la modération (EF-60) : insertions seulement.
CREATE TABLE journal_audit (
    id          UUID PRIMARY KEY,
    action      VARCHAR(30)  NOT NULL CHECK (action IN ('ANNONCE_SUSPENDUE', 'ANNONCE_RETABLIE', 'SIGNALEMENT_CLASSE')),
    acteur_id   UUID         NOT NULL,
    cible_id    UUID         NOT NULL,
    motif       VARCHAR(500),
    survenu_le  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX journal_audit_date_idx ON journal_audit (survenu_le DESC);

CREATE FUNCTION journal_audit_immuable() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Le journal d''audit n''accepte que des insertions';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER journal_audit_insertion_seule
    BEFORE UPDATE OR DELETE ON journal_audit
    FOR EACH ROW EXECUTE FUNCTION journal_audit_immuable();

-- bail.termine ne porte que bailId : le logement du bail est retenu à la réception de bail.signe.
CREATE TABLE bail_connu (
    bail_id      UUID PRIMARY KEY,
    logement_id  UUID        NOT NULL,
    recu_le      TIMESTAMPTZ NOT NULL DEFAULT now()
);
