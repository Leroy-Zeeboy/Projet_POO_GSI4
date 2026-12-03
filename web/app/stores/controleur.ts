import { defineStore } from 'pinia'
import type { Embarquement, Manifeste, Depart, Billet } from '~/utils/types'
import { useApi } from '~/composables/useApi'
import { ref, computed } from 'vue'

// Mock data
const MOCK_EMBARQUEMENTS: Embarquement[] = []
const MOCK_MANIFESTES: Map<string, Manifeste> = new Map()

function generateMockScans(departId: string, count = 15): Embarquement[] {
  const scans: Embarquement[] = []
  const statuts: ('EMBARQUE' | 'EN_ATTENTE')[] = ['EMBARQUE', 'EMBARQUE', 'EMBARQUE', 'EN_ATTENTE']

  for (let i = 1; i <= count; i++) {
    const statut = statuts[Math.floor(Math.random() * statuts.length)]
    scans.push({
      id: `emb_${departId}_${i}`,
      billetId: `bil_${departId}_${i}`,
      departId,
      passagerId: `pass_${i}`,
      siegeNumero: i,
      cni: `12345678${i.toString().padStart(2, '0')}`,
      contactUrgence: `Contact ${i} - 6XX XX XX XX`,
      scanneAt: new Date(Date.now() - Math.random() * 3600000).toISOString(),
      horsLigne: Math.random() < 0.1,
    })
  }
  return scans
}

export const useControleurStore = defineStore('controleur', () => {
  const { get, post } = useApi()

  // State
  const currentDepart = ref<Depart | null>(null)
  const scans = ref<Embarquement[]>([])
  const manifeste = ref<Manifeste | null>(null)
  const isScanning = ref(false)
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const lastScanResult = ref<{ success: boolean; message: string; billet?: Billet } | null>(null)
  const offlineQueue = ref<Embarquement[]>([])

  // Getters
  const embarquesCount = computed(() => scans.value.filter(s => !s.horsLigne).length)
  const horsLigneCount = computed(() => scans.value.filter(s => s.horsLigne).length)
  const totalScans = computed(() => scans.value.length)
  const canCloseManifeste = computed(() => scans.value.length > 0)

  const scansByStatus = computed(() => ({
    embarques: scans.value.filter(s => !s.horsLigne),
    horsLigne: scans.value.filter(s => s.horsLigne),
  }))

  // Actions
  const loadDepartForControle = async (departId: string) => {
    isLoading.value = true
    error.value = null

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        await new Promise(r => setTimeout(r, 300))
        // Mock depart
        currentDepart.value = {
          id: departId,
          ligneId: 'ligne_1',
          horaireId: 'hor_1',
          busId: 'bus_1',
          dateDepart: new Date().toISOString(),
          statut: 'EN_COURS',
          placesDisponibles: 40,
          placesTotal: 70,
          createdAt: new Date().toISOString(),
        }

        // Load existing scans
        scans.value = MOCK_EMBARQUEMENTS.filter(e => e.departId === departId)

        // Load or create manifeste
        if (!MOCK_MANIFESTES.has(departId)) {
          MOCK_MANIFESTES.set(departId, {
            id: `man_${departId}`,
            departId,
            passagers: [...scans.value],
            dateCloture: null,
            clos: false,
            hashPrecedent: null,
            hashActuel: `hash_${Date.now()}`,
          })
        }
        manifeste.value = MOCK_MANIFESTES.get(departId) || null
      } else {
        const depart = await get<Depart>(`/departs/${departId}`)
        currentDepart.value = depart
        const scansData = await get<Embarquement[]>(`/departs/${departId}/embarquements`)
        scans.value = scansData
        const manifesteData = await get<Manifeste>(`/departs/${departId}/manifeste`)
        manifeste.value = manifesteData
      }
    } catch (e) {
      error.value = 'Erreur lors du chargement du départ'
      console.error(e)
    } finally {
      isLoading.value = false
    }
  }

  const scanQRCode = async (qrCode: string): Promise<{ success: boolean; message: string; billet?: Billet }> => {
    isScanning.value = true
    error.value = null
    lastScanResult.value = null

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        await new Promise(r => setTimeout(r, 500))

        // Simulate QR code parsing: {"billetId":"bil_123","departId":"dep_456","signature":"..."}
        let parsed: { billetId: string; departId: string; signature: string } | null = null
        try {
          parsed = JSON.parse(qrCode)
        } catch {
          lastScanResult.value = { success: false, message: 'QR Code invalide' }
          return lastScanResult.value
        }

        // Check if already scanned
        const alreadyScanned = scans.value.find(s => s.billetId === parsed.billetId)
        if (alreadyScanned) {
          lastScanResult.value = {
            success: false,
            message: `Déjà scanné à ${new Date(alreadyScanned.scanneAt).toLocaleTimeString('fr-FR')}`,
          }
          return lastScanResult.value
        }

        // Check if belongs to current depart
        if (parsed.departId !== currentDepart.value?.id) {
          lastScanResult.value = {
            success: false,
            message: 'Ce billet ne correspond pas à ce départ',
          }
          return lastScanResult.value
        }

        // Simulate billet lookup
        const mockBillet: Billet = {
          id: parsed.billetId,
          reservationId: `res_${parsed.billetId}`,
          departId: parsed.departId,
          siegeNumero: scans.value.length + 1,
          passager: {
            id: `pass_${scans.value.length + 1}`,
            nom: 'Dupont',
            prenom: 'Jean',
            email: 'jean.dupont@email.com',
            telephone: '6XX XX XX XX',
            cni: '123456789',
            dateNaissance: '1990-01-01',
            contactUrgenceNom: 'Marie Dupont',
            contactUrgenceTelephone: '6YY YY YY YY',
          },
          qrCode: qrCode,
          qrSignature: parsed.signature,
          statut: 'EMIS',
          dateEmission: new Date().toISOString(),
          dateEmbarquement: null,
        }

        // Create embarquement record
        const embarquement: Embarquement = {
          id: `emb_${parsed.billetId}_${Date.now()}`,
          billetId: parsed.billetId,
          departId: parsed.departId,
          passagerId: mockBillet.passager.id,
          siegeNumero: mockBillet.siegeNumero,
          cni: mockBillet.passager.cni,
          contactUrgence: `${mockBillet.passager.contactUrgenceNom} - ${mockBillet.passager.contactUrgenceTelephone}`,
          scanneAt: new Date().toISOString(),
          horsLigne: false,
        }

        scans.value.push(embarquement)
        MOCK_EMBARQUEMENTS.push(embarquement)

        // Update manifeste
        if (manifeste.value) {
          manifeste.value.passagers = [...scans.value]
          manifeste.value.hashActuel = `hash_${Date.now()}`
        }

        lastScanResult.value = { success: true, message: 'Embarquement validé', billet: mockBillet }
        return lastScanResult.value
      } else {
        const result = await post<{ success: boolean; message: string; billet?: Billet; embarquement?: Embarquement }>(
          `/embarquements/scan`,
          { qrCode, departId: currentDepart.value?.id }
        )
        lastScanResult.value = result

        if (result.success && result.embarquement) {
          scans.value.push(result.embarquement)
          if (manifeste.value) {
            manifeste.value.passagers = [...scans.value]
          }
        }
        return result
      }
    } catch (e) {
      lastScanResult.value = { success: false, message: 'Erreur lors du scan' }
      return lastScanResult.value
    } finally {
      isScanning.value = false
    }
  }

  const addOfflineScan = (embarquement: Embarquement) => {
    offlineQueue.value.push(embarquement)
    scans.value.push(embarquement)
    if (manifeste.value) {
      manifeste.value.passagers = [...scans.value]
    }
  }

  const syncOfflineScans = async () => {
    if (offlineQueue.value.length === 0) return { synced: 0, failed: 0 }

    isLoading.value = true
    let synced = 0
    let failed = 0

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        await new Promise(r => setTimeout(r, 1000))
        // Simulate sync - all succeed in mock
        synced = offlineQueue.value.length
        offlineQueue.value = []
      } else {
        for (const scan of offlineQueue.value) {
          try {
            await post('/embarquements/sync', scan)
            synced++
          } catch {
            failed++
          }
        }
        offlineQueue.value = offlineQueue.value.slice(synced)
      }
    } catch (e) {
      error.value = 'Erreur lors de la synchronisation'
      console.error(e)
    } finally {
      isLoading.value = false
    }

    return { synced, failed }
  }

  const closeManifeste = async (): Promise<boolean> => {
    if (!manifeste.value || !currentDepart.value) return false

    isLoading.value = true
    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        await new Promise(r => setTimeout(r, 500))
        manifeste.value.clos = true
        manifeste.value.dateCloture = new Date().toISOString()
        return true
      } else {
        const updated = await post<Manifeste>(`/departs/${currentDepart.value.id}/manifeste/close`, {})
        manifeste.value = updated
        return true
      }
    } catch (e) {
      error.value = 'Erreur lors de la clôture du manifeste'
      console.error(e)
      return false
    } finally {
      isLoading.value = false
    }
  }

  const clearScanResult = () => {
    lastScanResult.value = null
  }

  const reset = () => {
    currentDepart.value = null
    scans.value = []
    manifeste.value = null
    lastScanResult.value = null
    offlineQueue.value = []
    error.value = null
  }

  return {
    // State
    currentDepart,
    scans,
    manifeste,
    isScanning,
    isLoading,
    error,
    lastScanResult,
    offlineQueue,

    // Getters
    embarquesCount,
    horsLigneCount,
    totalScans,
    canCloseManifeste,
    scansByStatus,

    // Actions
    loadDepartForControle,
    scanQRCode,
    addOfflineScan,
    syncOfflineScans,
    closeManifeste,
    clearScanResult,
    reset,
  }
})