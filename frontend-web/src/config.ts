/** Valeurs paramétrables (AGENTS.md, section 6) : lues de l'environnement, avec les valeurs proposées par RG-15. */
const env = import.meta.env

export const configuration = {
  photosMax: Number(env.VITE_PHOTOS_MAX ?? 6),
  photoTailleMaxMo: Number(env.VITE_PHOTO_TAILLE_MAX_MO ?? 5),
  /** Intervalle de suivi d'un paiement ou d'un retrait en attente, en millisecondes. */
  intervalleSuiviMs: Number(env.VITE_INTERVALLE_SUIVI_MS ?? 2000),
  /** Nombre de lectures avant d'afficher « toujours en attente ». */
  suiviMaxEssais: Number(env.VITE_SUIVI_MAX_ESSAIS ?? 30),
  bouchons: env.VITE_BOUCHONS === 'true',
  /** Montant affiché de l'inscription ; le montant payé est toujours calculé par le serveur. */
  montantInscriptionFcfa: Number(env.VITE_MONTANT_INSCRIPTION ?? 500),
  keycloak: {
    url: env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180',
    royaume: env.VITE_KEYCLOAK_REALM ?? 'logecampus',
    client: env.VITE_KEYCLOAK_CLIENT ?? 'web',
  },
}
