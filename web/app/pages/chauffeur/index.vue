<script setup lang="ts">
import { ref, computed } from 'vue'
import { Card, Button, Badge } from '~/components/ui'

const todayTrajets = ref([
  { id: 'dep_1', ligne: 'Yaoundé - Douala', heure: '08:00', statut: 'EN_COURS', progression: 45, bus: 'LT-123-AB' },
  { id: 'dep_2', ligne: 'Douala - Bamenda', heure: '14:00', statut: 'PLANIFIE', progression: 0, bus: 'LT-456-CD' },
  { id: 'dep_3', ligne: 'Yaoundé - Bafoussam', heure: '18:00', statut: 'PLANIFIE', progression: 0, bus: 'LT-789-EF' },
])

const currentTrajet = computed(() => todayTrajets.value.find(t => t.statut === 'EN_COURS'))
const nextTrajet = computed(() => todayTrajets.value.find(t => t.statut === 'PLANIFIE'))

const stats = ref({
  kmParcourus: 12450,
  trajetsTermines: 156,
  incidentsMois: 2,
  noteMoyenne: 4.8,
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Tableau de bord chauffeur</h1>
        <p class="text-gray-600 mt-1">Vos trajets et statistiques</p>
      </div>
      <Button variant="primary" @click="$router.push('/chauffeur/position')">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 4-5 4-5s4 3 4 5c0 1-.5 2.5-1 3.5a8 8 0 01-4.343 5.343z" />
        </svg>
        Partager position
      </Button>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <Card class="p-6 bg-purple-50 border-purple-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-purple-600">Km parcourus</p>
            <p class="text-3xl font-bold text-purple-800">{{ stats.kmParcourus.toLocaleString() }} km</p>
          </div>
          <div class="p-3 bg-purple-100 rounded-full">
            <svg class="h-6 w-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m-4 0v-6a2 2 0 012-2h2a2 2 0 012 2v6" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-green-50 border-green-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-green-600">Trajets terminés</p>
            <p class="text-3xl font-bold text-green-800">{{ stats.trajetsTermines }}</p>
          </div>
          <div class="p-3 bg-green-100 rounded-full">
            <svg class="h-6 w-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-yellow-50 border-yellow-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-yellow-600">Incidents ce mois</p>
            <p class="text-3xl font-bold text-yellow-800">{{ stats.incidentsMois }}</p>
          </div>
          <div class="p-3 bg-yellow-100 rounded-full">
            <svg class="h-6 w-6 text-yellow-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-blue-50 border-blue-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-blue-600">Note moyenne</p>
            <p class="text-3xl font-bold text-blue-800">{{ stats.noteMoyenne }}/5</p>
          </div>
          <div class="p-3 bg-blue-100 rounded-full">
            <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" /></svg>
          </div>
        </div>
      </Card>
    </div>

    <!-- Current Trip -->
    <Card v-if="currentTrajet" class="p-6 bg-purple-50 border-purple-200">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Trajet en cours</h2>
        <Badge variant="success" :dot="true">En cours</Badge>
      </div>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
        <div><p class="text-sm text-gray-500">Ligne</p><p class="font-medium">{{ currentTrajet.ligne }}</p></div>
        <div><p class="text-sm text-gray-500">Bus</p><p class="font-medium">{{ currentTrajet.bus }}</p></div>
        <div><p class="text-sm text-gray-500">Heure départ</p><p class="font-medium">{{ currentTrajet.heure }}</p></div>
        <div><p class="text-sm text-gray-500">Progression</p><p class="font-medium text-purple-600">{{ currentTrajet.progression }}%</p></div>
      </div>
      <div class="w-full bg-gray-200 rounded-full h-3">
        <div class="bg-purple-600 h-3 rounded-full transition-all" :style="{ width: currentTrajet.progression + '%' }"></div>
      </div>
      <div class="mt-4 flex gap-3">
        <Button variant="primary" @click="$router.push('/chauffeur/position')">Partager position</Button>
        <Button variant="outline" @click="$router.push('/chauffeur/incidents')">Signaler incident</Button>
      </div>
    </Card>

    <!-- Next Trip -->
    <Card v-if="nextTrajet" class="p-6">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Prochain trajet</h2>
        <Badge variant="info">Planifié</Badge>
      </div>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div><p class="text-sm text-gray-500">Ligne</p><p class="font-medium">{{ nextTrajet.ligne }}</p></div>
        <div><p class="text-sm text-gray-500">Bus</p><p class="font-medium">{{ nextTrajet.bus }}</p></div>
        <div><p class="text-sm text-gray-500">Heure départ</p><p class="font-medium">{{ nextTrajet.heure }}</p></div>
        <div><p class="text-sm text-gray-500">Statut</p><p class="font-medium text-blue-600">{{ nextTrajet.statut }}</p></div>
      </div>
    </Card>

    <!-- Today's Schedule -->
    <Card class="p-4">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Planning du jour</h2>
      <div class="space-y-3">
        <Card v-for="trajet in todayTrajets" :key="trajet.id" class="p-4"
          :class="trajet.statut === 'EN_COURS' ? 'border-l-4 border-purple-500 bg-purple-50' : ''">
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-4">
              <div class="p-2 rounded-lg" :class="trajet.statut === 'EN_COURS' ? 'bg-purple-100' : 'bg-gray-100'">
                <svg class="h-6 w-6" :class="trajet.statut === 'EN_COURS' ? 'text-purple-600' : 'text-gray-600'" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
              </div>
              <div>
                <p class="font-medium">{{ trajet.ligne }}</p>
                <p class="text-sm text-gray-500">Bus {{ trajet.bus }}</p>
              </div>
            </div>
            <div class="flex items-center gap-4">
              <span class="text-sm text-gray-500">{{ trajet.heure }}</span>
              <Badge :variant="trajet.statut === 'EN_COURS' ? 'success' : 'info'" :dot="trajet.statut === 'EN_COURS'">
                {{ trajet.statut }}
              </Badge>
              <span v-if="trajet.progression > 0" class="text-sm text-purple-600">{{ trajet.progression }}%</span>
            </div>
          </div>
        </Card>
      </div>
    </Card>
  </div>
</template>