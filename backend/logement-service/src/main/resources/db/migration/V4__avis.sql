-- logement-service : avis des locataires (EF-08, RG-17) et modération des avis signalés (EF-58, EF-60).

-- RG-17 : le locataire et le bailleur du bail sont retenus à la réception de bail.signe.
ALTER TABLE bail_connu ADD COLUMN etudiant_id UUID;
ALTER TABLE bail_connu ADD COLUMN bailleur_id UUID;
CREATE INDEX bail_connu_locataire_idx ON bail_connu (etudiant_id, bailleur_id);

CREATE TABLE avis (
    id                 UUID PRIMARY KEY,
    logement_id        UUID         NOT NULL REFERENCES logement (id),
    bailleur_id        UUID         NOT NULL,
    etudiant_id        UUID         NOT NULL,
    note               SMALLINT     NOT NULL CHECK (note BETWEEN 1 AND 5),
    commentaire        VARCHAR(500) NOT NULL,
    statut             VARCHAR(20)  NOT NULL CHECK (statut IN ('VISIBLE', 'SIGNALE', 'MASQUE')),
    motif_signalement  VARCHAR(500),
    cree_le            TIMESTAMPTZ  NOT NULL,
    signale_le         TIMESTAMPTZ,
    CONSTRAINT avis_unique_par_locataire UNIQUE (logement_id, etudiant_id)
);

CREATE INDEX avis_logement_idx ON avis (logement_id, statut);
CREATE INDEX avis_bailleur_idx ON avis (bailleur_id, statut);
CREATE INDEX avis_signales_idx ON avis (statut, signale_le);

-- Nouvelles actions tracées ; les lignes existantes ne sont pas modifiées (insertion seule).
ALTER TABLE journal_audit DROP CONSTRAINT journal_audit_action_check;
ALTER TABLE journal_audit ADD CONSTRAINT journal_audit_action_check
    CHECK (action IN ('ANNONCE_SUSPENDUE', 'ANNONCE_RETABLIE', 'SIGNALEMENT_CLASSE', 'AVIS_MASQUE', 'AVIS_CONSERVE'));
