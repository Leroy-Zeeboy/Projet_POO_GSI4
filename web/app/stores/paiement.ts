import { defineStore } from 'pinia'
import type { Paiement, ModePaiement, StatutPaiement } from '~/utils/types'
import { useApi } from '~/composables/useApi'
import { ref, computed } from 'vue'

// Mock data
const MOCK_PAIEMENTS: Record<string, Paiement> = {}

function generatePaiementId(): string {
  return `pay_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`
}

function generateReferenceExterne(mode: ModePaiement): string {
  const prefix = mode === 'MTN_MOMO' ? 'MTN' : mode === 'ORANGE_MONEY' ? 'OM' : 'CASH'
  return `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8).toUpperCase()}`
}

const MODE_PAIEMENT_LABELS: Record<ModePaiement, string> = {
  MTN_MOMO: 'MTN MoMo',
  ORANGE_MONEY: 'Orange Money',
  ESPECES: 'Espèces (au guichet)',
}

const MODE_PAIEMENT_ICONS: Record<ModePaiement, string> = {
  MTN_MOMO: '📱',
  ORANGE_MONEY: '📱',
  ESPECES: '💵',
}

export const usePaiementStore = defineStore('paiement', () => {
  const { post, get } = useApi()

  // State
  const currentPaiement = ref<Paiement | null>(null)
  const paiementHistory = ref<Paiement[]>([])
  const isProcessing = ref(false)
  const error = ref<string | null>(null)
  const selectedMode = ref<ModePaiement>('MTN_MOMO')
  const phoneNumber = ref('')
  const otpCode = ref('')

  // Getters
  const modePaiementOptions = computed(() => [
    { value: 'MTN_MOMO', label: 'MTN MoMo', icon: '📱', description: 'Paiement via MTN Mobile Money' },
    { value: 'ORANGE_MONEY', label: 'Orange Money', icon: '📱', description: 'Paiement via Orange Money' },
    { value: 'ESPECES', label: 'Espèces au guichet', icon: '💵', description: 'Paiement en espèces à l\'agence' },
  ])

  const currentModeLabel = computed(() => MODE_PAIEMENT_LABELS[selectedMode.value])
  const currentModeIcon = computed(() => MODE_PAIEMENT_ICONS[selectedMode.value])
  const canProcess = computed(() => {
    if (selectedMode.value === 'ESPECES') return true
    return phoneNumber.value.length >= 9 && otpCode.value.length >= 4
  })

  // Actions
  const initPaiement = async (
    reservationId: string,
    montant: number,
    mode: ModePaiement
  ): Promise<Paiement | null> => {
    isProcessing.value = true
    error.value = null
    selectedMode.value = mode

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        // Simulate API delay
        await new Promise(r => setTimeout(r, 800))

        const paiement: Paiement = {
          id: generatePaiementId(),
          reservationId,
          montant,
          mode,
          statut: 'INITIE',
          referenceExterne: generateReferenceExterne(mode),
          dateCreation: new Date().toISOString(),
          dateReussite: null,
          idempotencyKey: `idem_${Date.now()}_${Math.random().toString(36).slice(2)}`,
        }

        MOCK_PAIEMENTS[paiement.id] = paiement
        currentPaiement.value = paiement
        return paiement
      } else {
        const paiement = await post<Paiement>('/paiements', {
          reservationId,
          montant,
          mode,
        })
        currentPaiement.value = paiement
        return paiement
      }
    } catch (e) {
      error.value = 'Erreur lors de l\'initialisation du paiement'
      console.error(e)
      return null
    } finally {
      isProcessing.value = false
    }
  }

  const processPaiement = async (): Promise<boolean> => {
    if (!currentPaiement.value) return false

    isProcessing.value = true
    error.value = null

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        // Simulate payment processing
        await new Promise(r => setTimeout(r, 2000))

        // Simulate success (90% success rate)
        const success = Math.random() > 0.1

        if (success) {
          currentPaiement.value = {
            ...currentPaiement.value,
            statut: 'REUSSI',
            dateReussite: new Date().toISOString(),
          }
          MOCK_PAIEMENTS[currentPaiement.value.id] = currentPaiement.value
          return true
        } else {
          currentPaiement.value = {
            ...currentPaiement.value,
            statut: 'ECHOUE',
          }
          error.value = 'Le paiement a échoué. Veuillez réessayer.'
          return false
        }
      } else {
        const paiement = await post<Paiement>(`/paiements/${currentPaiement.value.id}/process`, {
          phoneNumber: phoneNumber.value,
          otpCode: otpCode.value,
        })
        currentPaiement.value = paiement
        return paiement.statut === 'REUSSI'
      }
    } catch (e) {
      error.value = 'Erreur lors du traitement du paiement'
      console.error(e)
      return false
    } finally {
      isProcessing.value = false
    }
  }

  const checkPaiementStatus = async (paiementId: string): Promise<Paiement | null> => {
    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        return MOCK_PAIEMENTS[paiementId] || null
      } else {
        const paiement = await get<Paiement>(`/paiements/${paiementId}`)
        currentPaiement.value = paiement
        return paiement
      }
    } catch (e) {
      error.value = 'Erreur lors de la vérification du statut'
      console.error(e)
      return null
    }
  }

  const loadPaiementHistory = async () => {
    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        paiementHistory.value = Object.values(MOCK_PAIEMENTS).sort(
          (a, b) => new Date(b.dateCreation).getTime() - new Date(a.dateCreation).getTime()
        )
      } else {
        const history = await get<Paiement[]>('/paiements/history')
        paiementHistory.value = history
      }
    } catch (e) {
      error.value = 'Erreur lors du chargement de l\'historique'
      console.error(e)
    }
  }

  const resetPaiement = () => {
    currentPaiement.value = null
    phoneNumber.value = ''
    otpCode.value = ''
    error.value = null
  }

  const setPhoneNumber = (phone: string) => {
    phoneNumber.value = phone.replace(/\D/g, '')
  }

  const setOtpCode = (code: string) => {
    otpCode.value = code.replace(/\D/g, '')
  }

  const getStatutLabel = (statut: StatutPaiement): string => {
    const labels: Record<StatutPaiement, string> = {
      INITIE: 'En attente',
      REUSSI: 'Réussi',
      ECHOUE: 'Échoué',
      REMBOURSE: 'Remboursé',
    }
    return labels[statut]
  }

  const getStatutVariant = (statut: StatutPaiement): 'success' | 'warning' | 'danger' | 'info' | 'gray' => {
    const variants: Record<StatutPaiement, 'success' | 'warning' | 'danger' | 'info' | 'gray'> = {
      INITIE: 'info',
      REUSSI: 'success',
      ECHOUE: 'danger',
      REMBOURSE: 'warning',
    }
    return variants[statut]
  }

  return {
    // State
    currentPaiement,
    paiementHistory,
    isProcessing,
    error,
    selectedMode,
    phoneNumber,
    otpCode,

    // Getters
    modePaiementOptions,
    currentModeLabel,
    currentModeIcon,
    canProcess,

    // Actions
    initPaiement,
    processPaiement,
    checkPaiementStatus,
    loadPaiementHistory,
    resetPaiement,
    setPhoneNumber,
    setOtpCode,
    getStatutLabel,
    getStatutVariant,
  }
})