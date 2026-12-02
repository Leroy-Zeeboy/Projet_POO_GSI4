/**
 * Client HTTP vers la passerelle. Les contrats sont dans backend/<service>/src/main/resources/static/openapi.yaml.
 * Règle RG-02 : aucune réponse ne doit contenir le téléphone d'un bailleur.
 */
const BASE = import.meta.env.VITE_API_URL ?? ''

export class ErreurApi extends Error {
  constructor(public statut: number, public detail: string) {
    super(detail)
  }
}

export async function api<T>(chemin: string, options: RequestInit = {}, jeton?: string): Promise<T> {
  const reponse = await fetch(`${BASE}${chemin}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(jeton ? { Authorization: `Bearer ${jeton}` } : {}),
      ...options.headers,
    },
  })
  if (!reponse.ok) {
    const probleme = await reponse.json().catch(() => ({}))
    throw new ErreurApi(reponse.status, probleme.detail ?? 'Une erreur est survenue.')
  }
  return reponse.status === 204 ? (undefined as T) : reponse.json()
}
