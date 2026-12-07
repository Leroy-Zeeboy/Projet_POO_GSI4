/** Un même statut porte le même mot partout (AGENTS.md, section 7 ; interfaces.md, section 5). */
export type Statut = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC' | 'RESOLU' | 'VALIDE' | 'REFUSE'

export const LIBELLES_STATUT: Record<Statut, string> = {
  EN_ATTENTE: 'En attente',
  CONFIRME: 'Confirmé',
  ECHEC: 'Échec',
  RESOLU: 'Résolu',
  VALIDE: 'Validé',
  REFUSE: 'Refusé',
}

export type Ton = 'succes' | 'erreur' | 'attente' | 'neutre'

export function tonDuStatut(statut: Statut): Ton {
  if (statut === 'ECHEC' || statut === 'REFUSE') return 'erreur'
  if (statut === 'EN_ATTENTE') return 'attente'
  return 'succes'
}

export const COULEURS_TON: Record<Ton, { fond: string; texte: string }> = {
  succes: { fond: '#D3F0DF', texte: '#0D573A' },
  erreur: { fond: '#FBE3E3', texte: '#8A1C1C' },
  attente: { fond: '#FDF1D6', texte: '#7A5A00' },
  neutre: { fond: '#E4E9E6', texte: '#152A22' },
}

/** Pastille d'un statut métier : libellé du contrat OpenAPI et ton d'affichage. */
export type Pastille = { libelle: string; ton: Ton }
