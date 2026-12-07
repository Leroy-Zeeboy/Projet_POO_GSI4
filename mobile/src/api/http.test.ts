import { creerCache, stockageMemoire } from '../cache/cache'
import { ErreurApi, ErreurReseau } from './erreurs'
import { chaineRequete, creerClientHttp } from './http'

function reponse(status: number, corps?: unknown, entetes: Record<string, string> = {}) {
  return {
    ok: status >= 200 && status < 300,
    status,
    text: async () => (corps === undefined ? '' : JSON.stringify(corps)),
    json: async () => corps,
    headers: { get: (nom: string) => entetes[nom] ?? null },
  } as unknown as Response
}

function client(fetch: jest.Mock, jeton: string | null = 'JETON') {
  return creerClientHttp({
    baseUrl: 'http://passerelle',
    obtenirJeton: async () => jeton,
    cache: creerCache(stockageMemoire()),
    dureeCacheCatalogueMs: () => 60_000,
    fetch: fetch as unknown as typeof globalThis.fetch,
  })
}

test('paramètres de requête : valeurs vides ignorées, listes séparées par des virgules', () => {
  expect(chaineRequete({ campus: 'DOUALA', type: undefined, equipements: ['GARDIEN', 'PARKING'], page: 0 })).toBe(
    '?campus=DOUALA&equipements=GARDIEN%2CPARKING&page=0',
  )
})

test('le catalogue public part sans jeton ; le paiement porte jeton et Idempotency-Key, sans montant', async () => {
  const fetch = jest.fn().mockResolvedValue(reponse(200, { page: 0, taille: 20, total: 0, conseils: [], elements: [] }))
  const api = client(fetch)
  await api.rechercherCatalogue({ campus: 'SOA', periode: 'ANNEE' })
  expect(fetch.mock.calls[0][0]).toBe('http://passerelle/api/catalogue/logements?campus=SOA&periode=ANNEE')
  expect(fetch.mock.calls[0][1].headers.Authorization).toBeUndefined()

  fetch.mockResolvedValue(reponse(202, { id: 'p1', statut: 'EN_ATTENTE' }))
  await api.creerPaiement({ type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123456', nomComplet: 'Aïcha' }, 'cle-1')
  const [url, options] = fetch.mock.calls[1]
  expect(url).toBe('http://passerelle/api/paiements')
  expect(options.headers.Authorization).toBe('Bearer JETON')
  expect(options.headers['Idempotency-Key']).toBe('cle-1')
  expect(JSON.parse(options.body)).not.toHaveProperty('montantFcfa')
})

test('réseau coupé : le catalogue revient du cache local', async () => {
  const fetch = jest.fn().mockResolvedValueOnce(reponse(200, { page: 0, taille: 20, total: 1, conseils: [], elements: [] }))
  const cache = creerCache(stockageMemoire())
  let maintenant = 0
  const api = creerClientHttp({ baseUrl: 'http://p', obtenirJeton: async () => null, cache, dureeCacheCatalogueMs: () => 0, fetch })
  await api.rechercherCatalogue({})
  fetch.mockRejectedValueOnce(new TypeError('Network request failed'))
  maintenant += 1
  await expect(api.rechercherCatalogue({})).resolves.toMatchObject({ total: 1 })
  fetch.mockRejectedValueOnce(new TypeError('Network request failed'))
  await expect(api.listerVisites()).rejects.toBeInstanceOf(ErreurReseau)
})

test('erreur ProblemDetail : message français, champs et paiement déjà en attente', async () => {
  const fetch = jest.fn().mockResolvedValue(reponse(409, { detail: 'Inscription déjà en attente', paiementId: 'p9' }))
  const erreur = await client(fetch)
    .creerPaiement({ type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123456', nomComplet: 'Aïcha' }, 'k')
    .catch((e) => e)
  expect(erreur).toBeInstanceOf(ErreurApi)
  expect(erreur.message).toBe('Inscription déjà en attente')
  expect(erreur.details.paiementId).toBe('p9')
})
