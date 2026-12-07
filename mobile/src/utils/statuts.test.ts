import { LIBELLES_STATUT, tonDuStatut } from './statuts'

test('chaque statut a son libellé commun', () => {
  expect(LIBELLES_STATUT.EN_ATTENTE).toBe('En attente')
  expect(LIBELLES_STATUT.ECHEC).toBe('Échec')
})

test('un échec ou un refus est affiché comme une erreur', () => {
  expect(tonDuStatut('ECHEC')).toBe('erreur')
  expect(tonDuStatut('REFUSE')).toBe('erreur')
  expect(tonDuStatut('EN_ATTENTE')).toBe('attente')
  expect(tonDuStatut('CONFIRME')).toBe('succes')
})
