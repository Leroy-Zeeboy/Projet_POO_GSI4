// Dates stockées en UTC, affichées en Africa/Douala (AGENTS.md, section 6).
// Africa/Douala suit l'heure d'Afrique de l'Ouest (UTC+1) toute l'année, sans heure d'été :
// un décalage fixe évite de dépendre du support Intl de Hermes.
const DECALAGE_DOUALA_MS = 3_600_000

const MOIS = ['janv.', 'févr.', 'mars', 'avr.', 'mai', 'juin', 'juil.', 'août', 'sept.', 'oct.', 'nov.', 'déc.']
const MOIS_LONGS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août', 'septembre', 'octobre', 'novembre', 'décembre']
const JOURS = ['dim.', 'lun.', 'mar.', 'mer.', 'jeu.', 'ven.', 'sam.']

const deux = (n: number) => String(n).padStart(2, '0')

function enDouala(instant: Date): Date {
  return new Date(instant.getTime() + DECALAGE_DOUALA_MS)
}

/** Date du jour à Douala, au format AAAA-MM-JJ. */
export function aujourdhuiDouala(maintenant: Date = new Date()): string {
  const d = enDouala(maintenant)
  return `${d.getUTCFullYear()}-${deux(d.getUTCMonth() + 1)}-${deux(d.getUTCDate())}`
}

/** AAAA-MM-JJ + n jours. */
export function ajouterJours(dateIso: string, jours: number): string {
  const d = new Date(`${dateIso}T00:00:00Z`)
  d.setUTCDate(d.getUTCDate() + jours)
  return d.toISOString().slice(0, 10)
}

export function estDateValide(dateIso: string): boolean {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(dateIso)) return false
  const d = new Date(`${dateIso}T00:00:00Z`)
  return !Number.isNaN(d.getTime()) && d.toISOString().slice(0, 10) === dateIso
}

/** « lun. 7 déc. 2026 » pour une date AAAA-MM-JJ (sans heure). */
export function formaterDate(dateIso: string): string {
  const d = new Date(`${dateIso.slice(0, 10)}T00:00:00Z`)
  return `${JOURS[d.getUTCDay()]} ${d.getUTCDate()} ${MOIS[d.getUTCMonth()]} ${d.getUTCFullYear()}`
}

/** « 7 déc. 2026 à 14:05 » pour un horodatage UTC, affiché à l'heure de Douala. */
export function formaterDateHeure(instantIso: string): string {
  const d = enDouala(new Date(instantIso))
  return `${d.getUTCDate()} ${MOIS[d.getUTCMonth()]} ${d.getUTCFullYear()} à ${deux(d.getUTCHours())}:${deux(d.getUTCMinutes())}`
}

/** « janvier 2027 » pour un mois AAAA-MM. */
export function formaterMois(mois: string): string {
  const [annee, numero] = mois.split('-')
  return `${MOIS_LONGS[Number(numero) - 1]} ${annee}`
}
