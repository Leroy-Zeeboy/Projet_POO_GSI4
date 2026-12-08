-- Une base par service (documentation/architecture.md, 1.2) + Keycloak.
CREATE DATABASE utilisateur;
CREATE DATABASE logement;
CREATE DATABASE bail;
CREATE DATABASE paiement;
CREATE DATABASE cite;
CREATE DATABASE keycloak;

\c logement
CREATE EXTENSION IF NOT EXISTS postgis;
