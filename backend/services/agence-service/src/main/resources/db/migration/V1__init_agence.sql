CREATE TABLE agences (
    id UUID PRIMARY KEY,
    nom VARCHAR(120) NOT NULL,
    ville VARCHAR(80) NOT NULL,
    telephone VARCHAR(30) NOT NULL
);

CREATE TABLE lignes (
    id UUID PRIMARY KEY,
    agence_id UUID NOT NULL REFERENCES agences(id),
    ville_depart VARCHAR(80) NOT NULL,
    ville_arrivee VARCHAR(80) NOT NULL,
    prix_classique INT NOT NULL,
    prix_vip INT NOT NULL,
    reduction_enfant_pourcent INT NOT NULL
);
