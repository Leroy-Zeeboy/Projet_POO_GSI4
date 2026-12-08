/** Erreur d'API au format ProblemDetail (RFC 9457), messages en français. */
export class ErreurApi extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly details: {
      champs?: Record<string, string>
      essaisRestants?: number
      paiementId?: string
      reessayerDansS?: number
    } = {},
  ) {
    super(message)
    this.name = 'ErreurApi'
  }
}

/** Réseau absent ou coupé (3G instable) : aucune réponse du serveur. */
export class ErreurReseau extends Error {
  constructor() {
    super('Connexion impossible. Vérifiez votre réseau puis réessayez.')
    this.name = 'ErreurReseau'
  }
}

const MESSAGES_PAR_STATUT: Record<number, string> = {
  401: 'Votre session a expiré. Connectez-vous à nouveau.',
  403: 'Cette action est réservée aux étudiants inscrits.',
  404: 'Élément introuvable.',
  409: 'Action impossible dans l’état actuel.',
  429: 'Trop de demandes. Patientez un instant puis réessayez.',
  502: 'L’opérateur n’a pas accepté le paiement. Aucun montant n’a été encaissé.',
}

/** Message lisible pour l'écran ; le détail du serveur est prioritaire. */
export function messageErreur(erreur: unknown): string {
  if (erreur instanceof ErreurApi) return erreur.message || MESSAGES_PAR_STATUT[erreur.status] || 'Une erreur est survenue.'
  if (erreur instanceof ErreurReseau) return erreur.message
  return 'Une erreur est survenue. Réessayez.'
}

export async function erreurDepuisReponse(reponse: { status: number; json: () => Promise<unknown>; headers?: { get(nom: string): string | null } }): Promise<ErreurApi> {
  let corps: Record<string, unknown> = {}
  try {
    corps = ((await reponse.json()) ?? {}) as Record<string, unknown>
  } catch {
    corps = {}
  }
  const detail = typeof corps.detail === 'string' ? corps.detail : MESSAGES_PAR_STATUT[reponse.status] ?? 'Une erreur est survenue.'
  const retry = reponse.headers?.get('Retry-After')
  return new ErreurApi(reponse.status, detail, {
    champs: corps.champs as Record<string, string> | undefined,
    essaisRestants: typeof corps.essaisRestants === 'number' ? corps.essaisRestants : undefined,
    paiementId: typeof corps.paiementId === 'string' ? corps.paiementId : undefined,
    reessayerDansS: retry ? Number(retry) : undefined,
  })
}
