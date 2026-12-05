CREATE TABLE IF NOT EXISTS demandes_copie (
    id BIGSERIAL PRIMARY KEY,
    citoyen_id VARCHAR(255) NOT NULL,
    acte_id VARCHAR(255) NOT NULL,
    type_copie VARCHAR(255) NOT NULL,
    mode_retrait VARCHAR(255) NOT NULL,
    operateur VARCHAR(255) NOT NULL,
    montant NUMERIC(19, 2) NOT NULL,
    statut VARCHAR(255) NOT NULL DEFAULT 'EN_ATTENTE',
    email VARCHAR(100),
    telephone VARCHAR(30),
    callback_id VARCHAR(255),
    date_transaction TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_callback_id UNIQUE (callback_id)
);
