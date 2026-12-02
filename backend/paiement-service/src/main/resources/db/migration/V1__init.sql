-- paiement-service : migration initiale.

-- Grand livre : insertions seulement (RG-09, documentation/architecture.md 2.4).
CREATE TABLE ecriture_grand_livre (
    id                  UUID PRIMARY KEY,
    reference_operateur VARCHAR(100) UNIQUE,
    type                VARCHAR(30)  NOT NULL,
    montant_fcfa        BIGINT       NOT NULL CHECK (montant_fcfa >= 0),
    sens                VARCHAR(6)   NOT NULL CHECK (sens IN ('DEBIT', 'CREDIT')),
    bailleur_id         UUID,
    logement_id         UUID,
    cree_le             TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE FUNCTION interdire_modification_grand_livre() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Le grand livre est en insertion seule : passer une écriture inverse';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER grand_livre_insertion_seule
    BEFORE UPDATE OR DELETE ON ecriture_grand_livre
    FOR EACH ROW EXECUTE FUNCTION interdire_modification_grand_livre();

-- Idempotence des consommateurs Kafka : un eventId déjà traité est ignoré.
CREATE TABLE evenement_traite (
    event_id   UUID PRIMARY KEY,
    type       VARCHAR(100) NOT NULL,
    traite_le  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
