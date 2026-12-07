/**
 * Flux de paiement Mobile Money (E02, E04 ; EF-35, RG-09) : saisie, en attente, échec ou confirmé.
 * Le statut final vient seulement du rappel signé de l'opérateur, relu sur paiement-service.
 * Réessayer après un échec crée un nouveau paiement (nouvelle clé) ; après une coupure réseau,
 * la même clé est renvoyée pour ne jamais débiter deux fois.
 */
import { ref } from 'vue'
import { ErreurApi, nouvelleCle } from '@/api/client'
import { creerPaiement, lirePaiement } from '@/api/services/paiements'
import type { DemandePaiement, Paiement } from '@/api/types'
import type { EtatFlux } from '@/components/FenetreFlux.vue'
import { useSuivi } from './useSuivi'

export function usePaiement() {
  const etat = ref<EtatFlux>('SAISIE')
  const paiement = ref<Paiement | null>(null)
  const messageEchec = ref<string | undefined>(undefined)
  let cle = nouvelleCle()
  let garderCle = false
  const { suivre, toujoursEnAttente, arreter } = useSuivi(lirePaiement)

  function terminer(p: Paiement) {
    paiement.value = p
    etat.value = p.statut === 'CONFIRME' ? 'CONFIRME' : 'ECHEC'
    messageEchec.value = p.motifEchec ?? 'Le paiement a échoué. Aucun montant n’a été encaissé.'
    garderCle = false
  }

  function echouer(e: unknown) {
    etat.value = 'ECHEC'
    garderCle = e instanceof ErreurApi && e.statut === 0
    messageEchec.value = e instanceof ErreurApi ? `${e.detail} Aucun montant n’a été encaissé.` : 'Le paiement a échoué. Aucun montant n’a été encaissé.'
  }

  async function lancer(demande: DemandePaiement) {
    etat.value = 'EN_ATTENTE'
    try {
      const p = await creerPaiement(demande, cle)
      paiement.value = p
      if (p.statut !== 'EN_ATTENTE') return terminer(p)
      suivre(p.id, terminer, echouer)
    } catch (e) {
      // Inscription déjà en attente (409 avec paiementId) : on suit le paiement existant.
      if (e instanceof ErreurApi && e.statut === 409 && e.probleme.paiementId) return suivre(e.probleme.paiementId, terminer, echouer)
      echouer(e)
    }
  }

  function reessayer() {
    arreter()
    if (!garderCle) cle = nouvelleCle()
    paiement.value = null
    etat.value = 'SAISIE'
  }

  return { etat, paiement, messageEchec, toujoursEnAttente, lancer, reessayer }
}
