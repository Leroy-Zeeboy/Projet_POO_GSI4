// Ouverture d'un PDF (bail EF-33, quittance EF-37) : téléchargé avec le jeton puis confié à une application de lecture.
import * as Sharing from 'expo-sharing'
import { messageErreur } from '../api/erreurs'
import type { ResultatPdf } from '../api/types'
import type { Retour } from '../components/MessageRetour'

export async function ouvrirPdf(telecharger: () => Promise<ResultatPdf>): Promise<Retour | null> {
  try {
    const resultat = await telecharger()
    if (resultat.etat === 'en-cours') {
      return { type: 'information', message: `Le document est en cours de préparation. Réessayez dans ${resultat.reessayerDansS} secondes.` }
    }
    if (!(await Sharing.isAvailableAsync())) return { type: 'erreur', message: 'Aucune application ne peut ouvrir ce document.' }
    await Sharing.shareAsync(resultat.uri, { mimeType: 'application/pdf', UTI: 'com.adobe.pdf' })
    return null
  } catch (e) {
    return { type: 'erreur', message: messageErreur(e) }
  }
}
