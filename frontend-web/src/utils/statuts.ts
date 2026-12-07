/**
 * Statuts affichés en pastilles : un même statut porte le même mot partout (AGENTS.md, section 7).
 * Les libellés reprennent les descriptions des enums des contrats OpenAPI.
 */
export type Ton = 'succes' | 'attente' | 'echec' | 'neutre'

export interface StatutAffiche {
  libelle: string
  ton: Ton
}

const S = (libelle: string, ton: Ton): StatutAffiche => ({ libelle, ton })

const STATUTS = {
  bailleur: {
    EN_ATTENTE: S('En attente', 'attente'),
    VALIDE: S('Validé', 'succes'),
    CORRECTION_DEMANDEE: S('Correction demandée', 'attente'),
    REFUSE: S('Refusé', 'echec'),
    SUSPENDU: S('Suspendu', 'echec'),
  },
  annonce: {
    PUBLIEE: S('Publiée', 'succes'),
    RESERVEE: S('Réservée', 'attente'),
    LOUEE: S('Louée', 'neutre'),
    ARCHIVEE: S('Archivée', 'neutre'),
    SUSPENDUE: S('Suspendue', 'echec'),
  },
  visite: {
    EN_ATTENTE: S('En attente', 'attente'),
    CONFIRMEE: S('Confirmée', 'succes'),
    REPORTEE: S('Reportée', 'attente'),
    REFUSEE: S('Refusée', 'echec'),
  },
  dossier: {
    DEPOSE: S('Transmis', 'attente'),
    PIECES_DEMANDEES: S('Pièces demandées', 'attente'),
    ACCEPTE: S('Accepté', 'succes'),
    REFUSE: S('Refusé', 'echec'),
    BAIL_PREPARE: S('Bail préparé', 'succes'),
  },
  reservation: {
    EN_ATTENTE_PAIEMENT: S('En attente', 'attente'),
    CONFIRMEE: S('Réservation confirmée', 'succes'),
    ANNULEE: S('Annulée', 'neutre'),
    EXPIREE: S('Expirée', 'neutre'),
    CONVERTIE_EN_BAIL: S('Bail signé', 'succes'),
  },
  bail: {
    BROUILLON: S('Brouillon', 'neutre'),
    EN_ATTENTE_SIGNATURES: S('À signer', 'attente'),
    SIGNE: S('Signé par les deux parties', 'succes'),
    ACTIF: S('Actif', 'succes'),
    EN_RETARD: S('En retard', 'echec'),
    TERMINE: S('Terminé', 'neutre'),
    RESILIE: S('Résilié', 'neutre'),
  },
  paiement: {
    EN_ATTENTE: S('En attente', 'attente'),
    CONFIRME: S('Confirmé', 'succes'),
    ECHEC: S('Échec', 'echec'),
    REMBOURSE: S('Remboursé', 'neutre'),
  },
  echeance: {
    A_PAYER: S('À payer', 'attente'),
    PAYE: S('Payé', 'succes'),
    EN_RETARD: S('En retard', 'echec'),
  },
  incident: {
    RECU: S('Reçu', 'attente'),
    PLANIFIE: S('Intervention planifiée', 'attente'),
    RESOLU: S('Résolu', 'succes'),
    CONFIRME: S('Résolution confirmée', 'succes'),
    ROUVERT: S('Rouvert', 'echec'),
  },
  sessionCite: {
    FERMEE: S('Fermée', 'neutre'),
    OUVERTE: S('Ouverte', 'succes'),
    CLOTUREE: S('En étude', 'attente'),
    LISTE_VALIDEE: S('Validée', 'succes'),
  },
  candidatureCite: {
    A_COMPLETER: S('À compléter', 'attente'),
    DEPOSEE: S('Déposée', 'attente'),
    EN_ETUDE: S('En étude', 'attente'),
    ATTRIBUEE: S('Attribuée', 'succes'),
    REJETEE: S('Rejetée', 'echec'),
    LISTE_ATTENTE: S('Liste d’attente', 'attente'),
    DESISTEE: S('Désistée', 'neutre'),
  },
  etatDesLieux: {
    A_FAIRE: S('À faire', 'attente'),
    SIGNE: S('Signé', 'succes'),
  },
} satisfies Record<string, Record<string, StatutAffiche>>

export type Domaine = keyof typeof STATUTS

export function statutAffiche(domaine: Domaine, code: string): StatutAffiche {
  return (STATUTS[domaine] as Record<string, StatutAffiche>)[code] ?? S(code, 'neutre')
}
