/** Filtres du catalogue (E01) : conservés entre E01 et E03, bascule mensuel-annuel (EF-18). */
import { defineStore } from 'pinia'
import type { Periode, Tri, TypeLogement } from '@/api/types'

export const useFiltresCatalogue = defineStore('filtresCatalogue', {
  state: () => ({
    campus: '' as string,
    type: '' as TypeLogement | '',
    budgetMax: null as number | null,
    periode: 'MOIS' as Periode,
    distanceMax: null as number | null,
    disponible: false,
    tri: 'PERTINENCE' as Tri,
    page: 0,
  }),
  getters: {
    annuel: (s) => s.periode === 'ANNEE',
    libelleBudget: (s) => (s.periode === 'ANNEE' ? 'Budget annuel maximum (FCFA)' : 'Budget mensuel maximum (FCFA)'),
  },
  actions: {
    /** Bascule mensuel-annuel : le budget saisi est converti (× 12 ou ÷ 12, arrondi à l'entier). */
    basculerPeriode() {
      const versAnnee = this.periode === 'MOIS'
      if (this.budgetMax !== null) this.budgetMax = versAnnee ? this.budgetMax * 12 : Math.round(this.budgetMax / 12)
      this.periode = versAnnee ? 'ANNEE' : 'MOIS'
      this.page = 0
    },
    reinitialiser() {
      this.$reset()
    },
  },
})
