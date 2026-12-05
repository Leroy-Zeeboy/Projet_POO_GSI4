CREATE TABLE IF NOT EXISTS actes (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    numero VARCHAR(255) NOT NULL UNIQUE,
    date DATE NOT NULL,
    citoyen_id VARCHAR(255) NOT NULL,
    contenu VARCHAR(4000),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
