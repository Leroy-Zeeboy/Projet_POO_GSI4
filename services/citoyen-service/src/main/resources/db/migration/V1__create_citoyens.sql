CREATE TABLE IF NOT EXISTS citoyens (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prenoms VARCHAR(255) NOT NULL,
    date_naissance DATE NOT NULL,
    lieu_naissance VARCHAR(255) NOT NULL,
    sexe VARCHAR(1) NOT NULL,
    nationalite VARCHAR(255) NOT NULL,
    adresse VARCHAR(200),
    email VARCHAR(100),
    telephone VARCHAR(20),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_citoyens_nom ON citoyens (nom);
