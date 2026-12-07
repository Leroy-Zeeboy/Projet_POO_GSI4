// EF-29 : suivi du dossier en trois étapes.
import type { StatutDossier } from '../api/types'

export type EtatEtape = 'fait' | 'en-cours' | 'a-venir' | 'refuse'
export type Etape = { titre: string; etat: EtatEtape }

const TITRES = ['Visite et dossier', 'Validation du bailleur', 'Bail, caution et état des lieux']

export function etapesDossier(statut: StatutDossier, etape: number): Etape[] {
  return TITRES.map((titre, index) => {
    const numero = index + 1
    if (statut === 'REFUSE') return { titre, etat: numero === 1 ? 'fait' : numero === 2 ? 'refuse' : 'a-venir' }
    if (numero < etape) return { titre, etat: 'fait' }
    if (numero === etape) return { titre, etat: 'en-cours' }
    return { titre, etat: 'a-venir' }
  })
}
