CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    depart_id UUID NOT NULL,
    siege_numero INT NOT NULL,
    passager_nom VARCHAR(120) NOT NULL,
    passager_telephone VARCHAR(30) NOT NULL,
    montant_fcfa INT NOT NULL,
    date_depart TIMESTAMP WITH TIME ZONE NOT NULL,
    statut VARCHAR(30) NOT NULL
);

CREATE TABLE billets (
    id UUID PRIMARY KEY,
    reservation_id UUID NOT NULL REFERENCES reservations(id),
    depart_id UUID NOT NULL,
    siege_numero INT NOT NULL,
    passager_nom VARCHAR(120) NOT NULL,
    passager_telephone VARCHAR(30) NOT NULL,
    montant_fcfa INT NOT NULL,
    date_depart TIMESTAMP WITH TIME ZONE NOT NULL,
    statut VARCHAR(20) NOT NULL,
    qr_contenu VARCHAR(255) NOT NULL
);
