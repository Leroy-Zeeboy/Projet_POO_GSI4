import { afterEach, describe, expect, it, vi } from 'vitest'
import { api, construireUrl, definirFournisseurJeton, definirGestionnaireRefus, definirTransportBouchons, ErreurApi } from './client'

afterEach(() => {
  definirTransportBouchons(null)
  definirFournisseurJeton(() => null)
  definirGestionnaireRefus(async () => false)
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

  it('n’envoie jamais de jeton sur une route publique (création de compte)', async () => {
    const transport = vi.fn().mockResolvedValue({ statut: 201, corps: { utilisateurId: 'u1' } })
    definirTransportBouchons(transport)
    definirFournisseurJeton(() => 'jeton-perime')
    await api('/api/comptes/inscription', { methode: 'POST', corps: {}, public: true })
    expect(transport.mock.calls[0][3]).not.toHaveProperty('Authorization')
  })

  it('jeton refusé (401) : renouvelé une fois puis la requête est rejouée', async () => {
    let jeton = 'ancien'
    const transport = vi.fn().mockImplementation(async (_m: string, _u: string, _c: unknown, entetes: Record<string, string>) =>
      entetes.Authorization === 'Bearer nouveau' ? { statut: 200, corps: { ok: true } } : { statut: 401, corps: {} })
    definirTransportBouchons(transport)
    definirFournisseurJeton(() => jeton)
    const gestionnaire = vi.fn(async () => {
      jeton = 'nouveau'
      return true
    })
    definirGestionnaireRefus(gestionnaire)

    await expect(api('/api/comptes/etudiants/moi')).resolves.toEqual({ ok: true })
    expect(gestionnaire).toHaveBeenCalledTimes(1)
    expect(transport).toHaveBeenCalledTimes(2)
  })

  it('jeton refusé et non renouvelable : la requête part sans jeton une fois la session effacée', async () => {
    let jeton: string | null = 'invalide'
    const transport = vi.fn().mockImplementation(async (_m: string, _u: string, _c: unknown, entetes: Record<string, string>) =>
      entetes.Authorization ? { statut: 401, corps: {} } : { statut: 200, corps: { public: true } })
    definirTransportBouchons(transport)
    definirFournisseurJeton(() => jeton)
    definirGestionnaireRefus(async () => {
      jeton = null
      return false
    })

    await expect(api('/api/catalogue/logements')).resolves.toEqual({ public: true })
  })
})
