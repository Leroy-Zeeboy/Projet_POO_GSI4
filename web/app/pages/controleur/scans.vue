<script setup lang="ts">
import { useControleurStore } from '~/stores/controleur'
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading, Input, Modal } from '~/components/ui'
import { useRouter } from 'vue-router'

const controleurStore = useControleurStore()
const router = useRouter()

const showSyncModal = ref(false)
const filter = ref<'all' | 'online' | 'offline'>('all')

const filteredScans = computed(() => {
  switch (filter.value) {
    case 'online':
      return controleurStore.scansByStatus.embarques
    case 'offline':
      return controleurStore.scansByStatus.horsLigne
    default:
      return controleurStore.scans
  }
})

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', {
    weekday: 'short',
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

async function handleSync() {
  showSyncModal.value = true
}

async function confirmSync() {
  showSyncModal.value = false
  const result = await controleurStore.syncOfflineScans()
  alert(`${result.synced} scans synchronisés, ${result.failed} échecs`)
}

function getStatusBadge(statut: string) {
  // In this context, all scans are embarqués, but some are offline
  return { variant: 'success' as const, label: 'Embarqué', icon: '✅' }
}
</script>

<template>
  <div class="space-y-6 max-w-4xl mx-auto">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Liste des scans</h1>
        <p class="text-gray-600 mt-1">
          Départ: {{ controleurStore.currentDepart?.id || 'Non chargé' }}
          • {{ controleurStore.totalScans }} scan{{ controleurStore.totalScans > 1 ? 's' : '' }}
        </p>
      </div>
      <div class="flex items-center gap-3">
        <Badge :variant="controleurStore.offlineQueue.length > 0 ? 'warning' : 'success'" :dot="true" class="mr-2">
          {{ controleurStore.offlineQueue.length > 0 ? `${controleurStore.offlineQueue.length} en attente` : 'Tout synchronisé' }}
        </Badge>
        <Button
          v-if="controleurStore.offlineQueue.length > 0"
          variant="primary"
          @click="handleSync"
          :loading="controleurStore.isLoading"
        >
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
          </svg>
          Synchroniser
        </Button>
      </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-3 gap-4">
      <Card class="p-4 text-center">
        <p class="text-3xl font-bold text-green-700">{{ controleurStore.embarquesCount }}</p>
        <p class="text-sm text-green-600">En ligne</p>
      </Card>
      <Card class="p-4 text-center">
        <p class="text-3xl font-bold text-yellow-700">{{ controleurStore.horsLigneCount }}</p>
        <p class="text-sm text-yellow-600">Hors ligne</p>
      </Card>
      <Card class="p-4 text-center">
        <p class="text-3xl font-bold text-blue-700">{{ controleurStore.totalScans }}</p>
        <p class="text-sm text-blue-600">Total</p>
      </Card>
    </div>

    <!-- Filters -->
    <div class="flex flex-wrap gap-2" role="tablist">
      <button
        v-for="f in ['all', 'online', 'offline']"
        :key="f"
        :class="[
          'px-4 py-2 rounded-lg text-sm font-medium transition-colors',
          filter === f
            ? 'bg-blue-600 text-white'
            : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
        ]"
        @click="filter = f as any"
        role="tab"
        :aria-selected="filter === f"
      >
        {{ f === 'all' ? 'Tous' : f === 'online' ? 'En ligne' : 'Hors ligne' }}
        <span class="ml-2 px-2 py-0.5 text-xs bg-white/20 rounded-full"
          :class="filter === f ? 'bg-white/30' : 'bg-gray-200 text-gray-600'">
          {{ f === 'all' ? controleurStore.totalScans : f === 'online' ? controleurStore.embarquesCount : controleurStore.horsLigneCount }}
        </span>
      </button>
    </div>

    <!-- Scans List -->
    <div v-if="filteredScans.length > 0" class="space-y-3">
      <Card
        v-for="scan in filteredScans"
        :key="scan.id"
        class="p-4 hover:shadow-md transition-shadow"
        :class="scan.horsLigne ? 'border-l-4 border-yellow-400 bg-yellow-50' : ''"
      >
        <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <!-- Passenger Info -->
          <div class="flex items-center gap-4">
            <div class="p-2 bg-blue-100 rounded-lg">
              <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
            </div>
            <div>
              <p class="font-medium text-gray-900">
                {{ scan.contactUrgence.split(' - ')[0] || 'Passager' }}
              </p>
              <p class="text-sm text-gray-500">Siège {{ scan.siegeNumero }} • CNI: {{ scan.cni }}</p>
            </div>
          </div>

          <!-- Time & Status -->
          <div class="flex items-center gap-4 text-sm">
            <span class="text-gray-500">{{ formatDateTime(scan.scanneAt) }}</span>
            <Badge
              :variant="scan.horsLigne ? 'warning' : 'success'"
              :dot="true"
              size="sm"
            >
              {{ scan.horsLigne ? 'Hors ligne' : 'En ligne' }}
            </Badge>
          </div>
        </div>
      </Card>
    </div>

    <!-- Empty State -->
    <div v-else class="text-center py-12">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
      </svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">Aucun scan</h3>
      <p class="mt-1 text-sm text-gray-500">
        {{ filter === 'all' ? 'Commencez par scanner des billets' : filter === 'online' ? 'Aucun scan en ligne' : 'Aucun scan hors ligne' }}
      </p>
    </div>

    <!-- Sync Modal -->
    <Modal
      v-model="showSyncModal"
      title="Synchroniser les scans hors ligne"
      description="{{ controleurStore.offlineQueue.length }} scan(s) en attente de synchronisation"
      @close="showSyncModal = false"
    >
      <div class="space-y-3">
        <div v-for="scan in controleurStore.offlineQueue" :key="scan.id" class="p-3 bg-gray-50 rounded-lg text-sm">
          <p class="font-medium">Siège {{ scan.siegeNumero }} - {{ scan.cni }}</p>
          <p class="text-gray-500">{{ formatDateTime(scan.scanneAt) }}</p>
        </div>
      </div>

      <template #footer>
        <Button variant="secondary" @click="showSyncModal = false">Annuler</Button>
        <Button variant="primary" @click="confirmSync" :loading="controleurStore.isLoading">
          Synchroniser maintenant
        </Button>
      </template>
    </Modal>

    <!-- Error -->
    <div v-if="controleurStore.error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ controleurStore.error }}
    </div>
  </div>
</template>