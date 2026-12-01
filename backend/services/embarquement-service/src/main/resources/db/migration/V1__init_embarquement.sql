CREATE TABLE billets_autorises (
    billet_id UUID PRIMARY KEY,
    depart_id UUID NOT NULL,
    siege_numero INT NOT NULL,
    nom_passager VARCHAR(120) NOT NULL,
    qr_code VARCHAR(255) NOT NULL,
    annule BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE manifestes (
    depart_id UUID PRIMARY KEY,
    cloture BOOLEAN NOT NULL DEFAULT FALSE,
    cloture_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE embarquements (
    id UUID PRIMARY KEY,
    depart_id UUID NOT NULL,
    billet_id UUID NOT NULL UNIQUE,
    siege_numero INT NOT NULL,
    nom_passager VARCHAR(120) NOT NULL,
    numero_cni VARCHAR(60),
    contact_urgence VARCHAR(40),
    scanne_at TIMESTAMP WITH TIME ZONE NOT NULL
);
