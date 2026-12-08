/** Contrôles côté client ; le serveur refait toujours les mêmes contrôles. */

/** Numéro Mobile Money camerounais (même motif que les contrats OpenAPI). */
export function numeroMobileMoneyValide(numero: string): boolean {
  return /^(237)?6\d{8}$/.test(numero.replace(/\s/g, ''))
}

export function normaliserNumero(numero: string): string {
  return numero.replace(/\s/g, '')
}

/**
 * Retrait (RG-10) : montant entier, positif, au plus égal au solde virtuel.
 * Les liquidités du compte de collecte sont contrôlées par le serveur seul (422).
 */
export function controlerRetrait(montantFcfa: number, soldeFcfa: number): string | null {
  if (!Number.isFinite(montantFcfa) || montantFcfa <= 0) return 'Saisissez un montant supérieur à 0.'
  if (!Number.isInteger(montantFcfa)) return 'Le montant doit être un nombre entier de FCFA.'
  if (montantFcfa > soldeFcfa) return 'Solde insuffisant : le montant dépasse votre solde virtuel.'
  return null
}

/** Photos (EF-09, RG-15) : une à `max` images de `tailleMaxMo` Mo au plus. */
export function controlerPhotos(fichiers: File[], max: number, tailleMaxMo: number): string | null {
  if (fichiers.length === 0) return 'Ajoutez au moins une photo.'
  if (fichiers.length > max) return `${max} photos au maximum.`
  if (fichiers.some((f) => !f.type.startsWith('image/'))) return 'Seules les images sont acceptées.'
  if (fichiers.some((f) => f.size > tailleMaxMo * 1024 * 1024)) return `Chaque photo doit peser ${tailleMaxMo} Mo au plus.`
  return null
}

/** Pièce justificative (B01) : image ou PDF. */
export function controlerPiece(fichier: File | null | undefined, tailleMaxMo: number): string | null {
  if (!fichier) return 'Ce document est obligatoire.'
  if (!fichier.type.startsWith('image/') && fichier.type !== 'application/pdf') return 'Image ou PDF uniquement.'
  if (fichier.size > tailleMaxMo * 1024 * 1024) return `Le fichier doit peser ${tailleMaxMo} Mo au plus.`
  return null
}

/** Masque un numéro saisi par l'utilisateur pour l'écran de confirmation (2 premiers et 2 derniers chiffres). */
export function masquerNumero(numero: string): string {
  const local = normaliserNumero(numero).replace(/^237/, '')
  return local.length < 4 ? local : `${local.slice(0, 2)}•••••${local.slice(-2)}`
}
