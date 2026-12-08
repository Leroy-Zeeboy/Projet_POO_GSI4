// Connexion Keycloak (code d'autorisation + PKCE S256, client public `mobile`) et variante bouchon.
// Le jeton d'accès reste en mémoire. Le jeton de rafraîchissement (session hors ligne de 30 jours, scope
// offline_access) est rangé dans le coffre sécurisé du téléphone (Keychain, Keystore) : la connexion survit au
// redémarrage de l'application. Aucun jeton n'est journalisé ni écrit en clair (AGENTS.md, section 10).
import * as AuthSession from 'expo-auth-session'
import * as SecureStore from 'expo-secure-store'
import * as WebBrowser from 'expo-web-browser'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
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

const CLE_RAFRAICHISSEMENT = 'logecampus.rafraichissement'

async function memoriser(rafraichissement: string | undefined) {
  try {
    if (rafraichissement) await SecureStore.setItemAsync(CLE_RAFRAICHISSEMENT, rafraichissement)
    else await SecureStore.deleteItemAsync(CLE_RAFRAICHISSEMENT)
  } catch {
    // Coffre indisponible : la session reste valable jusqu'à la fermeture de l'application.
  }
}

export function useAuthKeycloak(config: Configuration): Authentification {
  const points = useMemo(() => pointsKeycloak(config), [config])
  const redirectUri = useMemo(() => AuthSession.makeRedirectUri({ scheme: 'logecampus', path: 'connexion' }), [])
  const [requete, , ouvrir] = AuthSession.useAuthRequest(
    {
      clientId: config.keycloakClient,
      redirectUri,
      scopes: ['openid', 'profile', 'offline_access'],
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
    void memoriser(undefined)
  }, [])

  const renouvelerAvec = useCallback(
    async (rafraichissement: string | undefined): Promise<boolean> => {
      if (!rafraichissement) {
        oublier()
        return false
      }
      try {
        const reponse = await AuthSession.refreshAsync({ clientId: config.keycloakClient, refreshToken: rafraichissement }, points)
        const suivant = reponse.refreshToken ?? rafraichissement
        jetons.current = { acces: reponse.accessToken, rafraichissement: suivant }
        await memoriser(suivant)
        return true
      } catch {
        oublier()
        return false
      }
    },
    [config.keycloakClient, points, oublier],
  )

  const renouveler = useCallback(async () => {
    await renouvelerAvec(jetons.current?.rafraichissement)
  }, [renouvelerAvec])

  // Redémarrage de l'application : reprend la session rangée dans le coffre, sans écran de connexion.
  useEffect(() => {
    let actif = true
    void (async () => {
      const rangee = await SecureStore.getItemAsync(CLE_RAFRAICHISSEMENT).catch(() => null)
      if (rangee && actif && (await renouvelerAvec(rangee)) && actif) setConnecte(true)
    })()
    return () => {
      actif = false
    }
  }, [renouvelerAvec])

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
      await memoriser(reponse.refreshToken)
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
