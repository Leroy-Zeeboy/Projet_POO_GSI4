/** Compte du bailleur connecté (B01 à B03, B08) : statut de vérification partagé entre les écrans. */
import { defineStore } from 'pinia'
import { ErreurApi } from '@/api/client'
import { lireMonCompteBailleur } from '@/api/services/comptes'
import type { CompteBailleur } from '@/api/types'

export const useCompteBailleur = defineStore('compteBailleur', {
  state: () => ({ compte: null as CompteBailleur | null, inexistant: false }),
  getters: {
    valide: (s) => s.compte?.statut === 'VALIDE',
  },
  actions: {
    async charger() {
      try {
        this.compte = await lireMonCompteBailleur()
        this.inexistant = false
      } catch (e) {
        if (e instanceof ErreurApi && e.statut === 404) {
          this.compte = null
          this.inexistant = true
          return
        }
        throw e
      }
    },
    definir(compte: CompteBailleur) {
      this.compte = compte
      this.inexistant = false
    },
  },
})
