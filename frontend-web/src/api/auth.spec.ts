import { describe, expect, it } from 'vitest'
import { calculerDefi, genererVerificateur, lireJeton } from './auth'

describe('connexion PKCE', () => {
  it('calcule le défi S256 de l’exemple de la RFC 7636', async () => {
    expect(await calculerDefi('dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk')).toBe('E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM')
  })

  it('génère un vérificateur aléatoire en base64url', () => {
    const v = genererVerificateur()
    expect(v).toMatch(/^[A-Za-z0-9_-]{43}$/)
    expect(genererVerificateur()).not.toBe(v)
  })

  it('lit les rôles du royaume dans le jeton', () => {
    // Charge utile JWT : JSON encodé en UTF-8 puis en base64url.
    const charge = Buffer.from(JSON.stringify({ name: 'Loïc', exp: 10, realm_access: { roles: ['BAILLEUR'] } })).toString('base64url')
    expect(lireJeton(`x.${charge}.y`)).toEqual({ nom: 'Loïc', roles: ['BAILLEUR'], expireA: 10000 })
  })
})
