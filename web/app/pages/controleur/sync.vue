<script setup lang="ts">
import { useControleurStore } from '~/stores/controleur'
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading, Modal } from '~/components/ui'

const controleurStore = useControleurStore()

const showDetails = ref(false)
const lastSyncResult = ref<{ synced: number; failed: number } | null>(null)

onMounted(() => {
  // Load depart if not already loaded
  if (!controleurStore.currentDepart) {
    controleurStore.loadDepartForControle('dep_1')
  }
})

async function performSync() {
  const result = await controleurStore.syncOfflineScans()
  lastSyncResult.value = result
  showDetails.value = true
}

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
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Header -->
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Synchronisation</h1>
      <p class="text-gray-600 mt-1">Gérez la synchronisation des scans effectués hors ligne</p>
    </div>

    <!-- Status Overview -->
    <div class="grid grid-cols-2 gap-4">
      <Card class="p-6 text-center"
        :class="controleurStore.offlineQueue.length > 0 ? 'border-yellow-200 bg-yellow-50' : 'border-green-200 bg-green-50'">
        <div class="flex items-center justify-center gap-3 mb-2">
          <div
            :class="[
              'w-12 h-12 rounded-full flex items-center justify-center text-2xl',
              controleurStore.offlineQueue.length > 0 ? 'bg-yellow-100' : 'bg-green-100'
            ]"
          >
            {{ controleurStore.offlineQueue.length > 0 ? '⏳' : '✅' }}
          </div>
        </div>
        <h2 class="text-xl font-bold"
          :class="controleurStore.offlineQueue.length > 0 ? 'text-yellow-700' : 'text-green-700'">
          {{ controleurStore.offlineQueue.length > 0 ? 'En attente' : 'Tout synchronisé' }}
        </h2>
        <p class="text-sm mt-1"
          :class="controleurStore.offlineQueue.length > 0 ? 'text-yellow-600' : 'text-green-600'">
          {{ controleurStore.offlineQueue.length }} scan{{ controleurStore.offlineQueue.length > 1 ? 's' : '' }} en attente
        </p>
      </Card>

      <Card class="p-6 text-center">
        <div class="flex items-center justify-center gap-3 mb-2">
          <div class="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center text-2xl">
            🔄
          </div>
        </div>
        <h2 class="text-xl font-bold text-blue-700">Dernière sync</h2>
        <p class="text-sm text-blue-600 mt-1">
          {{ lastSyncResult
            ? `${lastSyncResult.synced} envoyés, ${lastSyncResult.failed} échecs`
            : 'Jamais synchronisé' }}
        </p>
      </Card>
    </div>

    <!-- Pending Scans Details -->
    <Card v-if="controleurStore.offlineQueue.length > 0" class="p-4">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Scans en attente</h2>
        <Badge variant="warning" :dot="true">
          {{ controleurStore.offlineQueue.length }} en attente
        </Badge>
      </div>

      <div class="space-y-2 max-h-64 overflow-y-auto">
        <div
          v-for="scan in controleurStore.offlineQueue"
          :key="scan.id"
          class="p-3 bg-gray-50 rounded-lg border border-gray-200"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-3">
              <div class="p-2 bg-yellow-100 rounded-lg">
                <svg class="h-5 w-5 text-yellow-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>
              <div>
                <p class="font-medium text-gray-900">Siège {{ scan.siegeNumero }}</p>
                <p class="text-sm text-gray-500">CNI: {{ scan.cni }}</p>
              </div>
            </div>
            <span class="text-sm text-gray-500">{{ formatDateTime(scan.scanneAt) }}</span>
          </div>
        </div>
      </div>

      <div class="mt-4 flex justify-end">
        <Button
          variant="primary"
          size="lg"
          @click="performSync"
          :loading="controleurStore.isLoading"
        >
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
          </svg>
          Synchroniser maintenant
        </Button>
      </div>
    </Card>

    <!-- Already Synced -->
    <Card v-else class="p-8 text-center">
      <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
        <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
        </svg>
      </div>
      <h2 class="text-xl font-bold text-green-700">Tout est synchronisé</h2>
      <p class="text-green-600 mt-2">Aucun scan en attente de synchronisation</p>
    </Card>

    <!-- Last Sync Result -->
    <Card v-if="showDetails && lastSyncResult" class="p-4 bg-blue-50 border-blue-200">
      <h3 class="font-semibold text-blue-900 mb-3">Résultat de la dernière synchronisation</h3>
      <div class="grid grid-cols-2 gap-4 text-center">
        <div class="p-3 bg-white rounded-lg">
          <p class="text-2xl font-bold text-green-600">{{ lastSyncResult.synced }}</p>
          <p class="text-sm text-green-700">Synchronisés</p>
        </div>
        <div class="p-3 bg-white rounded-lg">
          <p class="text-2xl font-bold"
            :class="lastSyncResult.failed > 0 ? 'text-red-600' : 'text-gray-400'">
            {{ lastSyncResult.failed }}
          </p>
          <p class="text-sm"
            :class="lastSyncResult.failed > 0 ? 'text-red-700' : 'text-gray-500'">
            Échecs
          </p>
        </div>
      </div>
      <Button variant="ghost" size="sm" class="mt-4" @click="showDetails = false">
        Masquer les détails
      </Button>
    </Card>

    <!-- Info -->
    <Card variant="outlined" class="p-4 bg-gray-50">
      <h3 class="font-medium text-gray-900 mb-2">Comment ça marche</h3>
      <ul class="text-sm text-gray-600 space-y-1">
        <li>• Les scans sont stockés localement quand il n'y a pas de connexion</li>
        <li>• La synchronisation envoie les scans au serveur quand la connexion revient</li>
        <li>• En cas d'échec, les scans restent dans la file d'attente</li>
        <li>• Le manifeste ne peut être clôturé qu'après synchronisation complète</li>
      </ul>
    </Card>

    <!-- Error -->
    <div v-if="controleurStore.error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ controleurStore.error }}
    </div>
  </div>
</template>