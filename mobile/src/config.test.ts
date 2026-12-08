import { lireConfiguration } from './config'

test('les bouchons sont actifs par défaut et désactivables par variable d’environnement', () => {
  expect(lireConfiguration({}, undefined).bouchons).toBe(true)
  expect(lireConfiguration({ bouchons: false }, undefined).bouchons).toBe(false)
  expect(lireConfiguration({ bouchons: true }, 'false').bouchons).toBe(false)
  expect(lireConfiguration({ apiUrl: 'http://passerelle' }, undefined).apiUrl).toBe('http://passerelle')
})

test('adresse du serveur et de Keycloak réglables sans toucher app.json (téléphone sur le Wi-Fi)', () => {
  const config = lireConfiguration({ apiUrl: 'http://10.0.2.2:8080', keycloakUrl: 'http://10.0.2.2:8180' }, 'false', {
    apiUrl: 'http://192.168.1.20:8080',
    keycloakUrl: 'http://192.168.1.20:8180',
  })
  expect(config.apiUrl).toBe('http://192.168.1.20:8080')
  expect(config.keycloakUrl).toBe('http://192.168.1.20:8180')
  expect(config.bouchons).toBe(false)
  // Sans variable : valeurs d'app.json.
  expect(lireConfiguration({ apiUrl: 'http://10.0.2.2:8080' }, undefined, {}).apiUrl).toBe('http://10.0.2.2:8080')
})
