/**
 * cite-service (G01 à G03) : types et appels, d'après backend/cite-service/src/main/resources/static/openapi.yaml.
 * Avec les bouchons actifs (VITE_BOUCHONS=true), les appels sont servis par ./bouchonsCite, qui suit le même contrat.
 * Montants en FCFA entiers ; aucun téléphone dans ce service (RG-02).
 */
import { api, bouchonsActifs, ErreurApi, type OptionsApi } from '@/api/client'
import type { Probleme } from '@/api/types'

export type EtatSession = 'FERMEE' | 'OUVERTE' | 'CLOTUREE' | 'LISTE_VALIDEE'
export type EtatCandidature = 'A_COMPLETER' | 'DEPOSEE' | 'EN_ETUDE' | 'ATTRIBUEE' | 'REJETEE' | 'LISTE_ATTENTE' | 'DESISTEE'
export type NiveauEtude = 'LICENCE_1' | 'LICENCE_2' | 'LICENCE_3' | 'MASTER' | 'DOCTORAT'
export type SituationSociale = 'AUCUNE_DIFFICULTE' | 'DIFFICULTE_MODEREE' | 'GRANDE_DIFFICULTE'
export type EtatElement = 'BON' | 'USAGE_NORMAL' | 'DEGRADE'
export type TypeEtatDesLieux = 'ENTREE' | 'SORTIE'
export type StatutEtatDesLieux = 'A_FAIRE' | 'SIGNE'

export interface Criteres {
  poidsInscriptionActive: number
  poidsEloignement: number
  poidsSituationSociale: number
  plafondEloignementKm: number
  publiesLe: string
}

export interface Session {
  id: string
  residence: string
  anneeAcademique: string
  chambresDisponibles: number
  cautionFcfa: number
  etat: EtatSession
  criteres: Criteres
  ouverteLe: string | null
  clotureeLe: string | null
  listeValideeLe: string | null
}

export interface CreationSession {
  residence: string
  anneeAcademique: string
  chambresDisponibles: number
  cautionFcfa: number
}

export interface Candidature {
  id: string
  sessionId: string
  matricule: string
  niveau: NiveauEtude
  inscriptionActive: boolean
  eloignementKm: number
  situationSociale: SituationSociale
  nombrePieces: number
  etat: EtatCandidature
  deposeeLe: string | null
  rangIndicatif: number | null
  nombreCandidats: number | null
  chambre: string | null
  dateLimiteAcceptation: string | null
  accepteeLe: string | null
  motifRejet: string | null
}

export interface LigneClassement {
  rang: number
  score: number
  retenue: boolean
  candidatureId: string
  matricule: string
  niveau: NiveauEtude
  inscriptionActive: boolean
  eloignementKm: number
  situationSociale: SituationSociale
  etat: EtatCandidature
  chambre: string | null
  dateLimiteAcceptation: string | null
  accepteeLe: string | null
}

export interface ElementEtatDesLieux {
  code: string
  libelle: string
  etat: EtatElement | null
  commentaire: string | null
  retenueFcfa: number
}

export interface EtatDesLieux {
  id: string
  candidatureId: string
  type: TypeEtatDesLieux
  statut: StatutEtatDesLieux
  elements: ElementEtatDesLieux[]
  nombrePhotos: number
  signeLe: string | null
  cautionRestitueeFcfa: number | null
}

export interface ChambreRemise {
  candidatureId: string
  matricule: string
  chambre: string
  accepteeLe: string
  cautionFcfa: number
  entree: EtatDesLieux | null
  sortie: EtatDesLieux | null
}

export interface Constat {
  code: string
  etat: EtatElement
  commentaire?: string
  retenueFcfa?: number
}

async function appel<T>(chemin: string, options: OptionsApi = {}): Promise<T> {
  if (!bouchonsActifs()) return api<T>(chemin, options)
  const { repondreCite } = await import('./bouchonsCite')
  const reponse = repondreCite(options.methode ?? 'GET', chemin, options.corps)
  if (reponse.statut >= 400) {
    const probleme = (reponse.corps ?? {}) as Probleme
    throw new ErreurApi(reponse.statut, probleme.detail ?? 'Une erreur est survenue.', probleme)
  }
  return reponse.corps as T
}

function fichier(f: File): FormData {
  const donnees = new FormData()
  donnees.append('fichier', f)
  return donnees
}

// G01
export const listerSessions = () => appel<Session[]>('/api/cite/sessions')
export const creerSession = (s: CreationSession) => appel<Session>('/api/cite/sessions', { methode: 'POST', corps: s })
export const ouvrirSession = (id: string) => appel<Session>(`/api/cite/sessions/${id}/ouverture`, { methode: 'POST' })
export const cloturerSession = (id: string) => appel<Session>(`/api/cite/sessions/${id}/cloture`, { methode: 'POST' })

// G02
export const obtenirClassement = (id: string) => appel<LigneClassement[]>(`/api/cite/sessions/${id}/classement`)
export const validerListe = (id: string) =>
  appel<LigneClassement[]>(`/api/cite/sessions/${id}/classement/validation`, { methode: 'POST' })
export const obtenirListeAttente = (id: string) => appel<Candidature[]>(`/api/cite/sessions/${id}/liste-attente`)
export const attribuerChambre = (candidatureId: string, chambre: string) =>
  appel<Candidature>(`/api/cite/candidatures/${candidatureId}/attribution`, { methode: 'POST', corps: { chambre } })
export const rejeterCandidature = (candidatureId: string, motif: string) =>
  appel<Candidature>(`/api/cite/candidatures/${candidatureId}/rejet`, { methode: 'POST', corps: { motif } })

// G03
export const listerChambresRemises = (sessionId: string) =>
  appel<ChambreRemise[]>(`/api/cite/sessions/${sessionId}/etats-des-lieux`)
export const ouvrirEtatDesLieux = (candidatureId: string, type: TypeEtatDesLieux) =>
  appel<EtatDesLieux>(`/api/cite/candidatures/${candidatureId}/etats-des-lieux`, { methode: 'POST', corps: { type } })
export const renseignerEtatDesLieux = (id: string, elements: Constat[]) =>
  appel<EtatDesLieux>(`/api/cite/etats-des-lieux/${id}/elements`, { methode: 'PUT', corps: { elements } })
export const ajouterPhotoEtatDesLieux = (id: string, photo: File) =>
  appel<EtatDesLieux>(`/api/cite/etats-des-lieux/${id}/photos`, { methode: 'POST', corps: fichier(photo) })
export const signerEtatDesLieux = (id: string) =>
  appel<EtatDesLieux>(`/api/cite/etats-des-lieux/${id}/signature`, { methode: 'POST' })

/** Libellés affichés : un même statut porte le même mot partout (AGENTS.md, section 7). */
export const LIBELLES_SESSION: Record<EtatSession, string> = {
  FERMEE: 'Fermée',
  OUVERTE: 'Ouverte',
  CLOTUREE: 'En étude',
  LISTE_VALIDEE: 'Validée',
}

export const LIBELLES_CANDIDATURE: Record<EtatCandidature, string> = {
  A_COMPLETER: 'À compléter',
  DEPOSEE: 'Déposée',
  EN_ETUDE: 'En étude',
  ATTRIBUEE: 'Attribuée',
  REJETEE: 'Rejetée',
  LISTE_ATTENTE: 'Liste d’attente',
  DESISTEE: 'Désistée',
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

export const LIBELLES_ELEMENT: Record<EtatElement, string> = {
  BON: 'Bon état',
  USAGE_NORMAL: 'Usure normale',
  DEGRADE: 'Dégradé',
}

export const LIBELLES_ETAT_DES_LIEUX: Record<StatutEtatDesLieux, string> = {
  A_FAIRE: 'À faire',
  SIGNE: 'Signé',
}

/** Liens de l'espace cité, pour la navigation secondaire. */
export const LIENS_CITE = [
  { nom: 'G01', texte: 'Session de candidatures' },
  { nom: 'G02', texte: 'Classement et attribution' },
  { nom: 'G03', texte: 'États des lieux' },
]

export const ANNEE_ACADEMIQUE = /^(\d{4})-(\d{4})$/

/** Année académique « 2026-2027 » : deux années consécutives. */
export function anneeAcademiqueValide(valeur: string): boolean {
  const correspondance = ANNEE_ACADEMIQUE.exec(valeur.trim())
  return !!correspondance && Number(correspondance[2]) === Number(correspondance[1]) + 1
}
