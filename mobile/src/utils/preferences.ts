// Préférences de notification (EF-63), contrat notification-service :
// un type absent garde tous ses canaux ; une liste vide les coupe tous.
import type { Canal, PreferencesNotifications, TypeNotification } from '../api/types'

export const CANAUX: { canal: Canal; libelle: string }[] = [
  { canal: 'PUSH', libelle: 'notification' },
  { canal: 'SMS', libelle: 'SMS' },
  { canal: 'EMAIL', libelle: 'e-mail' },
]
const TOUS: Canal[] = CANAUX.map((c) => c.canal)

export function canauxActifs(p: PreferencesNotifications, type: TypeNotification): Canal[] {
  return p.preferences.find((x) => x.type === type)?.canaux ?? TOUS
}

export function basculerCanal(p: PreferencesNotifications, type: TypeNotification, canal: Canal, actif: boolean): PreferencesNotifications {
  const actuels = canauxActifs(p, type)
  const canaux = actif ? TOUS.filter((c) => c === canal || actuels.includes(c)) : actuels.filter((c) => c !== canal)
  return { preferences: [...p.preferences.filter((x) => x.type !== type), { type, canaux }] }
}
