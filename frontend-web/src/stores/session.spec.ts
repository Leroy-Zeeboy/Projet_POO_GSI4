import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useSession } from './session'

/** Jeton JWT factice (signature non vérifiée côté navigateur). */
function jwt(expireDansS: number, roles: string[] = ['ETUDIANT']): string {
  const charge = Buffer.from(JSON.stringify({ name: 'Aïcha', exp: Math.floor(Date.now() / 1000) + expireDansS, realm_access: { roles } })).toString('base64url')
  return `x.${charge}.y`
}

function reponseJetons(acces: string, rafraichissement = 'r-2') {
  return new Response(JSON.stringify({ access_token: acces, refresh_token: rafraichissement }), { status: 200, headers: { 'Content-Type': 'application/json' } })
}

/** Nouvelle « page » : un nouveau store relit le stockage, comme après un rechargement ou une réouverture du navigateur. */
function recharger() {
  setActivePinia(createPinia())
  return useSession()
}

describe('session', () => {
  beforeEach(() => {
    localStorage.clear()
    sessionStorage.clear()
    setActivePinia(createPinia())
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('affiche « Visiteur » sans connexion', () => {
    expect(useSession().statutProfil).toBe('Visiteur')
  })

  it('affiche « Étudiant inscrit » dans l’en-tête (EF-03)', () => {
    const session = useSession()
    session.choisirProfilDemo(['ETUDIANT', 'ETUDIANT_INSCRIT'])
    expect(session.statutProfil).toBe('Étudiant inscrit')
    expect(session.a('ETUDIANT_INSCRIT')).toBe(true)
  })

  it('reste connecté après fermeture de l’onglet ou du navigateur', () => {
    useSession().utiliserJetons({ acces: jwt(900, ['BAILLEUR']), rafraichissement: 'r-1' })

    const apres = recharger()
    expect(apres.connecte).toBe(true)
    expect(apres.a('BAILLEUR')).toBe(true)
  })

  it('renouvelle en silence un jeton expiré au démarrage, grâce au jeton de rafraîchissement', async () => {
    useSession().utiliserJetons({ acces: jwt(-60), rafraichissement: 'r-1' })
    const appel = vi.spyOn(globalThis, 'fetch').mockResolvedValue(reponseJetons(jwt(900, ['ETUDIANT', 'ETUDIANT_INSCRIT'])))

    const session = recharger()
    await session.reprendre()

    const corps = String(appel.mock.calls[0][1]?.body)
    expect(corps).toContain('grant_type=refresh_token')
    expect(corps).toContain('refresh_token=r-1')
    expect(session.a('ETUDIANT_INSCRIT')).toBe(true)
    expect(localStorage.getItem('logecampus.rafraichissement')).toBe('r-2')
  })

  it('se déconnecte proprement si Keycloak refuse le rafraîchissement (session expirée côté serveur)', async () => {
    useSession().utiliserJetons({ acces: jwt(-60), rafraichissement: 'r-1' })
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('{"error":"invalid_grant"}', { status: 400 }))

    const session = recharger()
    await session.reprendre()

    expect(session.connecte).toBe(false)
    expect(localStorage.getItem('logecampus.rafraichissement')).toBeNull()
  })

  it('renouvelle un jeton sur le point d’expirer avant un appel, une seule fois pour des appels simultanés', async () => {
    const session = useSession()
    session.utiliserJetons({ acces: jwt(20), rafraichissement: 'r-1' })
    const nouveau = jwt(900)
    const appel = vi.spyOn(globalThis, 'fetch').mockResolvedValue(reponseJetons(nouveau))

    const [a, b] = await Promise.all([session.jetonValide(), session.jetonValide()])

    expect(a).toBe(nouveau)
    expect(b).toBe(nouveau)
    expect(appel).toHaveBeenCalledTimes(1)
  })

  it('oublie tout à la déconnexion', () => {
    const session = useSession()
    session.utiliserJetons({ acces: jwt(900), rafraichissement: 'r-1' })
    vi.spyOn(window, 'location', 'get').mockReturnValue({ ...window.location, assign: vi.fn() } as Location)

    session.deconnecter()

    expect(localStorage.getItem('logecampus.jeton')).toBeNull()
    expect(localStorage.getItem('logecampus.rafraichissement')).toBeNull()
    expect(recharger().connecte).toBe(false)
  })

  it('jeton refusé par le serveur (clés Keycloak changées) : renouvelé, sinon session effacée', async () => {
    const session = useSession()
    session.utiliserJetons({ acces: jwt(900), rafraichissement: 'r-1' })
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response('{"error":"invalid_grant"}', { status: 400 }))

    expect(await session.jetonRefuse()).toBe(false)
    expect(session.connecte).toBe(false)
    expect(localStorage.getItem('logecampus.jeton')).toBeNull()
  })
})
