<script setup lang="ts">
import { useControleurStore } from '~/stores/controleur'
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading, Modal, Input } from '~/components/ui'
import { useRouter, useRoute } from 'vue-router'

const controleurStore = useControleurStore()
const router = useRouter()
const route = useRoute()

const departId = computed(() => route.query.depart as string || 'dep_1')
const showManualInput = ref(false)
const manualQrCode = ref('')
const isScanning = ref(false)

const lastResult = computed(() => controleurStore.lastScanResult)
const offlineCount = computed(() => controleurStore.offlineQueue.length)

onMounted(async () => {
  await controleurStore.loadDepartForControle(departId.value)
})

async function handleScanResult(result: string) {
  if (!result) return
  await controleurStore.scanQRCode(result)
}

async function handleManualSubmit() {
  if (!manualQrCode.value.trim()) return
  await handleScanResult(manualQrCode.value)
  manualQrCode.value = ''
  showManualInput.value = false
}

async function clearResult() {
  controleurStore.clearScanResult()
}

function formatTime(dateStr: string): string {
  return new Date(dateStr).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Scanner QR Code</h1>
        <p class="text-gray-600 mt-1">Départ: {{ controleurStore.currentDepart?.id || 'Non chargé' }}</p>
      </div>
      <Badge :variant="offlineCount > 0 ? 'warning' : 'success'" :dot="true">
        {{ offlineCount > 0 ? `${offlineCount} hors ligne` : 'En ligne' }}
      </Badge>
    </div>

    <!-- Stats Cards -->
    <div class="grid grid-cols-3 gap-4">
      <Card class="p-4 text-center bg-green-50 border-green-100">
        <p class="text-3xl font-bold text-green-700">{{ controleurStore.embarquesCount }}</p>
        <p class="text-sm text-green-600">Embarqués</p>
      </Card>
      <Card class="p-4 text-center bg-yellow-50 border-yellow-100">
        <p class="text-3xl font-bold text-yellow-700">{{ controleurStore.horsLigneCount }}</p>
        <p class="text-sm text-yellow-600">Hors ligne</p>
      </Card>
      <Card class="p-4 text-center bg-blue-50 border-blue-100">
        <p class="text-3xl font-bold text-blue-700">{{ controleurStore.totalScans }}</p>
        <p class="text-sm text-blue-600">Total scans</p>
      </Card>
    </div>

    <!-- Camera Scanner Area -->
    <Card class="p-6">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Scanner</h2>

      <div class="aspect-video bg-gray-900 rounded-lg relative overflow-hidden">
        <!-- Camera feed would go here - using html5-qrcode or similar in real app -->
        <div class="absolute inset-0 flex items-center justify-center">
          <div class="text-center text-white">
            <svg class="mx-auto h-16 w-16 text-gray-400 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
            </svg>
            <p class="text-lg font-medium">Caméra non disponible en mode démo</p>
            <p class="text-sm text-gray-400 mt-1">Utilisez la saisie manuelle ci-dessous</p>
          </div>
        </div>

        <!-- Scanning frame overlay -->
        <div class="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div class="w-64 h-64 border-2 border-green-500 rounded-lg relative">
            <div class="absolute -top-2 -left-2 w-6 h-6 border-t-4 border-l-4 border-green-500" />
            <div class="absolute -top-2 -right-2 w-6 h-6 border-t-4 border-r-4 border-green-500" />
            <div class="absolute -bottom-2 -left-2 w-6 h-6 border-b-4 border-l-4 border-green-500" />
            <div class="absolute -bottom-2 -right-2 w-6 h-6 border-b-4 border-r-4 border-green-500" />
          </div>
        </div>

        <!-- Scanning indicator -->
        <div class="absolute bottom-4 left-1/2 transform -translate-x-1/2 flex items-center gap-2 bg-black/70 text-white px-4 py-2 rounded-full">
          <div class="w-2 h-2 bg-green-500 rounded-full animate-pulse" />
          <span class="text-sm">Prêt à scanner</span>
        </div>
      </div>

      <!-- Manual Input -->
      <div class="mt-6 p-4 bg-gray-50 rounded-lg">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-medium text-gray-900">Saisie manuelle</h3>
          <Button
            variant="ghost"
            size="sm"
            @click="showManualInput = !showManualInput"
          >
            {{ showManualInput ? 'Masquer' : 'Saisir manuellement' }}
          </Button>
        </div>

        <div v-show="showManualInput" class="space-y-3" @keydown.enter="handleManualSubmit">
          <Input
            v-model="manualQrCode"
            placeholder='{"billetId":"bil_123","departId":"dep_1","signature":"HMAC123"}'
            label="Contenu du QR Code (JSON)"
          />
          <Button variant="primary" @click="handleManualSubmit" :loading="controleurStore.isScanning" fullWidth>
            Valider le scan
          </Button>
        </div>
      </div>
    </Card>

    <!-- Last Scan Result -->
    <Card v-if="lastResult" :class="lastResult.success ? 'border-green-200 bg-green-50' : 'border-red-200 bg-red-50'">
      <div class="flex items-start gap-4">
        <div class="flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center"
          :class="lastResult.success ? 'bg-green-100' : 'bg-red-100'">
          <svg class="h-6 w-6" :class="lastResult.success ? 'text-green-600' : 'text-red-600'" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path v-if="lastResult.success" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </div>
        <div class="flex-1">
          <p class="font-medium" :class="lastResult.success ? 'text-green-900' : 'text-red-900'">
            {{ lastResult.success ? 'Embarquement validé' : 'Scan refusé' }}
          </p>
          <p class="text-sm" :class="lastResult.success ? 'text-green-700' : 'text-red-700'">
            {{ lastResult.message }}
          </p>
          <div v-if="lastResult.billet" class="mt-2 text-sm text-gray-700 space-y-1">
            <p><strong>Passager:</strong> {{ lastResult.billet.passager.prenom }} {{ lastResult.billet.passager.nom }}</p>
            <p><strong>Siège:</strong> {{ lastResult.billet.siegeNumero }}</p>
            <p><strong>CNI:</strong> {{ lastResult.billet.passager.cni }}</p>
          </div>
        </div>
        <Button variant="ghost" size="sm" @click="clearResult" :class="lastResult.success ? 'text-green-600' : 'text-red-600'">
          Fermer
        </Button>
      </div>
    </Card>

    <!-- Quick Actions -->
    <div class="grid grid-cols-2 gap-4">
      <Button variant="outline" @click="router.push('/controleur/scans')" fullWidth>
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4" />
        </svg>
        Voir les scans
      </Button>
      <Button
        v-if="controleurStore.canCloseManifeste"
        variant="primary"
        @click="router.push('/controleur/manifeste')"
        fullWidth
      >
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
        </svg>
        Clôturer manifeste
      </Button>
    </div>

    <!-- Error -->
    <div v-if="controleurStore.error" class="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700" role="alert">
      {{ controleurStore.error }}
    </div>
  </div>
</template>