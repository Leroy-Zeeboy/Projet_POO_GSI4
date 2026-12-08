import { etapesDossier } from './dossier'

test('EF-29 : trois étapes suivant l’avancement du dossier', () => {
  expect(etapesDossier('DEPOSE', 1).map((e) => e.etat)).toEqual(['en-cours', 'a-venir', 'a-venir'])
  expect(etapesDossier('ACCEPTE', 3).map((e) => e.etat)).toEqual(['fait', 'fait', 'en-cours'])
  expect(etapesDossier('REFUSE', 2).map((e) => e.etat)).toEqual(['fait', 'refuse', 'a-venir'])
})
