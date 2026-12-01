<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useApi } from '~/composables/useApi'
import { useReservationStore } from '~/stores/reservation'
import type { Siege, Depart } from '~/utils/types'

const route = useRoute()
const router = useRouter()
const { get } = useApi()
const reservationStore = useReservationStore()

const departId = route.params.departId as string
const classe = (route.query.classe as 'VIP' | 'CLASSIQUE') || 'CLASSIQUE'

const depart = ref<Depart | null>(null)
const sieges = ref<Siege[]>([])
const loading = ref(true)
const error = ref<string | null>(null)
const selectedSiege = ref<Siege | null>(null)
const bloqueCountdown = ref<number | null>(null)

const siegesGrid = computed(() => {
  const rows = 5
  const cols = Math.ceil((depart.value?.placesTotal || 50) / rows)
  const grid: (Siege | null)[][] = []

  for (let r = 0; r < rows; r++) {
    const row: (Siege | null)[] = []
    for (let c = 0; c < cols; c++) {
      const numero = r * cols + c + 1
      const siege = sieges.value.find(s => s.numero === numero)
      row.push(siege || null)
    }
    grid.push(row)
  }
  return grid
})

const getSiegeClass = (siege: Siege | null) => {
  if (!siege) return 'siege-empty'
  if (siege.statut === 'OCCUPE') return 'siege-occupe'
  if (siege.statut === 'BLOQUE') return 'siege-bloque'
  return 'siege-libre'
}

async function loadDepart() {
  try {
    const data = await get<Depart>(`/departs/${departId}`, { useMock: true })
    depart.value = data
    reservationStore.setSelectedDepart(data)
  } catch (e: any) {
    error.value = e.error?.message || 'Erreur chargement départ'
  }
}

async function loadSieges() {
  try {
    const data = await get<Siege[]>(`/departs/${departId}/sieges`, {
      params: { classe },
      useMock: true,
    })
    sieges.value = data
    reservationStore.setSiegesDisponibles(data)
  } catch (e: any) {
    error.value = e.error?.message || 'Erreur chargement sièges'
  } finally {
    loading.value = false
  }
}

function selectSiege(siege: Siege) {
  if (siege.statut !== 'LIBRE') return
  const success = reservationStore.selectSiege(siege)
  if (success) {
    selectedSiege.value = siege
    startBlocageCountdown()
  }
}

function startBlocageCountdown() {
  const siege = selectedSiege.value
  if (!siege?.bloqueJusqua) return

  const update = () => {
    const remaining = Math.max(0, Math.ceil((new Date(siege.bloqueJusqua!).getTime() - Date.now()) / 1000))
    bloqueCountdown.value = remaining
    if (remaining === 0) {
      selectedSiege.value = null
      reservationStore.clearSiegeSelection()
    }
  }
  update()
  const interval = setInterval(update, 1000)
  onBeforeUnmount(() => clearInterval(interval))
}

async function proceedToPayment() {
  if (!selectedSiege.value) return
  router.push({
    name: 'reservation-paiement',
    params: { departId, siegeId: selectedSiege.value.id },
  })
}

watch(() => route.params.departId, () => {
  loading.value = true
  error.value = null
  selectedSiege.value = null
  reservationStore.clearSiegeSelection()
  loadDepart()
  loadSieges()
}, { immediate: true })

onMounted(() => {
  loadDepart()
  loadSieges()
})
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm border-b border-gray-100 sticky top-0 z-10">
      <div class="container-main">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-4">
            <NuxtLink to="/" class="text-2xl font-bold text-blue-600">VoyageCam</NuxtLink>
            <div class="hidden md:flex items-center gap-2 text-sm text-gray-600">
              <span>Étape 1/3 : Choix du siège</span>
            </div>
          </div>
          <NuxtLink to="/" class="btn-secondary">Annuler</NuxtLink>
        </div>
      </div>
    </header>

    <main class="container-main page-section">
      <div class="max-w-4xl mx-auto">
        <div v-if="loading" class="flex justify-center py-12">
          <div class="flex items-center gap-3">
            <svg class="animate-spin h-8 w-8 text-blue-600" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            <span class="text-gray-600">Chargement du plan de car...</span>
          </div>
        </div>

        <div v-else-if="error" class="text-center py-12">
          <svg class="mx-auto h-12 w-12 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"></path></svg>
          <h3 class="mt-2 text-lg font-medium text-gray-900">Erreur</h3>
          <p class="mt-1 text-gray-500">{{ error }}</p>
          <NuxtLink to="/" class="btn-primary mt-4 inline-block">Retour à la recherche</NuxtLink>
        </div>

        <div v-else class="space-y-6">
          <div class="card">
            <div class="card-header">
              <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                <div>
                  <h2 class="text-xl font-semibold text-gray-900">{{ depart?.ligne?.nom || 'Trajet' }}</h2>
                  <p class="text-sm text-gray-500 mt-1">
                    {{ depart?.gareDepart?.ville }} → {{ depart?.gareArrivee?.ville }}
                    • {{ new Date(depart?.dateDepart || '').toLocaleString('fr-FR', { weekday: 'long', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' }) }}
                    • Bus {{ depart?.bus?.immatriculation }} ({{ classe }})
                  </p>
                </div>
                <div class="flex items-center gap-4 text-sm">
                  <span class="badge-success">{{ sieges.filter(s => s.statut === 'LIBRE').length }} libres</span>
                  <span class="badge-danger">{{ sieges.filter(s => s.statut === 'OCCUPE').length }} occupés</span>
                  <span class="badge-warning">{{ sieges.filter(s => s.statut === 'BLOQUE').length }} bloqués</span>
                </div>
              </div>
            </div>

            <div class="card-body">
              <div class="mb-6">
                <h3 class="font-medium text-gray-900 mb-3">Plan du car ({{ classe }})</h3>
                <div class="overflow-x-auto">
                  <div class="flex justify-center">
                    <div class="grid gap-1.5" :style="{ gridTemplateColumns: `repeat(${siegesGrid[0]?.length || 10}, 40px)` }">
                      <template v-for="(row, r) in siegesGrid" :key="r">
                        <div v-for="(siege, c) in row" :key="c" class="relative">
                          <button
                            v-if="siege"
                            @click="selectSiege(siege)"
                            :disabled="siege.statut !== 'LIBRE'"
                            :class="[
                              'w-10 h-10 rounded-lg transition-all',
                              getSiegeClass(siege),
                              selectedSiege?.id === siege.id ? 'ring-2 ring-blue-500 scale-110' : ''
                            ]"
                            :title="`Siège ${siege.numero} - ${siege.statut}`"
                          >
                            <span class="text-xs font-medium">{{ siege.numero }}</span>
                          </button>
                          <div v-else class="w-10 h-10"></div>
                        </div>
                      </template>
                    </div>
                  </div>
                </div>

                <div class="flex flex-wrap gap-4 mt-4 text-sm">
                  <div class="flex items-center gap-2">
                    <div class="w-5 h-5 rounded border-2 border-gray-300 bg-gray-50"></div>
                    <span class="text-gray-600">Libre</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <div class="w-5 h-5 rounded bg-yellow-300"></div>
                    <span class="text-gray-600">Bloqué ({{ bloqueCountdown !== null ? bloqueCountdown + 's' : '--' }})</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <div class="w-5 h-5 rounded bg-red-300"></div>
                    <span class="text-gray-600">Occupé</span>
                  </div>
                  <div class="flex items-center gap-2">
                    <div class="w-5 h-5 rounded border-2 ring-2 ring-blue-500 bg-blue-50"></div>
                    <span class="text-gray-600">Sélectionné</span>
                  </div>
                </div>
              </div>

              <div v-if="selectedSiege" class="p-4 bg-blue-50 rounded-lg border border-blue-100">
                <div class="flex items-center justify-between">
                  <div>
                    <p class="font-medium text-gray-900">Siège {{ selectedSiege.numero }} sélectionné</p>
                    <p class="text-sm text-gray-600">
                      Bloqué pour <span class="font-medium">{{ bloqueCountdown !== null ? bloqueCountdown : '--' }}</span> secondes
                    </p>
                  </div>
                  <button
                    @click="proceedToPayment"
                    class="btn-primary"
                    :disabled="bloqueCountdown === 0"
                  >
                    Continuer vers le paiement
                  </button>
                </div>
              </div>

              <div v-else class="text-center py-4 text-gray-500">
                <p>Sélectionnez un siège libre pour continuer</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.siege-libre { @apply bg-gray-100 border border-gray-300 hover:bg-gray-200 text-gray-700; }
.siege-bloque { @apply bg-yellow-200 border border-yellow-400 text-yellow-800 cursor-not-allowed; }
.siege-occupe { @apply bg-red-200 border border-red-400 text-red-800 cursor-not-allowed; }
.siege-empty { @apply invisible; }
</style>