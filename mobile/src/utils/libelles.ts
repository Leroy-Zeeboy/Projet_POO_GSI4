// Libellés d'interface : un même statut porte le même mot partout (AGENTS.md, section 7).
// Les mots viennent des descriptions des enums dans les contrats OpenAPI.
import type {
  Conseil,
  Creneau,
  Equipement,
  NiveauEtude,
  Operateur,
  StatutBail,
  EtatCandidature,
  SituationSociale,
  StatutDossier,
  StatutEcheance,
  StatutIncident,
  StatutInscription,
  StatutPaiement,
  StatutReservation,
  StatutVisite,
  TypeIncident,
  TypeLogement,
  TypeNotification,
  TypePaiement,
} from '../api/types'
import type { Pastille } from './statuts'

export const LIBELLES_CAMPUS: Record<string, string> = {
  YAOUNDE_1: 'Yaoundé I Ngoa-Ekellé',
  DOUALA: 'Douala',
  DSCHANG: 'Dschang',
  BUEA: 'Buéa',
  SOA: 'Soa',
}
/** Un code inconnu (nouveau campus) s'affiche tel quel (contrat recherche-service). */
export const libelleCampus = (code: string) => LIBELLES_CAMPUS[code] ?? code

export const LIBELLES_TYPE: Record<TypeLogement, string> = {
  CHAMBRE: 'Chambre',
  STUDIO: 'Studio',
  APPARTEMENT: 'Appartement',
  MINI_CITE: 'Mini-cité',
}

export const LIBELLES_EQUIPEMENT: Record<Equipement, string> = {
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

export const LIBELLES_CRENEAU: Record<Creneau, string> = {
  H09_11: '9 h-11 h',
  H11_13: '11 h-13 h',
  H14_16: '14 h-16 h',
  H16_18: '16 h-18 h',
}

export const LIBELLES_OPERATEUR: Record<Operateur, string> = { MTN: 'MTN MoMo', ORANGE: 'Orange Money' }

export const LIBELLES_TYPE_PAIEMENT: Record<TypePaiement, string> = {
  INSCRIPTION: 'Inscription',
  CAUTION: 'Caution',
  LOYER: 'Loyer',
}

export const LIBELLES_TYPE_INCIDENT: Record<TypeIncident, string> = {
  PLOMBERIE: 'Plomberie ou fuite',
  ELECTRICITE: 'Électricité',
  SECURITE: 'Sécurité',
  AUTRE: 'Autre',
}

export const LIBELLES_NIVEAU: Record<NiveauEtude, string> = {
  LICENCE_1: 'Licence 1',
  LICENCE_2: 'Licence 2',
  LICENCE_3: 'Licence 3',
  MASTER: 'Master',
  DOCTORAT: 'Doctorat',
}

export const LIBELLES_SITUATION: Record<SituationSociale, string> = {
  AUCUNE_DIFFICULTE: 'Aucune difficulté',
  DIFFICULTE_MODEREE: 'Difficulté modérée',
  GRANDE_DIFFICULTE: 'Grande difficulté',
}

/** Types de notification qui concernent l'étudiant (COMPTE et RETRAIT sont propres au bailleur). */
export const LIBELLES_NOTIFICATION: Partial<Record<TypeNotification, string>> = {
  INSCRIPTION: 'Inscription',
  PAIEMENT: 'Paiements',
  VISITE: 'Visites',
  DOSSIER: 'Dossiers',
  RESERVATION: 'Réservations',
  BAIL: 'Bail',
  LOYER: 'Loyers',
  ALERTE: 'Alertes nouvelles annonces',
  INCIDENT: 'Incidents',
  CITE: 'Cité universitaire',
}

export const CONSEILS: Record<Conseil, string> = {
  AUGMENTER_BUDGET: 'Augmentez votre budget.',
  CHANGER_TYPE: 'Essayez un autre type de logement.',
  ELARGIR_DISTANCE: 'Élargissez la distance au campus.',
  RETIRER_EQUIPEMENTS: 'Retirez des équipements demandés.',
}

export const PASTILLE_INSCRIPTION: Record<StatutInscription, Pastille> = {
  VISITEUR: { libelle: 'Visiteur', ton: 'neutre' },
  PAIEMENT_EN_ATTENTE: { libelle: 'En attente', ton: 'attente' },
  INSCRIT: { libelle: 'Étudiant inscrit', ton: 'succes' },
}

export const PASTILLE_VISITE: Record<StatutVisite, Pastille> = {
  EN_ATTENTE: { libelle: 'En attente', ton: 'attente' },
  CONFIRMEE: { libelle: 'Confirmée', ton: 'succes' },
  REPORTEE: { libelle: 'Reportée', ton: 'attente' },
  REFUSEE: { libelle: 'Refusée', ton: 'erreur' },
}

export const PASTILLE_DOSSIER: Record<StatutDossier, Pastille> = {
  DEPOSE: { libelle: 'Transmis', ton: 'attente' },
  PIECES_DEMANDEES: { libelle: 'Pièces demandées', ton: 'attente' },
  ACCEPTE: { libelle: 'Accepté', ton: 'succes' },
  REFUSE: { libelle: 'Refusé', ton: 'erreur' },
  BAIL_PREPARE: { libelle: 'Bail préparé', ton: 'succes' },
}

export const PASTILLE_RESERVATION: Record<StatutReservation, Pastille> = {
  EN_ATTENTE_PAIEMENT: { libelle: 'En attente', ton: 'attente' },
  CONFIRMEE: { libelle: 'Réservation confirmée', ton: 'succes' },
  ANNULEE: { libelle: 'Annulée', ton: 'neutre' },
  EXPIREE: { libelle: 'Expirée', ton: 'neutre' },
  CONVERTIE_EN_BAIL: { libelle: 'Bail signé', ton: 'succes' },
}

/** EF-38 : « Confirmé », « Échec non encaissé ». */
export const PASTILLE_PAIEMENT: Record<StatutPaiement, Pastille> = {
  EN_ATTENTE: { libelle: 'En attente', ton: 'attente' },
  CONFIRME: { libelle: 'Confirmé', ton: 'succes' },
  ECHEC: { libelle: 'Échec, non encaissé', ton: 'erreur' },
  REMBOURSE: { libelle: 'Remboursé', ton: 'neutre' },
}

export const PASTILLE_ECHEANCE: Record<StatutEcheance, Pastille> = {
  A_PAYER: { libelle: 'À payer', ton: 'attente' },
  PAYE: { libelle: 'Payé', ton: 'succes' },
  EN_RETARD: { libelle: 'En retard', ton: 'erreur' },
}

export const PASTILLE_BAIL: Record<StatutBail, Pastille> = {
  BROUILLON: { libelle: 'Brouillon', ton: 'neutre' },
  EN_ATTENTE_SIGNATURES: { libelle: 'À signer', ton: 'attente' },
  SIGNE: { libelle: 'Signé par les deux parties', ton: 'succes' },
  ACTIF: { libelle: 'Actif', ton: 'succes' },
  EN_RETARD: { libelle: 'En retard', ton: 'erreur' },
  TERMINE: { libelle: 'Terminé', ton: 'neutre' },
  RESILIE: { libelle: 'Résilié', ton: 'neutre' },
}

export const PASTILLE_INCIDENT: Record<StatutIncident, Pastille> = {
  RECU: { libelle: 'Reçu', ton: 'attente' },
  PLANIFIE: { libelle: 'Intervention planifiée', ton: 'attente' },
  RESOLU: { libelle: 'Résolu', ton: 'succes' },
  CONFIRME: { libelle: 'Résolution confirmée', ton: 'succes' },
  ROUVERT: { libelle: 'Rouvert', ton: 'erreur' },
}

export const PASTILLE_CANDIDATURE: Record<EtatCandidature, Pastille> = {
  A_COMPLETER: { libelle: 'À compléter', ton: 'attente' },
  DEPOSEE: { libelle: 'Déposée', ton: 'attente' },
  EN_ETUDE: { libelle: 'En étude', ton: 'attente' },
  ATTRIBUEE: { libelle: 'Attribuée', ton: 'succes' },
  REJETEE: { libelle: 'Rejetée', ton: 'erreur' },
  LISTE_ATTENTE: { libelle: 'Liste d’attente', ton: 'attente' },
  DESISTEE: { libelle: 'Désistée', ton: 'neutre' },
}

/** « 12 logements » (EF-19). */
export function compteurLogements(total: number): string {
  return `${total} ${total > 1 ? 'logements' : 'logement'}`
}

/** EF-18 : le libellé du budget suit la période choisie. */
export function libelleBudget(annuel: boolean): string {
  return annuel ? 'Budget maximum par an (FCFA)' : 'Budget maximum par mois (FCFA)'
}
