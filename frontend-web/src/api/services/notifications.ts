/** notification-service : alertes sur les nouvelles annonces (EF-24). */
import { api } from '../client'
import type { Alerte, DemandeAlerte } from '../types'

export const listerAlertes = () => api<Alerte[]>('/api/notifications/alertes')
export const creerAlerte = (demande: DemandeAlerte) =>
  api<Alerte>('/api/notifications/alertes', { methode: 'POST', corps: demande })
export const supprimerAlerte = (id: string) => api<void>(`/api/notifications/alertes/${id}`, { methode: 'DELETE' })
