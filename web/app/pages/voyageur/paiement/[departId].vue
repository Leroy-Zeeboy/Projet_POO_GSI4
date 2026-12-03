<script setup lang="ts">
import { useTrajetStore } from '~/stores/trajet'
import { useReservationStore } from '~/stores/reservation'
import { usePaiementStore } from '~/stores/paiement'
import { useRouter, useRoute } from 'vue-router'
import { onMounted, ref, computed, watch } from 'vue'
import { Card, Input, Select, Button, Loading, Badge, Modal } from '~/components/ui'

const trajetStore = useTrajetStore()
const reservationStore = useReservationStore()
const paiementStore = usePaiementStore()
const router = useRouter()
const route = useRoute()

const departId = computed(() => route.params.departId as string)

const depart = computed(() => trajetStore.selectedDepart)
const selectedSiege = computed(() => reservationStore.selectedSiege)

const currentStep = ref(1) // 1: passenger info, 2: payment method, 3: processing, 4: success
const isSubmitting = ref(false)

const passengerForm = reactive({
  nom: '',
  prenom: '',
  email: '',
  telephone: '',
  cni: '',
  dateNaissance: '',
  contactUrgenceNom: '',
  contactUrgenceTelephone: '',
})

const passengerErrors = ref<Record<string, string>>({})

const tariffClassique = computed(() => {
  const result = trajetStore.searchResults.find(r => r.depart.id === departId.value)
  return result?.tarifClassique || 10000
})

const totalAmount = computed(() => tariffClassique.value + 500) // + frais service

onMounted(async () => {
  if (!selectedSiege.value) {
    router.push(`/voyageur/siege/${departId.value}`)
    return
  }

  if (departId.value && !depart.value) {
    await trajetStore.loadSiegesForDepart(departId.value, true)
  }

  // Initialize payment
  await paiementStore.initPaiement(
    `res_temp_${Date.now()}`, // temporary reservation ID
    totalAmount.value,
    'MTN_MOMO',
    true
  )
})

function validatePassengerForm(): boolean {
  const errors: Record<string, string> = {}

  if (!passengerForm.nom.trim()) errors.nom = 'Le nom est requis'
  if (!passengerForm.prenom.trim()) errors.prenom = 'Le prénom est requis'
  if (!passengerForm.email.trim()) errors.email = 'L\'email est requis'
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(passengerForm.email)) errors.email = 'Email invalide'
  if (!passengerForm.telephone.trim()) errors.telephone = 'Le téléphone est requis'
  else if (!/^\+?237?\s?[6-9]\d{7}$/.test(passengerForm.telephone.replace(/\s/g, ''))) errors.telephone = 'Format: +237 6XX XX XX XX'
  if (!passengerForm.cni.trim()) errors.cni = 'Le CNI est requis'
  if (!passengerForm.dateNaissance) errors.dateNaissance = 'La date de naissance est requise'
  if (!passengerForm.contactUrgenceNom.trim()) errors.contactUrgenceNom = 'Le nom du contact d\'urgence est requis'
  if (!passengerForm.contactUrgenceTelephone.trim()) errors.contactUrgenceTelephone = 'Le téléphone du contact d\'urgence est requis'
  else if (!/^\+?237?\s?[6-9]\d{7}$/.test(passengerForm.contactUrgenceTelephone.replace(/\s/g, ''))) errors.contactUrgenceTelephone = 'Format: +237 6XX XX XX XX'

  passengerErrors.value = errors
  return Object.keys(errors).length === 0
}

async function goToPaymentMethod() {
  if (!validatePassengerForm()) return
  currentStep.value = 2
}

async function processPayment() {
  isSubmitting.value = true

  try {
    // In mock mode, we just simulate success
    const success = await paiementStore.processPaiement(true)

    if (success) {
      currentStep.value = 4 // Success
    } else {
      currentStep.value = 3 // Error
    }
  } finally {
    isSubmitting.value = false
  }
}

async function goToTicket() {
  router.push(`/voyageur/billet/${paiementStore.currentPaiement?.id || 'mock'}`)
}

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

const steps = [
  { number: 1, label: 'Passager', active: currentStep.value >= 1 },
  { number: 2, label: 'Paiement', active: currentStep.value >= 2 },
  { number: 3, label: 'Confirmation', active: currentStep.value >= 3 },
]
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Progress Steps -->
    <div class="flex items-center justify-between">
      <div
        v-for="(step, index) in steps"
        :key="step.number"
        class="flex items-center"
      >
        <div
          :class="[
            'w-8 h-8 rounded-full flex items-center justify-center text-sm font-medium transition-colors',
            step.active ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-500'
          ]"
        >
          {{ step.number }}
        </div>
        <span v-if="index < steps.length - 1"
          :class="['w-16 h-0.5 mx-2', steps[index + 1].active ? 'bg-blue-600' : 'bg-gray-200']"
        />
        <span class="text-xs text-gray-500 hidden sm:block w-20 text-center">{{ step.label }}</span>
      </div>
    </div>

    <!-- Step 1: Passenger Info -->
    <Card v-if="currentStep === 1" class="p-6">
      <div class="mb-6">
        <h2 class="text-xl font-bold text-gray-900">Informations du passager</h2>
        <p class="text-gray-600 mt-1">Ces informations apparaîtront sur le billet</p>
      </div>

      <form @submit.prevent="goToPaymentMethod" class="space-y-4">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <Input
            v-model="passengerForm.nom"
            label="Nom"
            placeholder="Dupont"
            :error="passengerErrors.nom"
            required
            autocomplete="family-name"
          />
          <Input
            v-model="passengerForm.prenom"
            label="Prénom"
            placeholder="Jean"
            :error="passengerErrors.prenom"
            required
            autocomplete="given-name"
          />
        </div>

        <Input
          v-model="passengerForm.email"
          type="email"
          label="Email"
          placeholder="jean.dupont@email.com"
          :error="passengerErrors.email"
          required
          autocomplete="email"
        />

        <Input
          v-model="passengerForm.telephone"
          type="tel"
          label="Téléphone"
          placeholder="+237 6XX XX XX XX"
          :error="passengerErrors.telephone"
          required
          autocomplete="tel"
        />

        <Input
          v-model="passengerForm.cni"
          label="Numéro CNI"
          placeholder="123456789"
          :error="passengerErrors.cni"
          required
        />

        <Input
          v-model="passengerForm.dateNaissance"
          type="date"
          label="Date de naissance"
          :error="passengerErrors.dateNaissance"
          required
          :max="new Date(Date.now() - 18 * 365 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]"
        />

        <div class="border-t border-gray-100 pt-4">
          <h3 class="font-medium text-gray-900 mb-3">Contact d'urgence</h3>
          <Input
            v-model="passengerForm.contactUrgenceNom"
            label="Nom du contact"
            placeholder="Marie Dupont"
            :error="passengerErrors.contactUrgenceNom"
            required
          />
          <Input
            v-model="passengerForm.contactUrgenceTelephone"
            type="tel"
            label="Téléphone du contact"
            placeholder="+237 6XX XX XX XX"
            :error="passengerErrors.contactUrgenceTelephone"
            required
          />
        </div>

        <Button
          type="submit"
          variant="primary"
          size="lg"
          fullWidth
          class="mt-2"
        >
          Continuer
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6" />
          </svg>
        </Button>
      </form>
    </Card>

    <!-- Step 2: Payment Method -->
    <Card v-if="currentStep === 2" class="p-6">
      <div class="mb-6">
        <h2 class="text-xl font-bold text-gray-900">Mode de paiement</h2>
        <p class="text-gray-600 mt-1">Sélectionnez votre méthode de paiement préférée</p>
      </div>

      <div class="space-y-3 mb-6">
        <label
          v-for="mode in paiementStore.modePaiementOptions"
          :key="mode.value"
          class="flex items-center p-4 border-2 rounded-lg cursor-pointer transition-colors"
          :class="[
            paiementStore.selectedMode === mode.value
              ? 'border-blue-500 bg-blue-50'
              : 'border-gray-200 hover:border-gray-300'
          ]"
        >
          <input
            type="radio"
            :value="mode.value"
            v-model="paiementStore.selectedMode"
            class="sr-only"
            @change="() => {}"
          />
          <span class="text-2xl mr-3" aria-hidden="true">{{ mode.icon }}</span>
          <div class="flex-1">
            <p class="font-medium text-gray-900">{{ mode.label }}</p>
            <p class="text-sm text-gray-500">{{ mode.description }}</p>
          </div>
          <svg
            v-if="paiementStore.selectedMode === mode.value"
            class="h-5 w-5 text-blue-600"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
            aria-hidden="true"
          >
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
          </svg>
        </label>
      </div>

      <!-- Phone & OTP for Mobile Money -->
      <div v-if="paiementStore.selectedMode !== 'ESPECES'" class="space-y-4 p-4 bg-gray-50 rounded-lg">
        <Input
          v-model="paiementStore.phoneNumber"
          type="tel"
          label="Numéro de téléphone (Mobile Money)"
          placeholder="+237 6XX XX XX XX"
          @input="paiementStore.setPhoneNumber($event.target.value)"
        />
        <Input
          v-model="paiementStore.otpCode"
          type="tel"
          label="Code OTP reçu par SMS"
          placeholder="123456"
          @input="paiementStore.setOtpCode($event.target.value)"
          autocomplete="one-time-code"
        />
        <p class="text-sm text-gray-500">
          Un code de confirmation sera envoyé au {{ paiementStore.phoneNumber }}
        </p>
      </div>

      <!-- Cash Payment Info -->
      <div v-else class="p-4 bg-amber-50 border border-amber-200 rounded-lg">
        <div class="flex items-start gap-3">
          <svg class="h-6 w-6 text-amber-600 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
          </svg>
          <div>
            <p class="font-medium text-amber-900">Paiement en espèces</p>
            <p class="text-sm text-amber-700 mt-1">
              Présentez-vous à l'agence de départ avec votre CNI pour finaliser le paiement.
              Votre réservation sera maintenue pendant 30 minutes.
            </p>
          </div>
        </div>
      </div>

      <!-- Price Summary -->
      <div class="border-t border-gray-100 pt-4 space-y-2">
        <div class="flex justify-between text-sm">
          <span class="text-gray-600">Tarif</span>
          <span class="font-medium">{{ formatPrice(tariffClassique) }}</span>
        </div>
        <div class="flex justify-between text-sm">
          <span class="text-gray-600">Frais de service</span>
          <span class="font-medium">500 FCFA</span>
        </div>
        <div class="border-t border-gray-200 pt-2 flex justify-between text-lg font-bold">
          <span>Total à payer</span>
          <span>{{ formatPrice(totalAmount) }}</span>
        </div>
      </div>

      <div class="flex gap-3 mt-6">
        <Button variant="secondary" @click="currentStep.value = 1" fullWidth>
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Retour
        </Button>
        <Button
          variant="primary"
          :disabled="!paiementStore.canProcess || isSubmitting"
          :loading="isSubmitting"
          @click="processPayment"
          fullWidth
        >
          Payer {{ formatPrice(totalAmount) }}
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6" />
          </svg>
        </Button>
      </div>
    </Card>

    <!-- Step 3: Processing -->
    <Card v-if="currentStep === 3" class="p-12 text-center">
      <Loading size="lg" variant="spinner" text="Traitement du paiement en cours..." />
      <p class="mt-4 text-gray-600">Merci de patienter, ne fermez pas cette page</p>
    </Card>

    <!-- Step 4: Success -->
    <Card v-if="currentStep === 4" class="p-8 text-center">
      <div class="mx-auto w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mb-4">
        <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
        </svg>
      </div>
      <h2 class="text-2xl font-bold text-gray-900">Paiement réussi !</h2>
      <p class="mt-2 text-gray-600">Votre billet a été généré avec succès</p>

      <div class="mt-6 p-4 bg-gray-50 rounded-lg text-left">
        <div class="space-y-2 text-sm">
          <div class="flex justify-between">
            <span class="text-gray-500">Référence paiement</span>
            <span class="font-mono font-medium">{{ paiementStore.currentPaiement?.referenceExterne }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Montant</span>
            <span class="font-medium">{{ formatPrice(totalAmount) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Mode</span>
            <span class="font-medium capitalize">{{ paiementStore.currentModeLabel }}</span>
          </div>
        </div>
      </div>

      <div class="mt-6 flex gap-3">
        <Button variant="primary" size="lg" @click="goToTicket" fullWidth>
          Voir mon billet
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
          </svg>
        </Button>
        <Button variant="secondary" size="lg" @click="router.push('/voyageur/rechercher')" fullWidth>
          Nouvelle recherche
        </Button>
      </div>
    </Card>

    <!-- Error State -->
    <div v-if="paiementStore.error && currentStep !== 4" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ paiementStore.error }}
      <Button variant="outline" size="sm" class="mt-2" @click="currentStep.value = 2">
        Réessayer
      </Button>
    </div>
  </div>
</template>