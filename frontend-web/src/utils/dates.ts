/** Dates stockées en UTC, affichées en Africa/Douala (AGENTS.md, section 6). */
const FUSEAU = 'Africa/Douala'

export function formaterDate(iso: string | null | undefined): string {
  if (!iso) return '—'
  // Une date seule (AAAA-MM-JJ) n'a pas de fuseau : on l'affiche telle quelle.
  if (/^\d{4}-\d{2}-\d{2}$/.test(iso)) {
    const [a, m, j] = iso.split('-').map(Number)
    return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeZone: 'UTC' }).format(Date.UTC(a, m - 1, j))
  }
  return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeZone: FUSEAU }).format(new Date(iso))
}

export function formaterDateHeure(iso: string | null | undefined): string {
  if (!iso) return '—'
  return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short', timeZone: FUSEAU }).format(new Date(iso))
}

/** Date du jour à Douala, au format AAAA-MM-JJ (minimum des champs de date). */
export function aujourdhuiDouala(maintenant: Date = new Date()): string {
  return new Intl.DateTimeFormat('en-CA', { timeZone: FUSEAU }).format(maintenant)
}
