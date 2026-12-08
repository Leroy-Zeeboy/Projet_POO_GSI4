/**
 * Tableau de bord (A04, EF-59).
 * - Incidents : `GET /api/incidents/indicateurs` (contrat maintenance-service).
 * - Occupation et loyers moyens : contrat provisoire `GET /api/logements/stats`, prévu en S6
 *   par logement-service mais pas encore décrit dans son openapi.yaml (question ouverte).
 */
import { api } from '../client'
import type { Statistiques } from '../types'
import { lireIndicateursIncidents } from './incidents'

interface StatsLogements {
  tauxOccupationPourcent: number
  loyersMoyensParCampus: Statistiques['loyersMoyensParCampus']
}

export async function lireStatistiques(): Promise<Statistiques> {
  const [logements, incidents] = await Promise.all([api<StatsLogements>('/api/logements/stats'), lireIndicateursIncidents()])
  return { ...logements, ...incidents }
}
