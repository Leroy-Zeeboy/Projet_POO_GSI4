/** Libellés français des codes des contrats (documentation/interfaces.md, cahier des charges). */
import type { Campus, Creneau, Equipement, NatureMouvement, NatureTransaction, Operateur, TypeIncident, TypeLogement } from '@/api/types'

export const CAMPUS: Record<Campus, string> = {
  YAOUNDE_1: 'Yaoundé I (Ngoa-Ekellé)',
  DOUALA: 'Douala',
  DSCHANG: 'Dschang',
  BUEA: 'Buéa',
  SOA: 'Soa',
}

/** Un code de campus inconnu reste affiché tel quel (contrat recherche-service). */
export function libelleCampus(code: string): string {
  return CAMPUS[code as Campus] ?? code
}

export const TYPES_LOGEMENT: Record<TypeLogement, string> = {
  CHAMBRE: 'Chambre',
  STUDIO: 'Studio',
  APPARTEMENT: 'Appartement',
  MINI_CITE: 'Mini-cité',
}

export const EQUIPEMENTS: Record<Equipement, string> = {
  EAU_INCLUSE: 'Eau incluse',
  EAU_COURANTE: 'Eau courante',
  FORAGE: 'Forage',
  ELECTRICITE_PREPAYEE: 'Électricité prépayée',
  COMPTEUR_INDIVIDUEL: 'Compteur individuel',
  DOUCHE_INTERNE: 'Douche interne',
  ESPACE_CUISINE: 'Espace cuisine',
  GARDIEN: 'Gardien',
  SECURITE_24H: 'Sécurité 24 h/24',
  PARKING: 'Parking',
}

export const CRENEAUX: Record<Creneau, string> = {
  H09_11: '9 h-11 h',
  H11_13: '11 h-13 h',
  H14_16: '14 h-16 h',
  H16_18: '16 h-18 h',
}

export const OPERATEURS: Record<Operateur, string> = {
  MTN: 'MTN MoMo',
  ORANGE: 'Orange Money',
}

export const NATURES_MOUVEMENT: Record<NatureMouvement, string> = {
  CAUTION: 'Caution',
  LOYER: 'Loyer',
  RETRAIT: 'Retrait',
  RETRAIT_ANNULE: 'Retrait annulé',
  REMBOURSEMENT_CAUTION: 'Remboursement de caution',
  RESTITUTION_CAUTION: 'Restitution de caution',
}

export const NATURES_TRANSACTION: Record<NatureTransaction, string> = {
  INSCRIPTION: 'Inscription',
  ...NATURES_MOUVEMENT,
  RETRAIT: 'Retrait',
}

export const TYPES_INCIDENT: Record<TypeIncident, string> = {
  PLOMBERIE: 'Plomberie ou fuite',
  ELECTRICITE: 'Électricité',
  SECURITE: 'Sécurité',
  AUTRE: 'Autre',
}
