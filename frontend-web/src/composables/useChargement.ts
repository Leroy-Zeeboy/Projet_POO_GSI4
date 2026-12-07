/** Charge une donnée et expose les états chargement, erreur et vide d'un écran. */
import { computed, ref, shallowRef, type Ref } from 'vue'
import { ErreurApi } from '@/api/client'

export function messageErreur(e: unknown): string {
  return e instanceof ErreurApi ? e.detail : 'Une erreur est survenue. Réessayez.'
}

export function useChargement<T>(charger: () => Promise<T>, estVide: (donnee: T) => boolean = (d) => Array.isArray(d) && d.length === 0) {
  const donnee = shallowRef<T | null>(null) as Ref<T | null>
  const chargement = ref(true)
  const erreur = ref<string | null>(null)

  async function recharger() {
    chargement.value = true
    erreur.value = null
    try {
      donnee.value = await charger()
    } catch (e) {
      erreur.value = messageErreur(e)
    } finally {
      chargement.value = false
    }
  }

  const vide = computed(() => donnee.value !== null && estVide(donnee.value))
  void recharger()
  return { donnee, chargement, erreur, vide, recharger }
}
