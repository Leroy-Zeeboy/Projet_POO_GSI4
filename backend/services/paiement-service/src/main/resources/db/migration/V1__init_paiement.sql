CREATE TABLE paiements (
    id UUID PRIMARY KEY,
    reservation_id UUID NOT NULL,
    montant_fcfa INT NOT NULL,
    mode VARCHAR(20) NOT NULL,
    statut VARCHAR(20) NOT NULL,
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    reference_externe VARCHAR(120),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
