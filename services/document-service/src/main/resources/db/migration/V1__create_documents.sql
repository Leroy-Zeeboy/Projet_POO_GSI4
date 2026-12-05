CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    numero VARCHAR(255) NOT NULL UNIQUE,
    date DATE NOT NULL,
    citoyen_id VARCHAR(255) NOT NULL,
    chemin_fichier VARCHAR(255) NOT NULL,
    taille BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_documents_citoyen ON documents (citoyen_id);
