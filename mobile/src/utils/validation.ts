// Validations côté client, alignées sur les motifs des contrats OpenAPI ; le serveur revalide toujours.
import { aujourdhuiDouala, estDateValide } from './dates'

/** Numéro Mobile Money camerounais : `^(237)?6\d{8}$` (paiement-service, bail-service). */
export function numeroMobileMoneyValide(numero: string): boolean {
  return /^(237)?6\d{8}$/.test(normaliserNumero(numero))
}

/** Retire espaces, tirets et « + » saisis par l'utilisateur. */
export function normaliserNumero(numero: string): string {
  return numero.replace(/[\s.+-]/g, '')
}

export function nomCompletValide(nom: string): boolean {
  const n = nom.trim()
  return n.length >= 3 && n.length <= 120
}

/** EF-25 : une visite se demande à partir d'aujourd'hui (Africa/Douala). */
export function dateVisiteValide(dateIso: string, maintenant: Date = new Date()): boolean {
  return estDateValide(dateIso) && dateIso >= aujourdhuiDouala(maintenant)
}

export function codeOtpValide(code: string): boolean {
  return /^\d{6}$/.test(code)
}

export type ErreursChamps<C extends string> = Partial<Record<C, string>>

export function validerInscription(v: { nomComplet: string; numero: string }): ErreursChamps<'nomComplet' | 'numero'> {
  const erreurs: ErreursChamps<'nomComplet' | 'numero'> = {}
  if (!nomCompletValide(v.nomComplet)) erreurs.nomComplet = 'Indiquez votre nom complet (3 caractères au moins).'
  if (!numeroMobileMoneyValide(v.numero)) erreurs.numero = 'Numéro Mobile Money invalide (ex. 677 12 34 56).'
  return erreurs
}

export function validerDossier(
  v: { contact: string; dateEntree: string; message: string },
  maintenant: Date = new Date(),
): ErreursChamps<'contact' | 'dateEntree' | 'message'> {
  const erreurs: ErreursChamps<'contact' | 'dateEntree' | 'message'> = {}
  if (!numeroMobileMoneyValide(v.contact)) erreurs.contact = 'Numéro de téléphone invalide (ex. 677 12 34 56).'
  if (!estDateValide(v.dateEntree)) erreurs.dateEntree = 'Date au format AAAA-MM-JJ.'
  else if (v.dateEntree < aujourdhuiDouala(maintenant)) erreurs.dateEntree = 'La date d’entrée ne peut pas être passée.'
  if (v.message.length > 500) erreurs.message = '500 caractères au plus.'
  return erreurs
}
