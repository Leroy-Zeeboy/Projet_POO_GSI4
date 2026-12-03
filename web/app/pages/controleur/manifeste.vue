<script setup lang="ts">
import { useControleurStore } from '~/stores/controleur'
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading, Modal } from '~/components/ui'
import { useRouter } from 'vue-router'

const controleurStore = useControleurStore()
const router = useRouter()

const showCloseModal = ref(false)
const isClosing = ref(false)

onMounted(async () => {
  if (!controleurStore.currentDepart) {
    await controleurStore.loadDepartForControle('dep_1')
  }
})

async function handleCloseManifeste() {
  isClosing.value = true
  try {
    const success = await controleurStore.closeManifeste()
    if (success) {
      showCloseModal.value = false
      alert('Manifeste clôturé avec succès')
    } else {
      alert('Erreur lors de la clôture')
    }
  } finally {
    isClosing.value = false
  }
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

function formatTime(dateStr: string): string {
  return new Date(dateStr).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })
}

const passagers = computed(() => controleurStore.manifeste?.passagers || [])
const embarquesCount = computed(() => passagers.value.filter(p => !p.horsLigne).length)
const horsLigneCount = computed(() => passagers.value.filter(p => p.horsLigne).length)
</script>

<template>
  <div class="space-y-6 max-w-4xl mx-auto">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Manifeste de départ</h1>
        <p class="text-gray-600 mt-1">
          {{ controleurStore.currentDepart?.id || 'Non chargé' }}
        </p>
      </div>
      <div class="flex items-center gap-3">
        <Badge
          v-if="controleurStore.manifeste"
          :variant="controleurStore.manifeste.clos ? 'gray' : 'success'"
          :dot="true"
        >
          {{ controleurStore.manifeste.clos ? 'Clôturé' : 'Ouvert' }}
        </Badge>
        <Button
          v-if="controleurStore.manifeste && !controleurStore.manifeste.clos && controleurStore.canCloseManifeste"
          variant="primary"
          @click="showCloseModal.value = true"
          :loading="isClosing"
        >
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
          </svg>
          Clôturer
        </Button>
      </div>
    </div>

    <!-- Depart Info -->
    <Card class="p-4">
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div>
          <p class="text-sm text-gray-500">Ligne</p>
          <p class="font-medium" v-if="controleurStore.currentDepart">
            {{ controleurStore.searchResults.find(r => r.depart.id === controleurStore.currentDepart?.id)?.ligne.nom || 'N/A' }}
          </p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Départ prévu</p>
          <p class="font-medium" v-if="controleurStore.currentDepart">
            {{ formatDateTime(controleurStore.currentDepart.dateDepart) }}
          </p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Bus</p>
          <p class="font-medium" v-if="controleurStore.currentDepart">
            {{ controleurStore.searchResults.find(r => r.depart.id === controleurStore.currentDepart?.id)?.bus.immatriculation || 'N/A' }}
          </p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Statut</p>
          <p class="font-medium" v-if="controleurStore.currentDepart">
            <Badge :variant="controleurStore.currentDepart.statut === 'EN_COURS' ? 'success' : 'info'">
              {{ controleurStore.currentDepart.statut }}
            </Badge>
          </p>
        </div>
      </div>
    </Card>

    <!-- Stats -->
    <div class="grid grid-cols-3 gap-4">
      <Card class="p-4 text-center bg-green-50 border-green-100">
        <p class="text-3xl font-bold text-green-700">{{ embarquesCount }}</p>
        <p class="text-sm text-green-600">Embarqués (en ligne)</p>
      </Card>
      <Card class="p-4 text-center bg-yellow-50 border-yellow-100">
        <p class="text-3xl font-bold text-yellow-700">{{ horsLigneCount }}</p>
        <p class="text-sm text-yellow-600">Hors ligne</p>
      </Card>
      <Card class="p-4 text-center bg-blue-50 border-blue-100">
        <p class="text-3xl font-bold text-blue-700">{{ passagers.value.length }}</p>
        <p class="text-sm text-blue-600">Total passagers</p>
      </Card>
    </div>

    <!-- Sync Warning -->
    <Card v-if="controleurStore.offlineQueue.length > 0 && !controleurStore.manifeste?.clos"
      class="p-4 bg-yellow-50 border-yellow-200 border-l-4 border-yellow-500"
    >
      <div class="flex items-start gap-3">
        <svg class="h-5 w-5 text-yellow-600 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
        </svg>
        <div>
          <h3 class="font-medium text-yellow-900">Synchronisation requise</h3>
          <p class="text-sm text-yellow-800 mt-1">
            {{ controleurStore.offlineQueue.length }} scan(s) hors ligne en attente.
            Le manifeste ne peut être clôturé qu'après synchronisation complète.
          </p>
          <Button variant="outline" size="sm" class="mt-2" @click="router.push('/controleur/sync')">
            Aller à la synchronisation
          </Button>
        </div>
      </div>
    </Card>

    <!-- Passagers List -->
    <Card class="p-4">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Liste des passagers</h2>
        <div class="flex items-center gap-2 text-sm text-gray-500">
          <span>{{ passagers.value.length }} passager{{ passagers.value.length > 1 ? 's' : '' }}</span>
        </div>
      </div>

      <div v-if="passagers.value.length > 0" class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Siège</th>
              <th class="pb-2 px-3">Passager</th>
              <th class="pb-2 px-3">CNI</th>
              <th class="pb-2 px-3">Contact urgence</th>
              <th class="pb-2 px-3">Heure scan</th>
              <th class="pb-2 px-3">Statut</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr
              v-for="p in passagers"
              :key="p.id"
              :class="p.horsLigne ? 'bg-yellow-50' : ''"
            >
              <td class="py-3 px-3 font-medium text-gray-900">{{ p.siegeNumero }}</td>
              <td class="py-3 px-3">
                <p class="font-medium">{{ p.contactUrgence.split(' - ')[0] || 'Passager' }}</p>
              </td>
              <td class="py-3 px-3 text-gray-600">{{ p.cni }}</td>
              <td class="py-3 px-3 text-gray-600">{{ p.contactUrgence.split(' - ')[1] || '-' }}</td>
              <td class="py-3 px-3 text-gray-600">{{ formatTime(p.scanneAt) }}</td>
              <td class="py-3 px-3">
                <Badge
                  :variant="p.horsLigne ? 'warning' : 'success'"
                  :dot="true"
                  size="sm"
                >
                  {{ p.horsLigne ? 'Hors ligne' : 'En ligne' }}
                </Badge>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-else class="text-center py-8">
        <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
        </svg>
        <h3 class="mt-2 text-sm font-medium text-gray-900">Aucun passager</h3>
        <p class="mt-1 text-sm text-gray-500">Commencez par scanner les QR codes</p>
      </div>
    </Card>

    <!-- Hash Info -->
    <Card v-if="controleurStore.manifeste" variant="outlined" class="p-4 bg-gray-50">
      <h3 class="font-medium text-gray-900 mb-2">Intégrité du manifeste</h3>
      <div class="space-y-2 text-sm">
        <div class="flex justify-between">
          <span class="text-gray-500">Hash actuel</span>
          <code class="font-mono text-gray-900">{{ controleurStore.manifeste.hashActuel }}</code>
        </div>
        <div class="flex justify-between" v-if="controleurStore.manifeste.hashPrecedent">
          <span class="text-gray-500">Hash précédent</span>
          <code class="font-mono text-gray-900">{{ controleurStore.manifeste.hashPrecedent }}</code>
        </div>
        <div class="flex justify-between" v-if="controleurStore.manifeste.dateCloture">
          <span class="text-gray-500">Date de clôture</span>
          <span class="font-medium">{{ formatDateTime(controleurStore.manifeste.dateCloture) }}</span>
        </div>
      </div>
    </Card>

    <!-- Close Modal -->
    <Modal
      v-model="showCloseModal"
      title="Clôturer le manifeste"
      description="Cette action est irréversible. Tous les scans doivent être synchronisés avant la clôture."
      @close="showCloseModal = false"
    >
      <div class="space-y-3">
        <div class="p-3 bg-gray-50 rounded-lg">
          <p class="text-sm font-medium text-gray-900">Vérifications :</p>
          <ul class="mt-2 text-sm text-gray-600 space-y-1">
            <li class="flex items-center gap-2">
              <svg :class="controleurStore.offlineQueue.length === 0 ? 'text-green-500' : 'text-red-500'" class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path :class="controleurStore.offlineQueue.length === 0 ? 'stroke-green-500' : 'stroke-red-500'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              Tous les scans synchronisés ({{ controleurStore.offlineQueue.length === 0 ? 'OK' : `${controleurStore.offlineQueue.length} en attente` }})
            </li>
            <li class="flex items-center gap-2">
              <svg class="h-4 w-4 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              Au moins un passager embarqué ({{ embarquesCount + horsLigneCount }})
            </li>
            <li class="flex items-center gap-2">
              <svg class="h-4 w-4 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              Manifeste non encore clôturé
            </li>
          </ul>
        </div>
      </div>

      <template #footer>
        <Button variant="secondary" @click="showCloseModal = false" :disabled="isClosing">
          Annuler
        </Button>
        <Button
          variant="primary"
          @click="handleCloseManifeste"
          :disabled="isClosing || controleurStore.offlineQueue.length > 0 || !controleurStore.canCloseManifeste"
          :loading="isClosing"
        >
          Confirmer la clôture
        </Button>
      </template>
    </Modal>

    <!-- Error -->
    <div v-if="controleurStore.error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ controleurStore.error }}
    </div>
  </div>
</template>