// Suivi d'un paiement Mobile Money : l'écran interroge le serveur jusqu'à « Confirmé » ou « Échec ».
// Seul le rappel signé de l'opérateur confirme un paiement (RG-09) : le client ne fait que lire.
import type { EtatFlux } from '../components/FenetreFlux'
import { ErreurReseau } from '../api/erreurs'
import type { Paiement, Periode } from '../api/types'
import { loyerAnnuel } from '../utils/argent'

export type OptionsSuivi = {
  intervalleMs?: number
  maxEssais?: number
  attendre?: (ms: number) => Promise<void>
  estAnnule?: () => boolean
}

const pause = (ms: number) => new Promise<void>((resoudre) => setTimeout(resoudre, ms))

/** Renvoie le paiement final, ou le dernier lu (toujours « En attente ») si le délai est dépassé. */
export async function suivrePaiement(
  lire: (id: string) => Promise<Paiement>,
  paiement: Paiement,
  { intervalleMs = 3000, maxEssais = 40, attendre = pause, estAnnule = () => false }: OptionsSuivi = {},
): Promise<Paiement> {
  let dernier = paiement
  for (let essai = 0; essai < maxEssais && dernier.statut === 'EN_ATTENTE' && !estAnnule(); essai++) {
    await attendre(intervalleMs)
    try {
      dernier = await lire(paiement.id)
    } catch (erreur) {
      // Réseau 3G instable : on retente au tour suivant sans conclure à un échec.
      if (!(erreur instanceof ErreurReseau)) throw erreur
    }
  }
  return dernier
}

export function etatFlux(paiement: Paiement): EtatFlux {
  if (paiement.statut === 'CONFIRME') return 'CONFIRME'
  if (paiement.statut === 'ECHEC') return 'ECHEC'
  return 'EN_ATTENTE'
}

/** Montant affiché avant confirmation ; le serveur calcule le montant réel (pénalité éventuelle incluse). */
export function montantLoyerIndicatif(loyerMensuelFcfa: number, periode: Periode): number {
  return periode === 'ANNEE' ? loyerAnnuel(loyerMensuelFcfa) : loyerMensuelFcfa
}
