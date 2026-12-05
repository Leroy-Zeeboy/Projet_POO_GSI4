CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    destinataire VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    telephone VARCHAR(30),
    sujet VARCHAR(255) NOT NULL,
    contenu VARCHAR(4000),
    type VARCHAR(255) NOT NULL,
    statut VARCHAR(255) NOT NULL DEFAULT 'EN_ATTENTE',
    tentatives INTEGER NOT NULL DEFAULT 0,
    derniere_erreur VARCHAR(1000),
    created_at TIMESTAMP
);
