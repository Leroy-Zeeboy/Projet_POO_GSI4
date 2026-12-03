<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading, Input } from '~/components/ui'
import { useRouter } from 'vue-router'

const router = useRouter()

const searchDepartId = ref('')
const selectedDepart = ref(null)

const departs = ref([
  {
    id: 'dep_1',
    dateDepart: '2024-01-20T08:00:00Z',
    ligne: { nom: 'Yaoundé - Douala', gareDepart: { nom: 'Gare Yaoundé Central' }, gareArrivee: { nom: 'Gare Douala Central' } },
    bus: { immatriculation: 'LT-123-AB' },
    statut: 'EN_COURS',
  },
  {
    id: 'dep_2',
    dateDepart: '2024-01-20T14:00:00Z',
    ligne: { nom: 'Douala - Bamenda', gareDepart: { nom: 'Gare Douala Central' }, gareArrivee: { nom: 'Gare Bamenda' } },
    bus: { immatriculation: 'LT-456-CD' },
    statut: 'PLANIFIE',
  },
])

const mockPosition = ref({
  latitude: 4.5,
  longitude: 10.5,
  vitesse: 85,
  cap: 45,
  timestamp: new Date().toISOString(),
})

const mockEta = ref({
  heureEstimeeArrivee: '2024-01-20T11:45:00Z',
  confiance: 92,
  derniereMaj: new Date().toISOString(),
})

const mockStops = ref([
  { nom: 'Gare Yaoundé Central', heurePrevue: '08:00', heureReelle: '08:02', statut: 'DEPART' as const },
  { nom: 'Arrêt Edea', heurePrevue: '09:15', heureReelle: '09:20', statut: 'PASSÉ' as const },
  { nom: 'Arrêt Nkongsamba', heurePrevue: '10:30', heureReelle: null, statut: 'À VENIR' as const },
  { nom: 'Gare Douala Central', heurePrevue: '11:45', heureReelle: null, statut: 'À VENIR' as const },
])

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

function getStatutConfig(statut: string) {
  const configs: Record<string, { variant: 'success' | 'info' | 'warning' | 'danger' | 'gray', label: string, icon: string }> = {
    PLANIFIE: { variant: 'info', label: 'Planifié', icon: '📅' },
    EN_COURS: { variant: 'success', label: 'En cours', icon: '🚌' },
    TERMINE: { variant: 'gray', label: 'Terminé', icon: '✅' },
    ANNULE: { variant: 'danger', label: 'Annulé', icon: '❌' },
  }
  return configs[statut] || { variant: 'gray', label: statut, icon: '❓' }
}
</script>

<template>
  <div class="space-y-6 max-w-3xl mx-auto">
    <!-- Header -->
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Suivi de bus en temps réel</h1>
      <p class="text-gray-600 mt-1">Suivez la position et l'heure d'arrivée estimée de votre bus</p>
    </div>

    <!-- Search / Select Depart -->
    <Card class="p-6" v-if="!selectedDepart">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Sélectionnez un départ</h2>

      <div class="space-y-3">
        <Input
          v-model="searchDepartId"
          type="search"
          placeholder="Rechercher par ID de départ ou sélectionnez ci-dessous"
          label="Recherche"
        />

        <div class="space-y-2">
          <div
            v-for="depart in departs"
            :key="depart.id"
            class="p-4 border border-gray-200 rounded-lg hover:bg-gray-50 cursor-pointer transition-colors"
            @click="selectedDepart = depart"
          >
            <div class="flex items-center justify-between">
              <div>
                <p class="font-medium text-gray-900">{{ depart.ligne.nom }}</p>
                <p class="text-sm text-gray-500">
                  {{ depart.ligne.gareDepart.nom }} → {{ depart.ligne.gareArrivee.nom }}
                </p>
                <p class="text-sm text-gray-500">{{ formatDateTime(depart.dateDepart) }} • Bus {{ depart.bus.immatriculation }}</p>
              </div>
              <Badge :variant="getStatutConfig(depart.statut).variant" :dot="true">
                {{ getStatutConfig(depart.statut).label }}
              </Badge>
            </div>
          </div>
        </div>
      </div>
    </Card>

    <!-- Tracking View -->
    <div v-else class="space-y-6">
      <!-- Depart Header -->
      <Card class="p-4">
        <div class="flex items-center justify-between">
          <div>
            <h2 class="text-xl font-bold text-gray-900">{{ selectedDepart.ligne.nom }}</h2>
            <p class="text-gray-600">
              {{ selectedDepart.ligne.gareDepart.nom }} → {{ selectedDepart.ligne.gareArrivee.nom }}
            </p>
          </div>
          <div class="flex items-center gap-3">
            <Badge :variant="getStatutConfig(selectedDepart.statut).variant" :dot="true">
              {{ getStatutConfig(selectedDepart.statut).label }}
            </Badge>
            <Button variant="ghost" size="sm" @click="selectedDepart = null">
              Changer
            </Button>
          </div>
        </div>

        <div class="mt-4 grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
          <div>
            <p class="text-gray-500">Bus</p>
            <p class="font-medium">{{ selectedDepart.bus.immatriculation }}</p>
          </div>
          <div>
            <p class="text-gray-500">Départ prévu</p>
            <p class="font-medium">{{ formatDateTime(selectedDepart.dateDepart) }}</p>
          </div>
          <div>
            <p class="text-gray-500">Arrivée estimée</p>
            <p class="font-medium text-blue-600">{{ formatTime(mockEta.heureEstimeeArrivee) }}</p>
          </div>
          <div>
            <p class="text-gray-500">Confiance</p>
            <p class="font-medium">{{ mockEta.confiance }}%</p>
          </div>
        </div>
      </Card>

      <!-- Map Placeholder -->
      <Card class="p-6">
        <h3 class="font-semibold text-gray-900 mb-4">Position en temps réel</h3>
        <div class="aspect-video bg-gray-100 rounded-lg flex items-center justify-center relative overflow-hidden">
          <!-- Map would go here - Leaflet integration in real app -->
          <div class="text-center">
            <svg class="mx-auto h-16 w-16 text-gray-400 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 4-5 4-5s4 3 4 5c0 1-.5 2.5-1 3.5a8 8 0 01-4.343 5.343z" />
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            </svg>
            <p class="text-gray-500">Carte interactive (Leaflet)</p>
            <p class="text-sm text-gray-400 mt-1">Position: {{ mockPosition.latitude.toFixed(4) }}, {{ mockPosition.longitude.toFixed(4) }}</p>
          </div>

          <!-- Bus Marker -->
          <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2">
            <div class="w-8 h-8 bg-blue-600 rounded-full flex items-center justify-center text-white text-xs font-bold animate-pulse shadow-lg">
              🚌
            </div>
          </div>

          <!-- Speed & Direction -->
          <div class="absolute bottom-4 right-4 bg-white/90 backdrop-blur-sm rounded-lg p-3 shadow-lg">
            <div class="flex items-center gap-4 text-sm">
              <div>
                <p class="text-gray-500">Vitesse</p>
                <p class="font-bold text-gray-900">{{ mockPosition.vitesse }} km/h</p>
              </div>
              <div>
                <p class="text-gray-500">Cap</p>
                <p class="font-bold text-gray-900">{{ mockPosition.cap }}°</p>
              </div>
            </div>
          </div>
        </div>

        <div class="mt-4 flex items-center justify-between text-sm text-gray-500">
          <span>Dernière mise à jour: {{ formatTime(mockPosition.timestamp) }}</span>
          <Button variant="ghost" size="sm" @click="() => {}">
            Actualiser
            <svg class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
            </svg>
          </Button>
        </div>
      </Card>

      <!-- Stops Timeline -->
      <Card class="p-4">
        <h3 class="font-semibold text-gray-900 mb-4">Arrêts prévus</h3>
        <div class="space-y-4">
          <div
            v-for="(stop, index) in mockStops"
            :key="index"
            class="flex items-start gap-4 relative"
          >
            <!-- Timeline line -->
            <div class="flex flex-col items-center">
              <div
                :class="[
                  'w-3 h-3 rounded-full border-3 flex-shrink-0',
                  stop.statut === 'DEPART' ? 'bg-green-600 border-green-600' :
                  stop.statut === 'PASSÉ' ? 'bg-blue-600 border-blue-600' :
                  'bg-gray-200 border-gray-200'
                ]"
              />
              <div v-if="index < mockStops.length - 1" class="w-0.5 h-full bg-gray-200 mt-2" />
            </div>

            <div class="flex-1 min-w-0">
              <p class="font-medium text-gray-900">{{ stop.nom }}</p>
              <div class="flex items-center gap-4 text-sm text-gray-500 mt-1">
                <span>Prévu: {{ stop.heurePrevue }}</span>
                <span v-if="stop.heureReelle">Réel: {{ stop.heureReelle }}</span>
                <Badge :variant="stop.statut === 'DEPART' ? 'success' : stop.statut === 'PASSÉ' ? 'info' : 'gray'" size="sm">
                  {{ stop.statut }}
                </Badge>
              </div>
            </div>
          </div>
        </div>
      </Card>

      <!-- Live Info -->
      <Card variant="outlined" class="p-4 bg-blue-50 border-blue-200">
        <div class="flex items-start gap-3">
          <svg class="h-5 w-5 text-blue-600 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
          </svg>
          <div>
            <h4 class="font-medium text-blue-900">Informations en temps réel</h4>
            <ul class="mt-2 text-sm text-blue-800 space-y-1">
              <li>• Position GPS mise à jour toutes les 30 secondes</li>
              <li>• ETA recalculé en fonction du trafic et des arrêts</li>
              <li>• Notifications push disponibles sur l'application mobile</li>
            </ul>
          </div>
        </div>
      </Card>
    </div>
  </div>
</template>