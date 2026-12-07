import { creerCache, stockageMemoire } from './cache'
import { parametresReseau } from './economie'

test('une entrée devient périmée après sa durée de vie mais reste lisible (hors ligne)', async () => {
  let maintenant = 1_000
  const cache = creerCache(stockageMemoire(), () => maintenant)
  await cache.ecrire('catalogue', { total: 3 }, 60_000)
  expect(await cache.lire('catalogue')).toEqual({ valeur: { total: 3 }, perime: false })
  maintenant += 61_000
  expect(await cache.lire('catalogue')).toEqual({ valeur: { total: 3 }, perime: true })
})

test('vider ne retire que les entrées du cache', async () => {
  const stockage = stockageMemoire()
  await stockage.setItem('autre', 'x')
  const cache = creerCache(stockage)
  await cache.ecrire('a', 1, 10)
  await cache.vider()
  expect(await cache.lire('a')).toBeNull()
  expect(await stockage.getItem('autre')).toBe('x')
})

test('le mode économie de données réduit les pages, les photos et allonge le cache', () => {
  const eco = parametresReseau(true)
  const normal = parametresReseau(false)
  expect(eco.tailleDePage).toBeLessThan(normal.tailleDePage)
  expect(eco.chargerPhotosDetaillees).toBe(false)
  expect(eco.dureeCacheCatalogueMs).toBeGreaterThan(normal.dureeCacheCatalogueMs)
  expect(eco.qualitePhoto).toBeLessThan(normal.qualitePhoto)
})
