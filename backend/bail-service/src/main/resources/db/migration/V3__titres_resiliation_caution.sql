-- bail-service : données d'affichage reprises du logement à la création, caution du bail, résiliation anticipée.
-- Exigences : EF-25, EF-29, EF-30, EF-31, EF-43 ; RG-06, RG-08.

-- Titre du logement copié depuis logement-service (contrôle immédiat), pour les listes E05, E07, E09, B05.
ALTER TABLE visite ADD COLUMN titre_logement VARCHAR(120);
ALTER TABLE dossier ADD COLUMN titre_logement VARCHAR(120);
ALTER TABLE dossier ADD COLUMN nom_etudiant VARCHAR(150);
ALTER TABLE bail ADD COLUMN titre_logement VARCHAR(120);

-- Réservation : bailleur du logement (annulation par le bailleur, EF-31) et motif d'annulation ou d'expiration.
ALTER TABLE reservation ADD COLUMN bailleur_id UUID;
ALTER TABLE reservation ADD COLUMN titre_logement VARCHAR(120);
ALTER TABLE reservation ADD COLUMN motif_annulation VARCHAR(25)
    CHECK (motif_annulation IN ('REFUS_BAILLEUR', 'ANNULATION_BAILLEUR', 'ANNULATION_ETUDIANT', 'EXPIREE'));

-- Tâche d'expiration (RG-06) : réservations confirmées par échéance.
CREATE INDEX reservation_expiration_idx ON reservation (expire_le) WHERE statut = 'CONFIRMEE';

-- RG-08 : le bail n'est actif qu'avec la caution payée.
ALTER TABLE bail ADD COLUMN caution_payee BOOLEAN NOT NULL DEFAULT false;

-- EF-43 : résiliation anticipée ; la sortie a lieu au plus tôt à la date d'effet (fin du préavis).
ALTER TABLE bail ADD COLUMN date_effet_resiliation DATE;
ALTER TABLE bail ADD COLUMN resiliation_demandee_le TIMESTAMPTZ;
