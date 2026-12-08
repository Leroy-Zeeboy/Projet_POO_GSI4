/**
 * Connexion Keycloak du client public « web » avec PKCE (architecture.md, section sécurité).
 * Les jetons restent dans le stockage local du navigateur : la session survit à la fermeture de l'onglet et se
 * renouvelle seule grâce au jeton de rafraîchissement ; aucun secret client (client public, PKCE).
 */
import { configuration } from '@/config'

const CLE_VERIFICATEUR = 'logecampus.pkce'
const CLE_ETAT = 'logecampus.pkce.etat'

function base64Url(octets: Uint8Array): string {
  let texte = ''
  for (const o of octets) texte += String.fromCharCode(o)
  return btoa(texte).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')
}

export function genererVerificateur(): string {
  return base64Url(globalThis.crypto.getRandomValues(new Uint8Array(32)))
}

/** code_challenge = BASE64URL(SHA-256(code_verifier)) (RFC 7636, méthode S256). */
export async function calculerDefi(verificateur: string): Promise<string> {
  const empreinte = await globalThis.crypto.subtle.digest('SHA-256', new TextEncoder().encode(verificateur))
  return base64Url(new Uint8Array(empreinte))
}

function baseOidc(): string {
  const { url, royaume } = configuration.keycloak
  return `${url}/realms/${royaume}/protocol/openid-connect`
}

export function adresseRetour(): string {
  return `${window.location.origin}/connexion/retour`
}

const CLE_SUITE = 'logecampus.suite'

/** Page à rouvrir après le retour de Keycloak (une seule fois). */
export function lireSuite(): string {
  const suite = sessionStorage.getItem(CLE_SUITE) ?? '/'
  sessionStorage.removeItem(CLE_SUITE)
  return suite.startsWith('/') ? suite : '/'
}

export async function urlAutorisation(suite?: string): Promise<string> {
  if (suite) sessionStorage.setItem(CLE_SUITE, suite)
  const verificateur = genererVerificateur()
  const etat = genererVerificateur()
  sessionStorage.setItem(CLE_VERIFICATEUR, verificateur)
  sessionStorage.setItem(CLE_ETAT, etat)
  const parametres = new URLSearchParams({
    client_id: configuration.keycloak.client,
    response_type: 'code',
    scope: 'openid',
    redirect_uri: adresseRetour(),
    code_challenge: await calculerDefi(verificateur),
    code_challenge_method: 'S256',
    state: etat,
  })
  return `${baseOidc()}/auth?${parametres}`
}

/** Jeton d'accès (15 min) et jeton de rafraîchissement (durée de la session Keycloak). */
export interface Jetons {
  acces: string
  rafraichissement: string | null
}

async function demanderJetons(parametres: Record<string, string>, echec: string): Promise<Jetons> {
  const reponse = await fetch(`${baseOidc()}/token`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({ client_id: configuration.keycloak.client, ...parametres }),
  })
  if (!reponse.ok) throw new Error(echec)
  const json = await reponse.json()
  return { acces: json.access_token as string, rafraichissement: (json.refresh_token as string | undefined) ?? null }
}

/** Nouveau jeton d'accès sans repasser par l'écran de connexion ; échoue si la session Keycloak a expiré. */
export function renouvelerJetons(rafraichissement: string): Promise<Jetons> {
  return demanderJetons({ grant_type: 'refresh_token', refresh_token: rafraichissement }, 'Votre session a expiré. Connectez-vous à nouveau.')
}

export async function echangerCode(code: string, etat: string): Promise<Jetons> {
  const verificateur = sessionStorage.getItem(CLE_VERIFICATEUR)
  if (!verificateur || etat !== sessionStorage.getItem(CLE_ETAT)) throw new Error('Connexion refusée : réponse inattendue du serveur d’authentification.')
  sessionStorage.removeItem(CLE_VERIFICATEUR)
  sessionStorage.removeItem(CLE_ETAT)
  return demanderJetons(
    { grant_type: 'authorization_code', code, redirect_uri: adresseRetour(), code_verifier: verificateur },
    'Connexion impossible. Réessayez.',
  )
}

export function urlDeconnexion(): string {
  const parametres = new URLSearchParams({ client_id: configuration.keycloak.client, post_logout_redirect_uri: window.location.origin })
  return `${baseOidc()}/logout?${parametres}`
}

export interface ContenuJeton {
  nom?: string
  roles: string[]
  expireA: number
}

/** Lit les revendications utiles ; la signature est vérifiée par la passerelle et les services, pas ici. */
export function lireJeton(jeton: string): ContenuJeton {
  const morceau = jeton.split('.')[1] ?? ''
  const binaire = atob(morceau.replace(/-/g, '+').replace(/_/g, '/'))
  const json = JSON.parse(new TextDecoder().decode(Uint8Array.from(binaire, (c) => c.charCodeAt(0))))
  return { nom: json.name ?? json.preferred_username, roles: json.realm_access?.roles ?? [], expireA: (json.exp ?? 0) * 1000 }
}
