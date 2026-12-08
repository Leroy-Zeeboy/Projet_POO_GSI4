-- logement-service : migration initiale.
CREATE EXTENSION IF NOT EXISTS postgis;

-- Idempotence des consommateurs Kafka : un eventId déjà traité est ignoré.
CREATE TABLE evenement_traite (
    event_id   UUID PRIMARY KEY,
    type       VARCHAR(100) NOT NULL,
    traite_le  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
