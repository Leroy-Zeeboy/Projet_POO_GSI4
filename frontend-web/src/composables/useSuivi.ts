/**
 * Suit un paiement ou un retrait en attente jusqu'à son statut final, donné par le rappel de l'opérateur.
 * Le client ne confirme jamais rien lui-même (RG-09) : il relit seulement le statut.
 */
import { onBeforeUnmount, ref } from 'vue'
import { configuration } from '@/config'

export function useSuivi<T extends { statut: string }>(lire: (id: string) => Promise<T>, enAttente = (o: T) => o.statut === 'EN_ATTENTE') {
  const toujoursEnAttente = ref(false)
  let minuterie: ReturnType<typeof setTimeout> | undefined
  let actif = true

  function arreter() {
    actif = false
    clearTimeout(minuterie)
  }

  function suivre(id: string, surFin: (objet: T) => void, surErreur: (e: unknown) => void) {
    actif = true
    toujoursEnAttente.value = false
    let essais = 0
    const tour = async () => {
      if (!actif) return
      try {
        const objet = await lire(id)
        if (!actif) return
        if (!enAttente(objet)) return surFin(objet)
        essais += 1
        if (essais >= configuration.suiviMaxEssais) {
          toujoursEnAttente.value = true
          return
        }
        minuterie = setTimeout(tour, configuration.intervalleSuiviMs)
      } catch (e) {
        surErreur(e)
      }
    }
    void tour()
  }

  onBeforeUnmount(arreter)
  return { suivre, arreter, toujoursEnAttente }
}
