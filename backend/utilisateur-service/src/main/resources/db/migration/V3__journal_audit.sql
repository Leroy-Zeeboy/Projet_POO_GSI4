-- utilisateur-service : journal d'audit des actions sensibles (EF-60) : validations, corrections, refus, suspensions.
-- Insertions seulement : un déclencheur bloque UPDATE et DELETE.
CREATE TABLE journal_audit (
    id          UUID PRIMARY KEY,
    action      VARCHAR(40)  NOT NULL CHECK (action IN (
        'BAILLEUR_VALIDE', 'BAILLEUR_CORRECTION_DEMANDEE', 'BAILLEUR_REFUSE', 'BAILLEUR_SUSPENDU')),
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

-- Le numéro de reçu vient de paiement-service (quittance) ; à défaut il est dérivé de l'identifiant du paiement.
ALTER TABLE etudiant ALTER COLUMN recu_numero TYPE VARCHAR(60);
