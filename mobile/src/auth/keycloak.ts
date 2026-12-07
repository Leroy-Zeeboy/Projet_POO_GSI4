// Keycloak : royaume `logecampus`, client public `mobile`, code d'autorisation + PKCE S256
// (documentation/architecture.md, section 3 ; infrastructure/keycloak/realm-logecampus.json).
import type { Configuration } from '../config'

export const ROLES = {
  ETUDIANT: 'ETUDIANT',
  ETUDIANT_INSCRIT: 'ETUDIANT_INSCRIT',
} as const

export type PointsKeycloak = {
  authorizationEndpoint: string
  tokenEndpoint: string
  revocationEndpoint: string
  endSessionEndpoint: string
  userInfoEndpoint: string
}

export function pointsKeycloak(config: Pick<Configuration, 'keycloakUrl' | 'keycloakRealm'>): PointsKeycloak {
  const base = `${config.keycloakUrl.replace(/\/$/, '')}/realms/${encodeURIComponent(config.keycloakRealm)}/protocol/openid-connect`
  return {
    authorizationEndpoint: `${base}/auth`,
    tokenEndpoint: `${base}/token`,
    revocationEndpoint: `${base}/revoke`,
    endSessionEndpoint: `${base}/logout`,
    userInfoEndpoint: `${base}/userinfo`,
  }
}

export type RevendicationsJeton = {
  sub?: string
  exp?: number
  realm_access?: { roles?: string[] }
  name?: string
}

const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/'

/** Décodage base64url → texte UTF-8, sans dépendre de atob ni de Buffer. */
export function decoderBase64Url(entree: string): string {
  const b64 = entree.replace(/-/g, '+').replace(/_/g, '/').replace(/=+$/, '')
  const octets: number[] = []
  let tampon = 0
  let bits = 0
  for (const caractere of b64) {
    const valeur = ALPHABET.indexOf(caractere)
    if (valeur < 0) throw new Error('base64 invalide')
    tampon = (tampon << 6) | valeur
    bits += 6
    if (bits >= 8) {
      bits -= 8
      octets.push((tampon >> bits) & 0xff)
    }
  }
  return decodeURIComponent(octets.map((o) => `%${o.toString(16).padStart(2, '0')}`).join(''))
}

/** Lit les revendications d'un jeton d'accès (sans vérifier la signature : la passerelle la vérifie). */
export function lireJeton(jeton: string): RevendicationsJeton {
  const morceaux = jeton.split('.')
  if (morceaux.length < 2) return {}
  try {
    return JSON.parse(decoderBase64Url(morceaux[1])) as RevendicationsJeton
  } catch {
    return {}
  }
}

export function rolesDuJeton(jeton: string): string[] {
  return lireJeton(jeton).realm_access?.roles ?? []
}

/** Vrai si le jeton expire dans moins de `margeS` secondes : il faut le rafraîchir. */
export function jetonAExpire(jeton: string, maintenantMs: number = Date.now(), margeS = 30): boolean {
  const exp = lireJeton(jeton).exp
  return exp === undefined || exp * 1000 - margeS * 1000 <= maintenantMs
}
