import { lireConfiguration } from './config'

test('les bouchons sont actifs par défaut et désactivables par variable d’environnement', () => {
  expect(lireConfiguration({}, undefined).bouchons).toBe(true)
  expect(lireConfiguration({ bouchons: false }, undefined).bouchons).toBe(false)
  expect(lireConfiguration({ bouchons: true }, 'false').bouchons).toBe(false)
  expect(lireConfiguration({ apiUrl: 'http://passerelle' }, undefined).apiUrl).toBe('http://passerelle')
})
