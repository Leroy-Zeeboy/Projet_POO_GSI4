<script setup lang="ts">
import { useTrajetStore } from '~/stores/trajet'
import { useReservationStore } from '~/stores/reservation'
import { useRouter, useRoute } from 'vue-router'
import { onMounted, computed, watch } from 'vue'
import { Card, Button, Badge, Loading, SeatMap } from '~/components/ui'

const trajetStore = useTrajetStore()
const reservationStore = useReservationStore()
const router = useRouter()
const route = useRoute()

const departId = computed(() => route.params.departId as string)

const depart = computed(() => trajetStore.selectedDepart)
const sieges = computed(() => trajetStore.siegesDisponibles)
const selectedSiege = computed(() => reservationStore.selectedSiege)
const isLoading = computed(() => trajetStore.isLoading)

const availableSeats = computed(() => sieges.value.filter(s => s.statut === 'LIBRE').length)
const blockedSeats = computed(() => sieges.value.filter(s => s.statut === 'BLOQUE').length)
const occupiedSeats = computed(() => sieges.value.filter(s => s.statut === 'OCCUPE').length)

const busLayout = computed(() => ({
  rows: Math.ceil((depart.value?.placesTotal || 70) / 4),
  seatsPerRow: 4,
  aisleAfter: 2,
}))

onMounted(async () => {
  if (departId.value && !depart.value) {
    await trajetStore.loadSiegesForDepart(departId.value, true)
  }
})

watch(departId, async (newId) => {
  if (newId) {
    await trajetStore.loadSiegesForDepart(newId, true)
  }
})

async function handleSeatSelect(siege: any) {
  reservationStore.selectSiege(siege)
}

async function handleSeatDeselect() {
  reservationStore.clearSiegeSelection()
}

async function proceedToPayment() {
  if (!reservationStore.canProceedToPayment) return
  router.push(`/voyageur/paiement/${departId.value}`)
}

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header with Depart Info -->
    <div v-if="depart" class="space-y-4">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-2xl font-bold text-gray-900">Choisir votre siège</h1>
          <p class="mt-1 text-gray-600">
            {{ depart.placesDisponibles }} places disponibles sur {{ depart.placesTotal }}
          </p>
        </div>
        <Badge variant="info" :dot="true" dotColor="#3b82f6">
          {{ depart.statut }}
        </Badge>
      </div>

      <Card class="p-4">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
          <div>
            <p class="text-gray-500">Ligne</p>
            <p class="font-medium" v-if="trajetStore.searchResults.length">
              {{ trajetStore.searchResults.find(r => r.depart.id === departId)?.ligne.nom || 'N/A' }}
            </p>
          </div>
          <div>
            <p class="text-gray-500">Départ</p>
            <p class="font-medium">{{ new Date(depart.dateDepart).toLocaleString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' }) }}</p>
          </div>
          <div>
            <p class="text-gray-500">Bus</p>
            <p class="font-medium" v-if="trajetStore.searchResults.length">
              {{ trajetStore.searchResults.find(r => r.depart.id === departId)?.bus.immatriculation || 'N/A' }}
            </p>
          </div>
          <div>
            <p class="text-gray-500">Classe</p>
            <p class="font-medium" v-if="trajetStore.searchResults.length">
              <Badge :variant="trajetStore.searchResults.find(r => r.depart.id === departId)?.bus.classe === 'VIP' ? 'success' : 'default'">
                {{ trajetStore.searchResults.find(r => r.depart.id === departId)?.bus.classe || 'N/A' }}
              </Badge>
            </p>
          </div>
        </div>
      </Card>
    </div>

    <!-- Seat Map Legend -->
    <div class="flex flex-wrap gap-4 text-sm" role="group" aria-label="Légende">
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-green-100 border-green-400"></span>
        <span class="text-gray-700">Disponible ({{ availableSeats }})</span>
      </div>
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-yellow-100 border-yellow-400"></span>
        <span class="text-gray-700">Bloqué ({{ blockedSeats }})</span>
      </div>
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-red-100 border-red-400"></span>
        <span class="text-gray-700">Occupé ({{ occupiedSeats }})</span>
      </div>
      <div v-if="selectedSiege" class="flex items-center gap-2 ml-auto">
        <span class="w-5 h-5 rounded-lg border-2 bg-green-100 border-green-400 ring-2 ring-blue-500 ring-offset-2"></span>
        <span class="text-blue-700 font-medium">Sélectionné: {{ selectedSiege.numero }}</span>
      </div>
    </div>

    <!-- Seat Map -->
    <Card class="p-4">
      <Loading v-if="isLoading" variant="skeleton" :overlay="false" class="h-64" />

      <div v-else>
        <SeatMap
          :seats="sieges"
          :selectedSeat="selectedSiege"
          :busLayout="busLayout"
          :showLegend="false"
          @select="handleSeatSelect"
          @deselect="handleSeatDeselect"
        />
      </div>
    </Card>

    <!-- Selected Seat Confirmation -->
    <div v-if="selectedSiege" class="space-y-4">
      <Card variant="outlined" class="p-4 bg-blue-50 border-blue-200">
        <div class="flex items-center justify-between">
          <div>
            <h3 class="font-semibold text-blue-900">Siège {{ selectedSiege.numero }} sélectionné</h3>
            <p class="text-sm text-blue-700 mt-1">
              Ce siège sera bloqué pour 10 minutes après confirmation
            </p>
          </div>
          <Button variant="ghost" size="sm" @click="handleSeatDeselect">
            Changer
          </Button>
        </div>
      </Card>

      <!-- Passenger Form Preview -->
      <Card class="p-4">
        <h3 class="font-semibold text-gray-900 mb-4">Informations passager</h3>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="space-y-2">
            <label class="text-sm text-gray-500">Nom / Prénom</label>
            <p class="font-medium text-gray-900">À saisir à l'étape suivante</p>
          </div>
          <div class="space-y-2">
            <label class="text-sm text-gray-500">CNI</label>
            <p class="font-medium text-gray-900">À saisir à l'étape suivante</p>
          </div>
          <div class="space-y-2">
            <label class="text-sm text-gray-500">Téléphone</label>
            <p class="font-medium text-gray-900">À saisir à l'étape suivante</p>
          </div>
          <div class="space-y-2">
            <label class="text-sm text-gray-500">Contact d'urgence</label>
            <p class="font-medium text-gray-900">À saisir à l'étape suivante</p>
          </div>
        </div>
      </Card>

      <!-- Price Summary -->
      <Card class="p-4 bg-gray-50">
        <div class="space-y-2">
          <div class="flex justify-between text-sm">
            <span class="text-gray-600">Tarif (Classique)</span>
            <span class="font-medium" v-if="trajetStore.searchResults.length">
              {{ formatPrice(trajetStore.searchResults.find(r => r.depart.id === departId)?.tarifClassique || 0) }}
            </span>
          </div>
          <div class="flex justify-between text-sm">
            <span class="text-gray-600">Frais de service</span>
            <span class="font-medium">500 FCFA</span>
          </div>
          <div class="border-t border-gray-200 pt-2 flex justify-between text-lg font-bold">
            <span>Total</span>
            <span v-if="trajetStore.searchResults.length">
              {{ formatPrice((trajetStore.searchResults.find(r => r.depart.id === departId)?.tarifClassique || 0) + 500) }}
            </span>
          </div>
        </div>
      </Card>

      <!-- Continue Button -->
      <div class="sticky bottom-0 pb-4 bg-white/95 backdrop-blur-sm">
        <Button
          variant="primary"
          size="lg"
          fullWidth
          @click="proceedToPayment"
          :disabled="!reservationStore.canProceedToPayment"
        >
          Continuer vers le paiement
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6" />
          </svg>
        </Button>
      </div>
    </div>

    <!-- No Seat Selected -->
    <div v-else class="text-center py-8">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
      </svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">Sélectionnez un siège</h3>
      <p class="mt-1 text-sm text-gray-500">Cliquez sur un siège disponible (vert) pour le réserver</p>
    </div>

    <!-- Error -->
    <div v-if="trajetStore.error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ trajetStore.error }}
    </div>
  </div>
</template>