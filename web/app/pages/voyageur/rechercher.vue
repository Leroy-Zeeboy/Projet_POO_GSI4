<script setup lang="ts">
import { useTrajetStore } from '~/stores/trajet'
import { useRouter } from 'vue-router'
import { onMounted, ref, computed } from 'vue'
import { Card, Input, Select, Button, Loading } from '~/components/ui'

const trajetStore = useTrajetStore()
const router = useRouter()

const searchForm = reactive({
  gareDepartId: '',
  gareArriveeId: '',
  dateDepart: new Date().toISOString().split('T')[0],
})

const selectedVilleDepart = ref('')
const selectedVilleArrivee = ref('')

const minDate = new Date().toISOString().split('T')[0]
const maxDate = new Date(Date.now() + 90 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]

const garesDepart = computed(() => selectedVilleDepart.value ? trajetStore.garesForVille(selectedVilleDepart.value) : [])
const garesArrivee = computed(() => selectedVilleArrivee.value ? trajetStore.garesForVille(selectedVilleArrivee.value) : [])

const villeDepartOptions = computed(() => trajetStore.villesDisponibles)
const villeArriveeOptions = computed(() =>
  trajetStore.villesDisponibles.filter(v => v !== selectedVilleDepart.value)
)

const gareDepartOptions = computed(() => garesDepart.value.map(g => ({ value: g.id, label: g.nom })))
const gareArriveeOptions = computed(() => garesArrivee.value.map(g => ({ value: g.id, label: g.nom })))

const isFormValid = computed(() =>
  searchForm.gareDepartId && searchForm.gareArriveeId && searchForm.dateDepart
)

async function handleSearch() {
  if (!isFormValid.value) return

  await trajetStore.searchDeparts(searchForm as any, true)

  if (trajetStore.hasResults && trajetStore.searchResults.length === 1) {
    // Auto-select if only one result
    const depart = trajetStore.searchResults[0].depart
    await trajetStore.loadSiegesForDepart(depart.id, true)
    router.push(`/voyageur/siege/${depart.id}`)
  }
}

async function selectDepart(departId: string) {
  await trajetStore.loadSiegesForDepart(departId, true)
  router.push(`/voyageur/siege/${departId}`)
}

onMounted(async () => {
  await trajetStore.loadGares(true)
})

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', {
    weekday: 'short',
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDuration(minutes: number): string {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return m > 0 ? `${h}h${m.toString().padStart(2, '0')}` : `${h}h`
}
</script>

<template>
  <div class="space-y-6">
    <!-- Page Header -->
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Rechercher un trajet</h1>
      <p class="mt-1 text-gray-600">Trouvez votre voyage idéal en quelques clics</p>
    </div>

    <!-- Search Form -->
    <Card class="p-6">
      <form @submit.prevent="handleSearch" class="space-y-6">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <!-- Ville de départ -->
          <div>
            <Select
              v-model="selectedVilleDepart"
              :options="villeDepartOptions.map(v => ({ value: v, label: v }))"
              placeholder="Ville de départ"
              label="Départ"
              required
            />
          </div>

          <!-- Ville d'arrivée -->
          <div>
            <Select
              v-model="selectedVilleArrivee"
              :options="villeArriveeOptions.map(v => ({ value: v, label: v }))"
              placeholder="Ville d'arrivée"
              label="Arrivée"
              required
            />
          </div>

          <!-- Date -->
          <div>
            <Input
              v-model="searchForm.dateDepart"
              type="date"
              :min="minDate"
              :max="maxDate"
              label="Date de départ"
              required
            />
          </div>
        </div>

        <div v-if="selectedVilleDepart && selectedVilleArrivee" class="grid grid-cols-1 md:grid-cols-2 gap-6 pt-4 border-t border-gray-100">
          <!-- Gare de départ -->
          <div>
            <Select
              v-model="searchForm.gareDepartId"
              :options="gareDepartOptions"
              placeholder="Sélectionnez la gare"
              label="Gare de départ"
              required
            />
          </div>

          <!-- Gare d'arrivée -->
          <div>
            <Select
              v-model="searchForm.gareArriveeId"
              :options="gareArriveeOptions"
              placeholder="Sélectionnez la gare"
              label="Gare d'arrivée"
              required
            />
          </div>
        </div>

        <div class="flex justify-end pt-4 border-t border-gray-100">
          <Button
            type="submit"
            variant="primary"
            size="lg"
            :disabled="!isFormValid || trajetStore.isLoading"
            :loading="trajetStore.isLoading"
            fullWidth
          >
            <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
            Rechercher
          </Button>
        </div>
      </form>
    </Card>

    <!-- Results -->
    <div v-if="trajetStore.hasResults" class="space-y-4">
      <h2 class="text-lg font-semibold text-gray-900">
        {{ trajetStore.searchResults.length }} trajet{{ trajetStore.searchResults.length > 1 ? 's' : '' }} trouvé{{ trajetStore.searchResults.length > 1 ? 's' : '' }}
      </h2>

      <Loading v-if="trajetStore.isLoading" variant="skeleton" :overlay="false" />

      <div v-else class="space-y-4">
        <Card
          v-for="result in trajetStore.searchResults"
          :key="result.depart.id"
          class="p-4 hover:shadow-md transition-shadow cursor-pointer"
          @click="selectDepart(result.depart.id)"
        >
          <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <!-- Route Info -->
            <div class="flex items-center gap-4">
              <div class="p-3 bg-blue-100 rounded-lg">
                <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                </svg>
              </div>
              <div>
                <h3 class="font-semibold text-gray-900">{{ result.ligne.nom }}</h3>
                <p class="text-sm text-gray-500">
                  {{ result.gareDepart.nom }} → {{ result.gareArrivee.nom }}
                </p>
              </div>
            </div>

            <!-- Time Info -->
            <div class="flex items-center gap-6 text-center md:text-left">
              <div>
                <p class="text-sm text-gray-500">Départ</p>
                <p class="font-semibold text-gray-900">{{ formatDateTime(result.depart.dateDepart) }}</p>
              </div>
              <div class="flex items-center gap-2 text-gray-400">
                <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 4-5 4-5s4 3 4 5c0 1-.5 2.5-1 3.5a8 8 0 01-4.343 5.343z" />
                </svg>
                <span class="font-medium">{{ formatDuration(result.ligne.dureeEstimeeMinutes) }}</span>
              </div>
              <div>
                <p class="text-sm text-gray-500">Arrivée</p>
                <p class="font-semibold text-gray-900">
                  {{ new Date(new Date(result.depart.dateDepart).getTime() + result.ligne.dureeEstimeeMinutes * 60000).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }) }}
                </p>
              </div>
            </div>

            <!-- Price & Availability -->
            <div class="flex items-center gap-4 text-right md:text-right">
              <div class="text-sm text-gray-500">
                <span class="font-medium text-gray-900">{{ result.placesDisponibles }}</span> / {{ result.depart.placesTotal }} places
              </div>
              <div class="text-right">
                <p class="text-2xl font-bold text-blue-600">
                  {{ formatPrice(result.tarifClassique) }}
                </p>
                <p class="text-xs text-gray-500">Classe Classique</p>
              </div>
            </div>
          </div>

          <!-- Bus Info -->
          <div class="mt-4 pt-4 border-t border-gray-100 flex flex-wrap items-center gap-4 text-sm text-gray-600">
            <span class="flex items-center gap-1">
              <svg class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m-4 0v-6a2 2 0 012-2h2a2 2 0 012 2v6" />
              </svg>
              {{ result.bus.immatriculation }}
            </span>
            <span class="flex items-center gap-1">
              <span class="px-2 py-0.5 text-xs font-medium rounded-full"
                :class="result.bus.classe === 'VIP' ? 'bg-purple-100 text-purple-800' : 'bg-gray-100 text-gray-800'">
                {{ result.bus.classe }}
              </span>
            </span>
            <span v-if="result.bus.classe === 'VIP'" class="text-green-600 font-medium">
              VIP: {{ formatPrice(result.tarifVip) }}
            </span>
            <span class="text-orange-600 font-medium">
              Enfant: {{ formatPrice(result.tarifEnfant) }}
            </span>
          </div>
        </Card>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else-if="!trajetStore.isLoading && searchForm.gareDepartId" class="text-center py-12">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m-4 0v-6a2 2 0 012-2h2a2 2 0 012 2v6" />
      </svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">Aucun trajet trouvé</h3>
      <p class="mt-1 text-sm text-gray-500">Essayez de modifier vos critères de recherche</p>
    </div>
  </div>
</template>