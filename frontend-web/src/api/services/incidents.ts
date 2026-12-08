/** maintenance-service : incidents des locataires (B09) et indicateurs (A04). */
import { api } from '../client'
import type { Incident, IndicateursIncidents, StatutIncident } from '../types'

export const listerIncidentsRecus = (statut?: StatutIncident) =>
  api<Incident[]>('/api/incidents/recus', { requete: { statut } })

/** RECU ou ROUVERT → PLANIFIE ; la réponse est visible du locataire (EF-45). */
export const planifierIntervention = (id: string, reponse: string, dateIntervention?: string) =>
  api<Incident>(`/api/incidents/${id}/planification`, { methode: 'POST', corps: { reponse, dateIntervention } })

/** PLANIFIE → RESOLU ; le locataire confirme ou rouvre ensuite (RG-13). */
export const marquerResolu = (id: string, reponse?: string) =>
  api<Incident>(`/api/incidents/${id}/resolution`, { methode: 'POST', corps: reponse ? { reponse } : {} })

export const lireIndicateursIncidents = () => api<IndicateursIncidents>('/api/incidents/indicateurs')
