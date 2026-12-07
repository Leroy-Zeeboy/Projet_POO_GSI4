/** Favoris de l'étudiant inscrit (EF-20) : cœur sur chaque carte. */
import { defineStore } from 'pinia'
import { ajouterFavori, listerFavoris, retirerFavori } from '@/api/services/logements'

export const useFavoris = defineStore('favoris', {
  state: () => ({ ids: new Set<string>(), charge: false }),
  actions: {
    async charger() {
      const favoris = await listerFavoris()
      this.ids = new Set(favoris.map((f) => f.id))
      this.charge = true
    },
    est(id: string) {
      return this.ids.has(id)
    },
    async basculer(id: string) {
      if (this.ids.has(id)) {
        await retirerFavori(id)
        this.ids.delete(id)
      } else {
        await ajouterFavori(id)
        this.ids.add(id)
      }
    },
  },
})
