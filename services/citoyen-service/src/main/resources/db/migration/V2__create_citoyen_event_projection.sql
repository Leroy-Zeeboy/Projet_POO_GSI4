CREATE TABLE citoyen_etat_civil_projection (
    projection_key VARCHAR(160) PRIMARY KEY,
    source_type VARCHAR(30) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    citoyen_id VARCHAR(100) NOT NULL,
    event_id UUID NOT NULL,
    event_type VARCHAR(80) NOT NULL,
    numero VARCHAR(100),
    numero_national VARCHAR(100),
    type_acte VARCHAR(100),
    statut VARCHAR(80) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_citoyen_etat_civil_source UNIQUE (source_type, aggregate_id)
);

CREATE INDEX ix_citoyen_etat_civil_citoyen
    ON citoyen_etat_civil_projection (citoyen_id, occurred_at DESC);
