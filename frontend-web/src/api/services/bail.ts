/** bail-service : visites (B06), dossiers (B05), réservations (E03 → E04), baux (B07). */
import { api } from '../client'
import type { Bail, Creneau, DecisionDossier, DecisionVisite, DemandeBail, DossierRecu, Dossier, EtatDesLieux, Reservation, StatutDossier, StatutVisite, Visite } from '../types'

export const listerVisitesRecues = (statut?: StatutVisite) =>
  api<Visite[]>('/api/visites/recues', { requete: { statut } })

export const deciderVisite = (id: string, decision: DecisionVisite) =>
  api<Visite>(`/api/visites/${id}/decision`, { methode: 'POST', corps: decision })

export const listerDossiersRecus = (statut?: StatutDossier) =>
  api<DossierRecu[]>('/api/dossiers/recus', { requete: { statut } })

export const deciderDossier = (id: string, decision: DecisionDossier) =>
  api<Dossier>(`/api/dossiers/${id}/decision`, { methode: 'POST', corps: decision })

export const ouvrirReservation = (logementId: string) =>
  api<Reservation>('/api/reservations', { methode: 'POST', corps: { logementId } })

export const preparerBail = (demande: DemandeBail) => api<Bail>('/api/baux', { methode: 'POST', corps: demande })
export const listerMesBaux = () => api<Bail[]>('/api/baux/miens')
export const lireBail = (id: string) => api<Bail>(`/api/baux/${id}`)
export const ouvrirBailPdf = (id: string) => api<Blob>(`/api/baux/${id}/pdf`, { binaire: true })
export const envoyerEnSignature = (id: string) => api<Bail>(`/api/baux/${id}/envoi-signature`, { methode: 'POST' })
export const signerBail = (id: string, otpId: string, code: string) =>
  api<Bail>(`/api/baux/${id}/signature`, { methode: 'POST', corps: { otpId, code } })

export const enregistrerEtatDesLieux = (id: string, formulaire: FormData) =>
  api<EtatDesLieux>(`/api/baux/${id}/etats-des-lieux`, { methode: 'POST', corps: formulaire })

export const terminerBail = (id: string, dateSortie: string) =>
  api<Bail>(`/api/baux/${id}/fin`, { methode: 'POST', corps: { dateSortie } })

/** E03 web : demande de visite gratuite (EF-25, RG-04) et dépôt de dossier (EF-28). */
export const demanderVisite = (demande: { logementId: string; date: string; creneau: Creneau }) =>
  api<Visite>('/api/visites', { methode: 'POST', corps: demande })

export const deposerDossier = (demande: { logementId: string; contactEtudiant: string; dateEntreeSouhaitee: string; message?: string }) =>
  api<Dossier>('/api/dossiers', { methode: 'POST', corps: demande })
