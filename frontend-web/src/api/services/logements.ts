/** logement-service : annonces du bailleur (B03, B04), fiche détaillée (E03), favoris, modération (A03). */
import { api } from '../client'
import type { AnnonceSignalee, Avis, AvisSignale, DemandeLogement, LogementDetail, Photo, ResumeAnnonce, StatutAnnonce, SyntheseAvis } from '../types'

export const publierLogement = (demande: DemandeLogement) =>
  api<LogementDetail>('/api/logements', { methode: 'POST', corps: demande })

export const ajouterPhoto = (logementId: string, fichier: File) => {
  const formulaire = new FormData()
  formulaire.append('fichier', fichier)
  return api<Photo>(`/api/logements/${logementId}/photos`, { methode: 'POST', corps: formulaire })
}

export const listerMesAnnonces = (statut?: StatutAnnonce) =>
  api<ResumeAnnonce[]>('/api/logements/miens', { requete: { statut } })

export const lireLogement = (id: string) => api<LogementDetail>(`/api/logements/${id}`)

export const archiverLogement = (id: string) =>
  api<ResumeAnnonce>(`/api/logements/${id}/archivage`, { methode: 'POST' })

/** EF-16 : copie sans photos d'une annonce du bailleur. */
export const dupliquerLogement = (id: string) =>
  api<LogementDetail>(`/api/logements/${id}/duplication`, { methode: 'POST' })

/** EF-16 : tout ou rien ; montants en FCFA entiers. */
export const modifierLoyersEnLot = (loyers: { logementId: string; loyerMensuelFcfa: number }[]) =>
  api<ResumeAnnonce[]>('/api/logements/loyers', { methode: 'POST', corps: { loyers } })

export const listerFavoris = () => api<ResumeAnnonce[]>('/api/favoris')
export const ajouterFavori = (id: string) => api<void>(`/api/favoris/${id}`, { methode: 'PUT' })
export const retirerFavori = (id: string) => api<void>(`/api/favoris/${id}`, { methode: 'DELETE' })

/** Contrat provisoire (EF-58) : endpoints de modération absents de l'openapi.yaml de logement-service. */
// EF-08, RG-17 : avis des locataires ; A03 : modération des avis signalés.
export const listerAvis = (logementId: string) => api<SyntheseAvis>(`/api/logements/${logementId}/avis`)
export const deposerAvis = (logementId: string, note: number, commentaire: string) =>
  api<Avis>(`/api/logements/${logementId}/avis`, { methode: 'POST', corps: { note, commentaire } })
export const signalerAvis = (avisId: string, motif: string) =>
  api<void>(`/api/logements/avis/${avisId}/signalement`, { methode: 'POST', corps: { motif } })
export const listerAvisSignales = () => api<AvisSignale[]>('/api/logements/avis/signales')
export const modererAvis = (avisId: string, decision: 'MASQUER' | 'CONSERVER', motif?: string) =>
  api<Avis>(`/api/logements/avis/${avisId}/moderation`, { methode: 'POST', corps: { decision, motif } })

export const listerAnnoncesSignalees = () => api<AnnonceSignalee[]>('/api/logements/signalees')
export const suspendreAnnonce = (id: string, motif: string) =>
  api<ResumeAnnonce>(`/api/logements/${id}/suspension`, { methode: 'POST', corps: { motif } })
