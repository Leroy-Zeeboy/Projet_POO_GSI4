-- utilisateur-service : comptes bailleurs, pièces justificatives, profil étudiant, OTP.
-- Exigences : EF-02 à EF-07, EF-34, EF-56 ; RG-01, RG-02, RG-03, RG-10.
-- Les identifiants sont ceux de Keycloak (claim « sub ») : un compte = un utilisateur Keycloak.

-- Compte bailleur (patron State : EN_ATTENTE, VALIDE, CORRECTION_DEMANDEE, REFUSE, SUSPENDU).
-- RG-02 : telephone_retrait ne sort jamais du service (ni DTO public, ni événement, ni log).
-- Il ne sert qu'à l'inscription et aux retraits (RG-10).
CREATE TABLE bailleur (
    id                 UUID PRIMARY KEY,
    nom_complet        VARCHAR(150) NOT NULL,
    telephone_retrait  VARCHAR(20)  NOT NULL,
    operateur_retrait  VARCHAR(10)  NOT NULL CHECK (operateur_retrait IN ('MTN', 'ORANGE')),
    type_piece         VARCHAR(10)  NOT NULL CHECK (type_piece IN ('CNI', 'PASSEPORT')),
    numero_piece       VARCHAR(50)  NOT NULL,
    adresse            VARCHAR(255) NOT NULL,
    statut             VARCHAR(25)  NOT NULL DEFAULT 'EN_ATTENTE'
        CHECK (statut IN ('EN_ATTENTE', 'VALIDE', 'CORRECTION_DEMANDEE', 'REFUSE', 'SUSPENDU')),
    motif_decision     VARCHAR(500),
    soumis_le          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    decide_le          TIMESTAMPTZ,
    decide_par         UUID,
    cree_le            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    modifie_le         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version            BIGINT       NOT NULL DEFAULT 0
);

-- File de validation de l'administrateur (A01) : les comptes en attente, du plus ancien au plus récent.
CREATE INDEX bailleur_statut_idx ON bailleur (statut, soumis_le);

-- Pièces déposées dans le bucket MinIO privé « pieces » (lecture admin par URL signée).
CREATE TABLE piece_justificative (
    id            UUID PRIMARY KEY,
    bailleur_id   UUID         NOT NULL REFERENCES bailleur (id),
    nature        VARCHAR(25)  NOT NULL CHECK (nature IN ('IDENTITE', 'PROPRIETE_OU_MANDAT')),
    cle_objet     VARCHAR(255) NOT NULL UNIQUE,
    type_mime     VARCHAR(100) NOT NULL,
    taille_octets BIGINT       NOT NULL CHECK (taille_octets > 0),
    deposee_le    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX piece_justificative_bailleur_idx ON piece_justificative (bailleur_id);

-- Profil étudiant et inscription (patron State : VISITEUR, PAIEMENT_EN_ATTENTE, INSCRIT).
-- Le passage à INSCRIT suit uniquement l'événement paiement.confirme de type INSCRIPTION (RG-01, RG-09).
-- Le numéro Mobile Money du payeur reste dans paiement-service : il n'est pas stocké ici.
CREATE TABLE etudiant (
    id                   UUID PRIMARY KEY,
    nom_complet          VARCHAR(150) NOT NULL,
    campus               VARCHAR(15)
        CHECK (campus IN ('YAOUNDE_1', 'DOUALA', 'DSCHANG', 'BUEA', 'SOA')),
    type_logement_prefere VARCHAR(15)
        CHECK (type_logement_prefere IN ('CHAMBRE', 'STUDIO', 'APPARTEMENT', 'MINI_CITE')),
    budget_max_fcfa      BIGINT       CHECK (budget_max_fcfa >= 0),
    statut_inscription   VARCHAR(20)  NOT NULL DEFAULT 'VISITEUR'
        CHECK (statut_inscription IN ('VISITEUR', 'PAIEMENT_EN_ATTENTE', 'INSCRIT')),
    recu_numero          VARCHAR(30)  UNIQUE,
    inscrit_le           TIMESTAMPTZ,
    cree_le              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    modifie_le           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version              BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT etudiant_inscrit_a_un_recu
        CHECK (statut_inscription <> 'INSCRIT' OR (recu_numero IS NOT NULL AND inscrit_le IS NOT NULL))
);

-- OTP envoyé par SMS et par e-mail (EF-04, EF-34) : seul le haché est stocké.
-- Durée de vie et nombre d'essais viennent de la configuration.
CREATE TABLE code_otp (
    id               UUID PRIMARY KEY,
    utilisateur_id   UUID         NOT NULL,
    finalite         VARCHAR(20)  NOT NULL CHECK (finalite IN ('INSCRIPTION', 'CONNEXION', 'SIGNATURE_BAIL')),
    reference_objet  UUID,
    code_hache       VARCHAR(100) NOT NULL,
    essais_restants  INTEGER      NOT NULL CHECK (essais_restants >= 0),
    expire_le        TIMESTAMPTZ  NOT NULL,
    consomme_le      TIMESTAMPTZ,
    cree_le          TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX code_otp_utilisateur_idx ON code_otp (utilisateur_id, finalite, cree_le DESC);
