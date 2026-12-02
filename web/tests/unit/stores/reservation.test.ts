import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useReservationStore } from '~/stores/reservation'
import type { Depart, Siege, Reservation, Billet, Paiement } from '~/utils/types'

describe('useReservationStore - extended', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  const createMockDepart = (overrides: Partial<Depart> = {}): Depart => ({
    id: 'dep-123',
    ligneId: 'ligne-1',
    horaireId: 'horaire-1',
    busId: 'bus-1',
    dateDepart: '2024-12-01T10:00:00Z',
    statut: 'PLANIFIE',
    placesDisponibles: 50,
    placesTotal: 70,
    createdAt: '2024-11-01T00:00:00Z',
    ...overrides,
  })

  const createMockSiege = (overrides: Partial<Siege> = {}): Siege => ({
    id: 'siege-1',
    departId: 'dep-123',
    numero: 12,
    statut: 'LIBRE',
    version: 1,
    bloqueJusqua: null,
    reservationId: null,
    ...overrides,
  })

  const createMockReservation = (overrides: Partial<Reservation> = {}): Reservation => ({
    id: 'res-123',
    departId: 'dep-123',
    siegeId: 'siege-1',
    passagerId: 'passager-1',
    statut: 'CONFIRMEE',
    montantTotal: 15000,
    dateCreation: '2024-11-01T10:00:00Z',
    dateExpiration: '2024-11-01T10:10:00Z',
    dateConfirmation: '2024-11-01T10:05:00Z',
    idempotencyKey: 'idem-123',
    ...overrides,
  })

  const createMockBillet = (overrides: Partial<Billet> = {}): Billet => ({
    id: 'bil-123',
    reservationId: 'res-123',
    departId: 'dep-123',
    siegeNumero: 12,
    passager: {
      id: 'passager-1',
      nom: 'Dupont',
      prenom: 'Jean',
      email: 'jean.dupont@test.com',
      telephone: '690000000',
      cni: '123456789',
      dateNaissance: '1990-01-01',
      contactUrgenceNom: 'Marie Dupont',
      contactUrgenceTelephone: '690000001',
    },
    qrCode: 'qr-data',
    qrSignature: 'hmac-signature',
    statut: 'EMIS',
    dateEmission: '2024-11-01T10:05:00Z',
    dateEmbarquement: null,
    ...overrides,
  })

  const createMockPaiement = (overrides: Partial<Paiement> = {}): Paiement => ({
    id: 'pay-123',
    reservationId: 'res-123',
    montant: 15000,
    mode: 'MTN_MOMO',
    statut: 'REUSSI',
    referenceExterne: 'MTN-123456',
    dateCreation: '2024-11-01T10:00:00Z',
    dateReussite: '2024-11-01T10:02:00Z',
    idempotencyKey: 'idem-123',
    ...overrides,
  })

  describe('setSelectedDepart', () => {
    it('should set depart and clear siege selection', () => {
      const store = useReservationStore()
      const depart = createMockDepart()
      const siege = createMockSiege()

      store.selectSiege(siege)
      store.setSelectedDepart(depart)

      expect(store.selectedDepart).toEqual(depart)
      expect(store.selectedSiege).toBeNull()
      expect(store.siegesDisponibles).toEqual([])
    })

    it('should clear error when setting new depart', () => {
      const store = useReservationStore()
      store.setError('Previous error')

      store.setSelectedDepart(createMockDepart())

      expect(store.error).toBeNull()
    })
  })

  describe('setSiegesDisponibles', () => {
    it('should set available seats', () => {
      const store = useReservationStore()
      const sieges = [
        createMockSiege({ id: 's1', numero: 1 }),
        createMockSiege({ id: 's2', numero: 2, statut: 'LIBRE' }),
        createMockSiege({ id: 's3', numero: 3, statut: 'OCCUPE' }),
      ]

      store.setSiegesDisponibles(sieges)

      expect(store.siegesDisponibles).toEqual(sieges)
    })

    it('should replace existing seats', () => {
      const store = useReservationStore()
      store.setSiegesDisponibles([createMockSiege({ id: 's1', numero: 1 })])

      store.setSiegesDisponibles([createMockSiege({ id: 's2', numero: 2 })])

      expect(store.siegesDisponibles.length).toBe(1)
      expect(store.siegesDisponibles[0].numero).toBe(2)
    })
  })

  describe('selectSiege', () => {
    it('should accept LIBRE seat', () => {
      const store = useReservationStore()
      const siege = createMockSiege({ statut: 'LIBRE' })

      const result = store.selectSiege(siege)

      expect(result).toBe(true)
      expect(store.selectedSiege).toEqual(siege)
      expect(store.error).toBeNull()
    })

    it('should reject OCCUPE seat', () => {
      const store = useReservationStore()
      const siege = createMockSiege({ statut: 'OCCUPE' })

      const result = store.selectSiege(siege)

      expect(result).toBe(false)
      expect(store.selectedSiege).toBeNull()
      expect(store.error).toBe("Ce siège n'est plus disponible")
    })

    it('should reject BLOQUE seat', () => {
      const store = useReservationStore()
      const siege = createMockSiege({ statut: 'BLOQUE' })

      const result = store.selectSiege(siege)

      expect(result).toBe(false)
      expect(store.selectedSiege).toBeNull()
      expect(store.error).toBe("Ce siège n'est plus disponible")
    })

    it('should reject seat with invalid status', () => {
      const store = useReservationStore()
      const siege = createMockSiege({ statut: 'INVALID' as any })

      const result = store.selectSiege(siege)

      expect(result).toBe(false)
    })

    it('should update canProceedToPayment when depart is set', () => {
      const store = useReservationStore()
      store.setSelectedDepart(createMockDepart())
      const siege = createMockSiege()

      store.selectSiege(siege)

      expect(store.canProceedToPayment).toBe(true)
    })

    it('should keep canProceedToPayment false when no depart', () => {
      const store = useReservationStore()
      const siege = createMockSiege()

      store.selectSiege(siege)

      expect(store.canProceedToPayment).toBe(false)
    })
  })

  describe('clearSiegeSelection', () => {
    it('should clear selected siege', () => {
      const store = useReservationStore()
      store.selectSiege(createMockSiege())

      store.clearSiegeSelection()

      expect(store.selectedSiege).toBeNull()
    })

    it('should not clear error if set separately', () => {
      const store = useReservationStore()
      store.setError('Some error')
      // Don't call selectSiege which would clear error for valid seat
      // Just test that clearSiegeSelection doesn't touch error

      store.clearSiegeSelection()

      expect(store.error).toBe('Some error')
    })
  })

  describe('getters', () => {
    it('hasActiveReservation should reflect currentReservation', () => {
      const store = useReservationStore()

      expect(store.hasActiveReservation).toBe(false)

      store.setCurrentReservation(createMockReservation())
      expect(store.hasActiveReservation).toBe(true)

      store.setCurrentReservation(null as any)
      expect(store.hasActiveReservation).toBe(false)
    })

    it('isSiegeSelected should reflect selectedSiege', () => {
      const store = useReservationStore()

      expect(store.isSiegeSelected).toBe(false)

      store.selectSiege(createMockSiege())
      expect(store.isSiegeSelected).toBe(true)

      store.clearSiegeSelection()
      expect(store.isSiegeSelected).toBe(false)
    })

    it('siegesByNumero should map seats by numero', () => {
      const store = useReservationStore()
      const sieges = [
        createMockSiege({ id: 's1', numero: 5 }),
        createMockSiege({ id: 's2', numero: 10 }),
        createMockSiege({ id: 's3', numero: 15 }),
      ]
      store.setSiegesDisponibles(sieges)

      const map = store.siegesByNumero

      expect(map.size).toBe(3)
      expect(map.get(5)?.id).toBe('s1')
      expect(map.get(10)?.id).toBe('s2')
      expect(map.get(15)?.id).toBe('s3')
    })

    it('siegesByNumero should be empty when no seats', () => {
      const store = useReservationStore()
      expect(store.siegesByNumero.size).toBe(0)
    })
  })

  describe('setCurrentReservation / setCurrentBillet / setCurrentPaiement', () => {
    it('should set all three independently', () => {
      const store = useReservationStore()
      const res = createMockReservation()
      const bil = createMockBillet()
      const pay = createMockPaiement()

      store.setCurrentReservation(res)
      store.setCurrentBillet(bil)
      store.setCurrentPaiement(pay)

      expect(store.currentReservation).toEqual(res)
      expect(store.currentBillet).toEqual(bil)
      expect(store.currentPaiement).toEqual(pay)
    })
  })

  describe('clearAll', () => {
    it('should reset all state', () => {
      const store = useReservationStore()
      store.setSelectedDepart(createMockDepart())
      store.selectSiege(createMockSiege())
      store.setCurrentReservation(createMockReservation())
      store.setCurrentBillet(createMockBillet())
      store.setCurrentPaiement(createMockPaiement())
      store.setSiegesDisponibles([createMockSiege()])
      store.setError('Some error')

      store.clearAll()

      expect(store.selectedDepart).toBeNull()
      expect(store.selectedSiege).toBeNull()
      expect(store.currentReservation).toBeNull()
      expect(store.currentBillet).toBeNull()
      expect(store.currentPaiement).toBeNull()
      expect(store.siegesDisponibles).toEqual([])
      expect(store.error).toBeNull()
    })
  })

  describe('loading and error state', () => {
    it('should track loading state', () => {
      const store = useReservationStore()

      store.setLoading(true)
      expect(store.isLoading).toBe(true)

      store.setLoading(false)
      expect(store.isLoading).toBe(false)
    })

    it('should track error state', () => {
      const store = useReservationStore()

      store.setError('Test error')
      expect(store.error).toBe('Test error')

      store.setError(null)
      expect(store.error).toBeNull()
    })

    it('should clear error on new depart selection', () => {
      const store = useReservationStore()
      store.setError('Previous error')

      store.setSelectedDepart(createMockDepart())

      expect(store.error).toBeNull()
    })
  })

  describe('optimistic locking simulation', () => {
    it('should maintain seat version for optimistic locking', () => {
      const store = useReservationStore()
      const siege = createMockSiege({ version: 5 })

      store.selectSiege(siege)

      expect(store.selectedSiege?.version).toBe(5)
    })

    it('should handle seat with bloqueJusqua timestamp', () => {
      const store = useReservationStore()
      const futureTime = new Date(Date.now() + 10 * 60 * 1000).toISOString()
      const siege = createMockSiege({
        statut: 'BLOQUE',
        bloqueJusqua: futureTime,
      })

      const result = store.selectSiege(siege)

      expect(result).toBe(false)
      expect(siege.bloqueJusqua).toBe(futureTime)
    })
  })
})