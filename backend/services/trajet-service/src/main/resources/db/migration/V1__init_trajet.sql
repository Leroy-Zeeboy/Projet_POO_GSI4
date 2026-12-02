CREATE TABLE departs (
    id UUID PRIMARY KEY,
    ligne_id UUID NOT NULL,
    ville_depart VARCHAR(80) NOT NULL,
    ville_arrivee VARCHAR(80) NOT NULL,
    date_depart TIMESTAMP WITH TIME ZONE NOT NULL,
    classe_bus VARCHAR(20) NOT NULL,
    nombre_sieges INT NOT NULL,
    places_disponibles INT NOT NULL,
    prix_fcfa INT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE sieges_vendus (
    id UUID PRIMARY KEY,
    depart_id UUID NOT NULL REFERENCES departs(id),
    numero_siege INT NOT NULL,
    CONSTRAINT uk_depart_siege UNIQUE (depart_id, numero_siege)
);
