// Mode économie de données (EF-62/63, penser à la 3G) : moins d'éléments par page,
// pas de photos détaillées chargées d'office, cache conservé plus longtemps, photos envoyées plus compressées.

export type ParametresReseau = {
  tailleDePage: number
  chargerPhotosDetaillees: boolean
  dureeCacheCatalogueMs: number
  qualitePhoto: number
}

const MINUTE = 60_000

export function parametresReseau(economie: boolean): ParametresReseau {
  return economie
    ? { tailleDePage: 10, chargerPhotosDetaillees: false, dureeCacheCatalogueMs: 10 * MINUTE, qualitePhoto: 0.4 }
    : { tailleDePage: 20, chargerPhotosDetaillees: true, dureeCacheCatalogueMs: MINUTE, qualitePhoto: 0.6 }
}

export const CLE_ECONOMIE = 'logecampus.preferences.economieDonnees'
