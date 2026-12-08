<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Card, Button, Badge, Loading } from '~/components/ui'

const isSharing = ref(false)
const intervalId = ref(null)
const position = ref({
  latitude: 4.0511,
  longitude: 9.7679,
  vitesse: 0,
  cap: 0,
  precision: 5,
  derniereMaj: null,
})
const eta = ref({ heureEstimee: '11:45', confiance: 92 })

const mockPositions = [
  { lat: 3.8667, lng: 11.5167, label: 'Yaoundé' },
  { lat: 4.0511, lng: 9.7679, label: 'Douala' },
]
let currentPosIndex = 0

function startSharing() {
  isSharing.value = true
  updatePosition()
  intervalId.value = setInterval(updatePosition, 30000)
}

function stopSharing() {
  isSharing.value = false
  if (intervalId.value) clearInterval(intervalId.value)
}

function updatePosition() {
  // Simulate movement
  position.value.latitude += (Math.random() - 0.5) * 0.01
  position.value.longitude += (Math.random() - 0.5) * 0.01
  position.value.vitesse = Math.floor(Math.random() * 30) + 60
  position.value.cap = Math.floor(Math.random() * 360)
  position.value.precision = Math.floor(Math.random() * 5) + 3
  position.value.derniereMaj = new Date().toISOString()
}

function formatCoords(lat: number, lng: number): string {
  return `${lat.toFixed(6)}, ${lng.toFixed(6)}`
}

onUnmounted(() => {
  if (intervalId.value) clearInterval(intervalId.value)
})
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Partage de position</h1>
      <p class="text-gray-600 mt-1">Suivi GPS temps réel pour le contrôle et l'ETA</p>
    </div>

    <!-- Status Card -->
    <Card class="p-6" :class="isSharing ? 'border-green-200 bg-green-50' : 'border-gray-200'">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold">Statut du partage</h2>
        <Badge :variant="isSharing ? 'success' : 'gray'" :dot="isSharing">
          {{ isSharing ? 'Actif' : 'Inactif' }}
        </Badge>
      </div>

      <div class="grid grid-cols-2 gap-4 mb-4">
        <div>
          <p class="text-sm text-gray-500">Latitude</p>
          <p class="font-mono font-medium">{{ position.latitude.toFixed(6) }}</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Longitude</p>
          <p class="font-mono font-medium">{{ position.longitude.toFixed(6) }}</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Vitesse</p>
          <p class="font-medium text-lg">{{ position.vitesse }} km/h</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Cap</p>
          <p class="font-medium">{{ position.cap }}°</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Précision GPS</p>
          <p class="font-medium">{{ position.precision }} m</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">Dernière MAJ</p>
          <p class="font-medium">{{ position.derniereMaj ? new Date(position.derniereMaj).toLocaleTimeString('fr-FR') : 'Jamais' }}</p>
        </div>
      </div>

      <div class="flex gap-3">
        <Button v-if="!isSharing" variant="primary" @click="startSharing" fullWidth>
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 4-5 4-5s4 3 4 5c0 1-.5 2.5-1 3.5a8 8 0 01-4.343 5.343z" /></svg>
          Démarrer le partage
        </Button>
        <Button v-else variant="danger" @click="stopSharing" fullWidth>
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
          Arrêter le partage
        </Button>
      </div>
    </Card>

    <!-- Map Placeholder -->
    <Card class="p-6">
      <h2 class="text-lg font-semibold mb-4">Carte</h2>
      <div class="aspect-video bg-gray-100 rounded-lg relative overflow-hidden">
        <div class="absolute inset-0 flex items-center justify-center text-gray-400">
          <p>Carte interactive (Leaflet/Mapbox)</p>
        </div>
        <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2">
          <div class="w-8 h-8 bg-purple-600 rounded-full flex items-center justify-center text-white text-xs font-bold shadow-lg animate-pulse">🚌</div>
        </div>
      </div>
      <p class="text-sm text-gray-500 mt-2 text-center">Position: {{ formatCoords(position.latitude, position.longitude) }}</p>
    </Card>

    <!-- ETA -->
    <Card class="p-4 bg-blue-50 border-blue-200">
      <h2 class="text-lg font-semibold text-blue-900 mb-2">ETA (Heure d'arrivée estimée)</h2>
      <div class="grid grid-cols-3 gap-4 text-center">
        <div>
          <p class="text-sm text-blue-600">Arrivée estimée</p>
          <p class="text-2xl font-bold text-blue-800">{{ eta.heureEstimee }}</p>
        </div>
        <div>
          <p class="text-sm text-blue-600">Confiance</p>
          <p class="text-2xl font-bold text-blue-800">{{ eta.confiance }}%</p>
        </div>
        <div>
          <p class="text-sm text-blue-600">Distance restante</p>
          <p class="text-2xl font-bold text-blue-800">~45 km</p>
        </div>
      </div>
    </Card>

    <!-- Info -->
    <Card variant="outlined" class="p-4">
      <h3 class="font-medium mb-2">Informations</h3>
      <ul class="text-sm text-gray-600 space-y-1">
        <li>• Position envoyée au serveur toutes les 30 secondes</li>
        <li>• Visible par le contrôleur et l'agence en temps réel</li>
        <li>• ETA recalculé automatiquement selon la position et le trafic</li>
        <li>• Arrêt automatique du partage à la fin du trajet</li>
      </ul>
    </Card>
  </div>
</template>