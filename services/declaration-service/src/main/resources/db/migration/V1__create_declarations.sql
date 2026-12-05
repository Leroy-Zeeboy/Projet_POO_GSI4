CREATE TABLE IF NOT EXISTS declarations (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    numero VARCHAR(255) NOT NULL UNIQUE,
    date_declaration DATE NOT NULL,
    citoyen_id VARCHAR(255) NOT NULL,
    contenu VARCHAR(4000),
    statut VARCHAR(255) NOT NULL DEFAULT 'EN_COURS',
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
