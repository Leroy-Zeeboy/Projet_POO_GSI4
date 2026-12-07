import { ErreurReseau } from '../api/erreurs'
import type { Paiement } from '../api/types'
import { etatFlux, montantLoyerIndicatif, suivrePaiement } from './suivi'

const base: Paiement = {
  id: 'p1',
  type: 'INSCRIPTION',
  statut: 'EN_ATTENTE',
  montantFcfa: 500,
  operateur: 'MTN',
  numeroPayeurMasque: '67•••••56',
  creeLe: '2026-12-07T10:00:00Z',
}
const sansAttente = { attendre: async () => undefined }

test('le suivi s’arrête dès la réponse de l’opérateur', async () => {
  const reponses: Paiement['statut'][] = ['EN_ATTENTE', 'CONFIRME']
  const lire = jest.fn(async () => ({ ...base, statut: reponses.shift()! }))
  const final = await suivrePaiement(lire, base, sansAttente)
  expect(final.statut).toBe('CONFIRME')
  expect(lire).toHaveBeenCalledTimes(2)
})

test('une coupure réseau n’est pas un échec de paiement', async () => {
  const lire = jest
    .fn<Promise<Paiement>, [string]>()
    .mockRejectedValueOnce(new ErreurReseau())
    .mockResolvedValueOnce({ ...base, statut: 'ECHEC' })
  const final = await suivrePaiement(lire, base, sansAttente)
  expect(final.statut).toBe('ECHEC')
})

test('après le délai, le paiement reste « En attente » : jamais confirmé côté client', async () => {
  const lire = jest.fn(async () => ({ ...base }))
  const final = await suivrePaiement(lire, base, { ...sansAttente, maxEssais: 3 })
  expect(final.statut).toBe('EN_ATTENTE')
  expect(etatFlux(final)).toBe('EN_ATTENTE')
})

test('loyer annuel indicatif = mensuel × 12', () => {
  expect(montantLoyerIndicatif(45000, 'ANNEE')).toBe(540000)
  expect(montantLoyerIndicatif(45000, 'MOIS')).toBe(45000)
})
