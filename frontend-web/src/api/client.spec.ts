import { afterEach, describe, expect, it, vi } from 'vitest'
import { api, construireUrl, definirFournisseurJeton, definirTransportBouchons, ErreurApi } from './client'

afterEach(() => {
  definirTransportBouchons(null)
  definirFournisseurJeton(() => null)
  vi.unstubAllGlobals()
})

describe('client HTTP', () => {
  it('construit la requête sans les valeurs vides et joint les tableaux', () => {
    expect(construireUrl('/api/x', { campus: 'SOA', type: undefined, budgetMax: '', equipements: ['GARDIEN', 'PARKING'] })).toBe('/api/x?campus=SOA&equipements=GARDIEN%2CPARKING')
  })

  it('envoie le jeton et la clé d’idempotence', async () => {
    const transport = vi.fn().mockResolvedValue({ statut: 202, corps: { id: 'p1' } })
    definirTransportBouchons(transport)
    definirFournisseurJeton(() => 'jeton')
    await api('/api/paiements', { methode: 'POST', corps: { type: 'INSCRIPTION' }, idempotence: 'cle-1' })
    expect(transport).toHaveBeenCalledWith('POST', '/api/paiements', { type: 'INSCRIPTION' }, { Authorization: 'Bearer jeton', 'Idempotency-Key': 'cle-1' })
  })

  it('transforme un ProblemDetail en ErreurApi avec les champs', async () => {
    definirTransportBouchons(vi.fn().mockResolvedValue({ statut: 400, corps: { detail: 'Invalide', champs: { titre: 'Trop court' } } }))
    const erreur = (await api('/api/logements').catch((e: unknown) => e)) as ErreurApi
    expect(erreur).toBeInstanceOf(ErreurApi)
    expect(erreur.statut).toBe(400)
    expect(erreur.champs).toEqual({ titre: 'Trop court' })
  })

  it('donne un message lisible quand le réseau est coupé', async () => {
    definirTransportBouchons(vi.fn().mockRejectedValue(new TypeError('Failed to fetch')))
    await expect(api('/api/catalogue/logements')).rejects.toThrow('Connexion impossible')
  })

  it('n’impose pas de Content-Type JSON à un envoi multipart', async () => {
    const fetchSimule = vi.fn().mockResolvedValue(new Response(JSON.stringify({ id: 'c1' }), { status: 201 }))
    vi.stubGlobal('fetch', fetchSimule)
    await api('/api/comptes/bailleurs', { methode: 'POST', corps: new FormData() })
    expect(fetchSimule.mock.calls[0][1].headers).not.toHaveProperty('Content-Type')
  })
})
