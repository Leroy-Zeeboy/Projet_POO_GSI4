<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useApi } from '~/composables/useApi'
import { useReservationStore } from '~/stores/reservation'
import type { ModePaiement } from '~/utils/types'

const route = useRoute()
const router = useRouter()
const { post } = useApi()
const reservationStore = useReservationStore()

const departId = route.params.departId as string
const siegeId = route.params.siegeId as string

const loading = ref(false)
const processing = ref(false)
const error = ref<string | null>(null)
const success = ref(false)

const passager = ref({
  nom: '',
  prenom: '',
  email: '',
  telephone: '',
  cni: '',
  dateNaissance: '',
  contactUrgenceNom: '',
  contactUrgenceTelephone: '',
  isEnfant: false,
})

const modePaiement = ref<ModePaiement>('MTN_MOMO')
const numeroTelephone = ref('')
const idempotencyKey = ref(crypto.randomUUID())

const montantTotal = computed(() => {
  // TODO: calculer selon classe, enfant, etc.
  return 5000
})

const modesPaiement: { value: ModePaiement; label: string; icon: string }[] = [
  { value: 'MTN_MOMO', label: 'MTN MoMo', icon: '📱' },
  { value: 'ORANGE_MONEY', label: 'Orange Money', icon: '📱' },
  { value: 'ESPECES', label: 'Espèces au guichet', icon: '💵' },
]

async function submitReservation() {
  error.value = null
  loading.value = true

  try {
    const reservation = await post<any>('/reservations', {
      departId,
      siegeId,
      passager: passager.value,
      idempotencyKey: idempotencyKey.value,
    }, { useMock: true })

    reservationStore.setCurrentReservation(reservation)
    return reservation
  } catch (e: any) {
    error.value = e.error?.message || 'Erreur création réservation'
    throw e
  } finally {
    loading.value = false
  }
}

async function initierPaiement(reservationId: string) {
  processing.value = true
  error.value = null

  try {
    const paiement = await post<any>('/paiements', {
      reservationId,
      montant: montantTotal.value,
      mode: modePaiement.value,
      telephone: modePaiement.value !== 'ESPECES' ? numeroTelephone.value : undefined,
      idempotencyKey: idempotencyKey.value,
    }, { useMock: true })

    reservationStore.setCurrentPaiement(paiement)

    if (paiement.statut === 'REUSSI') {
      await pollBillet(paiement.id)
    } else if (paiement.statut === 'INITIE') {
      // Simuler attente paiement mobile money
      await simulateMobileMoney(paiement.id)
    }
  } catch (e: any) {
    error.value = e.error?.message || 'Erreur paiement'
  } finally {
    processing.value = false
  }
}

async function pollBillet(paiementId: string) {
  const { get } = useApi()
  let attempts = 0
  const maxAttempts = 30

  while (attempts < maxAttempts) {
    await new Promise(r => setTimeout(r, 2000))
    try {
      const billet = await get<any>(`/billets/paiement/${paiementId}`, { useMock: true })
      if (billet) {
        reservationStore.setCurrentBillet(billet)
        success.value = true
        return
      }
    } catch (e) {
      // Continue polling
    }
    attempts++
  }
  error.value = 'Délai d\'attente dépassé pour la génération du billet'
}

async function simulateMobileMoney(paiementId: string) {
  // Simulation : après 5 secondes, paiement réussi
  await new Promise(r => setTimeout(r, 5000))
  await pollBillet(paiementId)
}

async function handleSubmit() {
  if (!passager.value.nom || !passager.value.prenom || !passager.value.telephone) {
    error.value = 'Veuillez remplir tous les champs obligatoires'
    return
  }

  if (modePaiement.value !== 'ESPECES' && !numeroTelephone.value) {
    error.value = 'Numéro de téléphone requis pour le paiement mobile'
    return
  }

  try {
    const reservation = await submitReservation()
    await initierPaiement(reservation.id)
  } catch (e) {
    // Erreur déjà gérée
  }
}

function goToBillet() {
  router.push({
    name: 'reservation-billet',
    params: { billetId: reservationStore.currentBillet?.id },
  })
}

watch(() => route.params.siegeId, () => {
  success.value = false
  error.value = null
}, { immediate: true })
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm border-b border-gray-100 sticky top-0 z-10">
      <div class="container-main">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-4">
            <NuxtLink to="/" class="text-2xl font-bold text-blue-600">VoyageCam</NuxtLink>
            <div class="hidden md:flex items-center gap-2 text-sm text-gray-600">
              <span class="badge-success">1. Siège</span>
              <span class="text-gray-300">→</span>
              <span class="badge-info font-medium">2. Paiement</span>
              <span class="text-gray-300">→</span>
              <span class="badge-gray">3. Billet</span>
            </div>
          </div>
        </div>
      </div>
    </header>

    <main class="container-main page-section">
      <div class="max-w-2xl mx-auto">
        <div v-if="success" class="text-center py-12">
          <div class="mx-auto w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mb-4">
            <svg class="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path></svg>
          </div>
          <h2 class="text-2xl font-bold text-gray-900">Paiement réussi !</h2>
          <p class="mt-2 text-gray-600">Votre billet a été généré.</p>
          <button @click="goToBillet" class="btn-primary mt-6 inline-block">Voir mon billet</button>
        </div>

        <div v-else class="space-y-6">
          <div class="card">
            <div class="card-header">
              <h2 class="text-xl font-semibold text-gray-900">Informations passager</h2>
            </div>
            <div class="card-body space-y-4">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label for="nom" class="label">Nom *</label>
                  <input id="nom" type="text" v-model="passager.nom" class="input" required />
                </div>
                <div>
                  <label for="prenom" class="label">Prénom *</label>
                  <input id="prenom" type="text" v-model="passager.prenom" class="input" required />
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label for="email" class="label">Email</label>
                  <input id="email" type="email" v-model="passager.email" class="input" />
                </div>
                <div>
                  <label for="telephone" class="label">Téléphone *</label>
                  <input id="telephone" type="tel" v-model="passager.telephone" class="input" required />
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label for="cni" class="label">Numéro CNI *</label>
                  <input id="cni" type="text" v-model="passager.cni" class="input" required />
                </div>
                <div>
                  <label for="dateNaissance" class="label">Date de naissance</label>
                  <input id="dateNaissance" type="date" v-model="passager.dateNaissance" class="input" />
                </div>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label for="contactUrgenceNom" class="label">Contact urgence - Nom *</label>
                  <input id="contactUrgenceNom" type="text" v-model="passager.contactUrgenceNom" class="input" required />
                </div>
                <div>
                  <label for="contactUrgenceTelephone" class="label">Contact urgence - Téléphone *</label>
                  <input id="contactUrgenceTelephone" type="tel" v-model="passager.contactUrgenceTelephone" class="input" required />
                </div>
              </div>
              <div class="flex items-center gap-2">
                <input id="isEnfant" type="checkbox" v-model="passager.isEnfant" class="h-4 w-4 text-blue-600 rounded" />
                <label for="isEnfant" class="text-sm text-gray-700">Tarif enfant (-50%)</label>
              </div>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <h2 class="text-xl font-semibold text-gray-900">Mode de paiement</h2>
            </div>
            <div class="card-body space-y-4">
              <div class="grid grid-cols-1 md:grid-cols-3 gap-3">
                <label v-for="mode in modesPaiement" :key="mode.value" class="relative cursor-pointer">
                  <input
                    type="radio"
                    :value="mode.value"
                    v-model="modePaiement"
                    name="modePaiement"
                    class="sr-only"
                  />
                  <div :class="[
                    'p-4 rounded-lg border-2 text-center transition-all',
                    modePaiement === mode.value ? 'border-blue-500 bg-blue-50' : 'border-gray-200 hover:border-gray-300'
                  ]">
                    <div class="text-3xl mb-2">{{ mode.icon }}</div>
                    <div class="font-medium">{{ mode.label }}</div>
                  </div>
                </label>
              </div>

              <div v-if="modePaiement !== 'ESPECES'" class="space-y-2">
                <label for="numeroTelephone" class="label">Numéro Mobile Money *</label>
                <input
                  id="numeroTelephone"
                  type="tel"
                  v-model="numeroTelephone"
                  placeholder="Ex: 6XX XXXX XX"
                  class="input"
                  required
                />
              </div>

              <div v-if="modePaiement === 'ESPECES'" class="p-4 bg-amber-50 border border-amber-200 rounded-lg">
                <p class="text-sm text-amber-800">
                  <strong>Paiement au guichet :</strong> Présentez-vous au guichet de l'agence dans les 10 minutes
                  pour finaliser le paiement. Votre siège sera libéré après ce délai.
                </p>
              </div>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <h2 class="text-xl font-semibold text-gray-900">Récapitulatif</h2>
            </div>
            <div class="card-body">
              <div class="space-y-2 text-sm">
                <div class="flex justify-between">
                  <span class="text-gray-600">Montant total</span>
                  <span class="font-medium">{{ montantTotal.toLocaleString() }} FCFA</span>
                </div>
                <div v-if="passager.isEnfant" class="flex justify-between text-green-600">
                  <span>Tarif enfant appliqué</span>
                  <span>-50%</span>
                </div>
                <hr class="border-gray-200">
                <div class="flex justify-between text-lg font-bold">
                  <span>À payer</span>
                  <span>{{ (montantTotal * (passager.isEnfant ? 0.5 : 1)).toLocaleString() }} FCFA</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700 text-sm">
            {{ error }}
          </div>

          <div class="flex gap-3">
            <NuxtLink
              :to="{ name: 'reservation-siege', params: { departId } }"
              class="btn-secondary flex-1 text-center"
            >
              Retour
            </NuxtLink>
            <button
              @click="handleSubmit"
              :disabled="loading || processing"
              class="btn-primary flex-1"
            >
              <span v-if="processing" class="flex items-center justify-center gap-2">
                <svg class="animate-spin h-5 w-5" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                Traitement...
              </span>
              <span v-else-if="loading">Création réservation...</span>
              <span v-else>Payer {{ (montantTotal * (passager.isEnfant ? 0.5 : 1)).toLocaleString() }} FCFA</span>
            </button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>