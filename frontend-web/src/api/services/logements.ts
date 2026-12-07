/** logement-service : annonces du bailleur (B03, B04), fiche détaillée (E03), favoris, modération (A03). */
import { api } from '../client'
import type { AnnonceSignalee, DemandeLogement, LogementDetail, Photo, ResumeAnnonce, StatutAnnonce } from '../types'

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

export const listerFavoris = () => api<ResumeAnnonce[]>('/api/favoris')
export const ajouterFavori = (id: string) => api<void>(`/api/favoris/${id}`, { methode: 'PUT' })
export const retirerFavori = (id: string) => api<void>(`/api/favoris/${id}`, { methode: 'DELETE' })

/** Contrat provisoire (EF-58) : endpoints de modération absents de l'openapi.yaml de logement-service. */
export const listerAnnoncesSignalees = () => api<AnnonceSignalee[]>('/api/logements/signalees')
export const suspendreAnnonce = (id: string, motif: string) =>
  api<ResumeAnnonce>(`/api/logements/${id}/suspension`, { methode: 'POST', corps: { motif } })
