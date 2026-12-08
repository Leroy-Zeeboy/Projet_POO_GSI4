/**
 * Client HTTP vers la passerelle. Les contrats sont dans backend/<service>/src/main/resources/static/openapi.yaml.
 * Règle RG-02 : aucune réponse ne doit contenir le téléphone d'un bailleur.
 *
 * Avec VITE_BOUCHONS=true, les appels sont servis par des bouchons en mémoire (src/api/bouchons.ts)
 * qui suivent les mêmes contrats : le web avance sans attendre le backend.
 */
import type { Probleme } from './types'

const BASE = import.meta.env.VITE_API_URL ?? ''

export class ErreurApi extends Error {
  constructor(
    public statut: number,
    public detail: string,
    public probleme: Probleme = {},
  ) {
    super(detail)
  }

  /** Message de validation par champ (400). */
  get champs(): Record<string, string> {
    return this.probleme.champs ?? {}
  }

  get type(): string | undefined {
    return this.probleme.type
  }
}

export interface OptionsApi {
  methode?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  /** Objet JSON ou FormData (multipart). */
  corps?: unknown
  /** Paramètres de requête ; les valeurs vides sont ignorées, les tableaux joints par des virgules. */
  requete?: Record<string, string | number | boolean | string[] | undefined | null>
  /** En-tête Idempotency-Key (paiements, retraits). */
  idempotence?: string
  /** Réponse binaire (PDF). */
  binaire?: boolean
  /** Route publique (création de compte) : aucun jeton, même périmé, n'est joint. */
  public?: boolean
}

export interface ReponseBrute {
  statut: number
  corps?: unknown
}

export type Transport = (methode: string, url: string, corps: unknown, entetes: Record<string, string>) => Promise<ReponseBrute>

let fournisseurJeton: () => string | null | Promise<string | null> = () => null
let transportBouchons: Transport | null = null

/** Appelé quand le serveur refuse le jeton (401) ; vrai si un nouveau jeton permet de rejouer la requête. */
let gestionnaireRefus: () => Promise<boolean> = async () => false

export function definirGestionnaireRefus(gestionnaire: () => Promise<boolean>) {
  gestionnaireRefus = gestionnaire
}

/** Le store de session fournit le jeton ; évite une dépendance circulaire client → store. */
export function definirFournisseurJeton(fournisseur: () => string | null | Promise<string | null>) {
  fournisseurJeton = fournisseur
}

/** Active (ou retire, avec null) le transport en mémoire des bouchons. */
export function definirTransportBouchons(transport: Transport | null) {
  transportBouchons = transport
}

export function bouchonsActifs(): boolean {
  return transportBouchons !== null
}

export function construireUrl(chemin: string, requete: OptionsApi['requete'] = {}): string {
  const parametres = new URLSearchParams()
  for (const [cle, valeur] of Object.entries(requete)) {
    if (valeur === undefined || valeur === null || valeur === '') continue
    if (Array.isArray(valeur)) {
      if (valeur.length > 0) parametres.set(cle, valeur.join(','))
    } else {
      parametres.set(cle, String(valeur))
    }
  }
  const texte = parametres.toString()
  return texte ? `${chemin}?${texte}` : chemin
}

async function transportReseau(methode: string, url: string, corps: unknown, entetes: Record<string, string>, binaire = false): Promise<ReponseBrute> {
  const multipart = corps instanceof FormData
  const reponse = await fetch(`${BASE}${url}`, {
    method: methode,
    headers: { ...(corps !== undefined && !multipart ? { 'Content-Type': 'application/json' } : {}), ...entetes },
    body: corps === undefined ? undefined : multipart ? corps : JSON.stringify(corps),
  })
  if (reponse.status === 204) return { statut: 204 }
  if (binaire && reponse.ok) return { statut: reponse.status, corps: await reponse.blob() }
  const contenu = await reponse.json().catch(() => undefined)
  return { statut: reponse.status, corps: contenu }
}

export async function api<T>(chemin: string, options: OptionsApi = {}): Promise<T> {
  const methode = options.methode ?? 'GET'
  const url = construireUrl(chemin, options.requete)

  async function envoyer(): Promise<{ reponse: ReponseBrute; avecJeton: boolean }> {
    const entetes: Record<string, string> = {}
    // Le fournisseur renouvelle le jeton s'il est sur le point d'expirer.
    const jeton = options.public ? null : await fournisseurJeton()
    if (jeton) entetes.Authorization = `Bearer ${jeton}`
    if (options.idempotence) entetes['Idempotency-Key'] = options.idempotence
    try {
      const reponse = transportBouchons
        ? await transportBouchons(methode, url, options.corps, entetes)
        : await transportReseau(methode, url, options.corps, entetes, options.binaire)
      return { reponse, avecJeton: jeton !== null }
    } catch {
      throw new ErreurApi(0, 'Connexion impossible. Vérifiez votre réseau puis réessayez.')
    }
  }

  const premier = await envoyer()
  let reponse = premier.reponse
  // Jeton refusé (expiré côté serveur, clés Keycloak changées) : on le renouvelle ou on l'oublie, puis on rejoue une
  // fois. Sans cela, un jeton invalide gardé par le navigateur ferait échouer jusqu'aux pages publiques.
  if (reponse.statut === 401 && premier.avecJeton) {
    await gestionnaireRefus()
    reponse = (await envoyer()).reponse
  }

  if (reponse.statut >= 400 || reponse.statut === 0) {
    const probleme = (reponse.corps ?? {}) as Probleme
    throw new ErreurApi(reponse.statut, probleme.detail ?? messageParDefaut(reponse.statut), probleme)
  }
  return reponse.corps as T
}

function messageParDefaut(statut: number): string {
  if (statut === 401) return 'Votre session a expiré. Connectez-vous à nouveau.'
  if (statut === 403) return 'Vous n’avez pas accès à cette page.'
  if (statut === 404) return 'Élément introuvable.'
  if (statut === 409) return 'Action impossible dans l’état actuel.'
  return 'Une erreur est survenue.'
}

/** Clé d'idempotence d'une action (un nouveau paiement = une nouvelle clé). */
export function nouvelleCle(): string {
  return globalThis.crypto.randomUUID()
}
