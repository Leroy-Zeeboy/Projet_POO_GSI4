import { defineStore } from 'pinia'
import type { Depart, Siege, Reservation, Billet, Paiement } from '~/utils/types'

interface ReservationState {
  selectedDepart: Depart | null
  selectedSiege: Siege | null
  currentReservation: Reservation | null
  currentBillet: Billet | null
  currentPaiement: Paiement | null
  siegesDisponibles: Siege[]
  isLoading: boolean
  error: string | null
}

export const useReservationStore = defineStore('reservation', {
  state: (): ReservationState => ({
    selectedDepart: null,
    selectedSiege: null,
    currentReservation: null,
    currentBillet: null,
    currentPaiement: null,
    siegesDisponibles: [],
    isLoading: false,
    error: null,
  }),

  getters: {
    hasActiveReservation: (state) => !!state.currentReservation,
    isSiegeSelected: (state) => !!state.selectedSiege,
    canProceedToPayment: (state) => !!state.selectedDepart && !!state.selectedSiege,
    siegesByNumero: (state) => {
      const map = new Map<string, Siege>()
      state.siegesDisponibles.forEach(s => map.set(s.numero, s))
      return map
    },
  },

  actions: {
    setSelectedDepart(depart: Depart) {
      this.selectedDepart = depart
      this.selectedSiege = null
      this.siegesDisponibles = []
      this.error = null
    },

    setSiegesDisponibles(sieges: Siege[]) {
      this.siegesDisponibles = sieges
    },

    selectSiege(siege: Siege) {
      if (siege.statut !== 'LIBRE') {
        this.error = 'Ce siège n\'est plus disponible'
        return false
      }
      this.selectedSiege = siege
      this.error = null
      return true
    },

    clearSiegeSelection() {
      this.selectedSiege = null
    },

    setCurrentReservation(reservation: Reservation) {
      this.currentReservation = reservation
    },

    setCurrentBillet(billet: Billet) {
      this.currentBillet = billet
    },

    setCurrentPaiement(paiement: Paiement) {
      this.currentPaiement = paiement
    },

    clearAll() {
      this.selectedDepart = null
      this.selectedSiege = null
      this.currentReservation = null
      this.currentBillet = null
      this.currentPaiement = null
      this.siegesDisponibles = []
      this.error = null
    },

    setLoading(loading: boolean) {
      this.isLoading = loading
    },

    setError(error: string | null) {
      this.error = error
    },
  },
})