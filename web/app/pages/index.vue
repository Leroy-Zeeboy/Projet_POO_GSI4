<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useApi } from '~/composables/useApi'
import type { SearchDepartsParams, SearchDepartsResult, Gare } from '~/utils/types'

const router = useRouter()
const { get } = useApi()

const gares = ref<Gare[]>([])
const loadingGares = ref(false)
const searching = ref(false)
const results = ref<SearchDepartsResult[]>([])
const error = ref<string | null>(null)

const form = ref<SearchDepartsParams>({
  gareDepartId: '',
  gareArriveeId: '',
  dateDepart: new Date().toISOString().split('T')[0],
})

const garesArrivee = computed(() => {
  if (!form.value.gareDepartId) return gares.value
  return gares.value.filter(g => g.id !== form.value.gareDepartId)
})

const today = new Date().toISOString().split('T')[0]

async function loadGares() {
  loadingGares.value = true
  try {
    const data = await get<Gare[]>('/gares', { useMock: true })
    gares.value = data
  } catch (e) {
    console.error('Failed to load gares:', e)
  } finally {
    loadingGares.value = false
  }
}

async function searchDeparts() {
  error.value = null
  searching.value = true
  try {
    const data = await get<SearchDepartsResult[]>('/departs/search', {
      params: form.value,
      useMock: true,
    })
    results.value = data
  } catch (e: any) {
    error.value = e.error?.message || 'Erreur lors de la recherche'
  } finally {
    searching.value = false
  }
}

function selectDepart(depart: SearchDepartsResult) {
  router.push({
    name: 'reservation-siege',
    params: { departId: depart.depart.id },
    query: { classe: 'CLASSIQUE' },
  })
}

onMounted(() => {
  loadGares()
})
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm border-b border-gray-100">
      <div class="container-main">
        <div class="flex items-center justify-between h-16">
          <h1 class="text-2xl font-bold text-blue-600">VoyageCam</h1>
          <nav class="flex items-center gap-4">
            <NuxtLink to="/login" class="btn-outline">Connexion</NuxtLink>
            <NuxtLink to="/backoffice" class="btn-primary">Back-office</NuxtLink>
          </nav>
        </div>
      </div>
    </header>

    <main class="container-main page-section">
      <div class="max-w-3xl mx-auto">
        <div class="text-center mb-10">
          <h2 class="text-3xl font-bold text-gray-900">Trouvez votre trajet</h2>
          <p class="mt-2 text-gray-600">Réservez votre place en quelques clics</p>
        </div>

        <div class="card">
          <div class="card-body">
            <form @submit.prevent="searchDeparts" class="space-y-6">
              <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div>
                  <label for="gareDepart" class="label">Gare de départ</label>
                  <select
                    id="gareDepart"
                    v-model="form.gareDepartId"
                    :disabled="loadingGares"
                    class="input"
                    required
                  >
                    <option value="">Sélectionnez une gare</option>
                    <option v-for="gare in gares" :key="gare.id" :value="gare.id">
                      {{ gare.nom }} ({{ gare.ville }})
                    </option>
                  </select>
                </div>

                <div>
                  <label for="gareArrivee" class="label">Gare d'arrivée</label>
                  <select
                    id="gareArrivee"
                    v-model="form.gareArriveeId"
                    :disabled="loadingGares"
                    class="input"
                    required
                  >
                    <option value="">Sélectionnez une gare</option>
                    <option v-for="gare in garesArrivee" :key="gare.id" :value="gare.id">
                      {{ gare.nom }} ({{ gare.ville }})
                    </option>
                  </select>
                </div>

                <div>
                  <label for="dateDepart" class="label">Date de départ</label>
                  <input
                    id="dateDepart"
                    type="date"
                    v-model="form.dateDepart"
                    :min="today"
                    class="input"
                    required
                  />
                </div>
              </div>

              <div class="flex justify-end">
                <button
                  type="submit"
                  :disabled="searching || loadingGares || !form.gareDepartId || !form.gareArriveeId"
                  class="btn-primary px-8 py-3 text-lg"
                >
                  <span v-if="searching" class="flex items-center gap-2">
                    <svg class="animate-spin h-5 w-5" viewBox="0 0 24 24">
                      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"></circle>
                      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    Recherche...
                  </span>
                  <span v-else>Rechercher</span>
                </button>
              </div>
            </form>

            <div v-if="error" class="mt-6 p-4 bg-red-50 border border-red-200 rounded-lg text-red-700">
              {{ error }}
            </div>
          </div>
        </div>

        <div v-if="results.length > 0" class="mt-10">
          <h3 class="text-xl font-semibold text-gray-900 mb-4">
            {{ results.length }} trajet(s) trouvé(s)
          </h3>
          <div class="space-y-4">
            <div v-for="result in results" :key="result.depart.id" class="card">
              <div class="card-body">
                <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                  <div class="flex-1">
                    <div class="flex items-center gap-3 mb-2">
                      <span class="badge-info">{{ result.ligne.code }}</span>
                      <h4 class="text-lg font-semibold text-gray-900">{{ result.ligne.nom }}</h4>
                      <span class="badge-gray">{{ result.bus.classe }}</span>
                    </div>
                    <div class="flex flex-wrap gap-4 text-sm text-gray-600 mb-2">
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z"></path></svg>
                        {{ result.gareDepart.ville }} → {{ result.gareArrivee.ville }}
                      </span>
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                        Départ : {{ new Date(result.depart.dateDepart).toLocaleString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' }) }}
                      </span>
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path></svg>
                        {{ result.placesDisponibles }} place(s) dispo / {{ result.depart.placesTotal }}
                      </span>
                    </div>
                  </div>
                  <div class="flex flex-col md:items-end gap-2">
                    <div class="text-right">
                      <p class="text-2xl font-bold text-blue-600">{{ result.tarifClassique.toLocaleString() }} FCFA</p>
                      <p class="text-sm text-gray-500">Classe Classique</p>
                    </div>
                    <button
                      @click="selectDepart(result)"
                      :disabled="result.placesDisponibles === 0"
                      class="btn-primary w-full md:w-auto"
                    >
                      {{ result.placesDisponibles === 0 ? 'Complet' : 'Réserver' }}
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!searching && results.length === 0 && form.gareDepartId" class="mt-10 text-center">
          <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          <h3 class="mt-2 text-sm font-medium text-gray-900">Aucun trajet trouvé</h3>
          <p class="mt-1 text-sm text-gray-500">Essayez avec d'autres dates ou gares.</p>
        </div>
      </div>
    </main>

    <footer class="bg-white border-t border-gray-100 mt-16">
      <div class="container-main py-8 text-center text-sm text-gray-500">
        <p>VoyageCam - Billetterie Transport Interurbain Cameroun</p>
      </div>
    </footer>
  </div>
</template>