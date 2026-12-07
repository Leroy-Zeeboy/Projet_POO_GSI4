// Connexion Keycloak (code d'autorisation + PKCE S256, client public `mobile`) et variante bouchon.
// Les jetons restent en mémoire : rien n'est écrit sur l'appareil ni journalisé (AGENTS.md, section 10).
import * as AuthSession from 'expo-auth-session'
import * as WebBrowser from 'expo-web-browser'
import { useCallback, useMemo, useRef, useState } from 'react'
import type { Configuration } from '../config'
import { jetonAExpire, pointsKeycloak } from './keycloak'

WebBrowser.maybeCompleteAuthSession()

export type Authentification = {
  connecte: boolean
  connexion: () => Promise<void>
  deconnexion: () => Promise<void>
  obtenirJeton: () => Promise<string | null>
  /** Force un nouveau jeton (nouveaux rôles après l'inscription). */
  rafraichir: () => Promise<void>
}

type Jetons = { acces: string; rafraichissement?: string }

export function useAuthKeycloak(config: Configuration): Authentification {
  const points = useMemo(() => pointsKeycloak(config), [config])
  const redirectUri = useMemo(() => AuthSession.makeRedirectUri({ scheme: 'logecampus', path: 'connexion' }), [])
  const [requete, , ouvrir] = AuthSession.useAuthRequest(
    {
      clientId: config.keycloakClient,
      redirectUri,
      scopes: ['openid', 'profile'],
      usePKCE: true,
      responseType: AuthSession.ResponseType.Code,
    },
    points,
  )
  const jetons = useRef<Jetons | null>(null)
  const [connecte, setConnecte] = useState(false)

  const oublier = useCallback(() => {
    jetons.current = null
    setConnecte(false)
  }, [])

  const renouveler = useCallback(async () => {
    const rafraichissement = jetons.current?.rafraichissement
    if (!rafraichissement) return oublier()
    try {
      const reponse = await AuthSession.refreshAsync({ clientId: config.keycloakClient, refreshToken: rafraichissement }, points)
      jetons.current = { acces: reponse.accessToken, rafraichissement: reponse.refreshToken ?? rafraichissement }
    } catch {
      oublier()
    }
  }, [config.keycloakClient, points, oublier])

  return {
    connecte,
    connexion: async () => {
      if (!requete) throw new Error('Connexion indisponible pour le moment. Réessayez.')
      const resultat = await ouvrir()
      if (resultat.type !== 'success' || !requete.codeVerifier) return
      const reponse = await AuthSession.exchangeCodeAsync(
        {
          clientId: config.keycloakClient,
          code: resultat.params.code,
          redirectUri,
          extraParams: { code_verifier: requete.codeVerifier },
        },
        points,
      )
      jetons.current = { acces: reponse.accessToken, rafraichissement: reponse.refreshToken }
      setConnecte(true)
    },
    deconnexion: async () => {
      const rafraichissement = jetons.current?.rafraichissement
      oublier()
      if (rafraichissement) {
        await AuthSession.revokeAsync({ clientId: config.keycloakClient, token: rafraichissement }, points).catch(() => false)
      }
    },
    obtenirJeton: async () => {
      if (!jetons.current) return null
      if (jetonAExpire(jetons.current.acces)) await renouveler()
      return jetons.current?.acces ?? null
    },
    rafraichir: renouveler,
  }
}

/** Mode bouchon : session simulée, sans Keycloak. */
export function useAuthBouchon(): Authentification {
  const [connecte, setConnecte] = useState(false)
  return {
    connecte,
    connexion: async () => setConnecte(true),
    deconnexion: async () => setConnecte(false),
    obtenirJeton: async () => (connecte ? 'jeton-bouchon' : null),
    rafraichir: async () => undefined,
  }
}
