<script setup lang="ts">
import { ref, computed } from 'vue'
import { Card, Button, Badge, Input } from '~/components/ui'

const filter = ref<'all' | 'upcoming' | 'past'>('upcoming')
const searchQuery = ref('')

const allTrajets = ref([
  { id: 'dep_1', ligne: 'Yaoundé - Douala', date: '2024-01-20', heure: '08:00', bus: 'LT-123-AB', statut: 'EN_COURS', passagers: 45 },
  { id: 'dep_2', ligne: 'Douala - Bamenda', date: '2024-01-20', heure: '14:00', bus: 'LT-456-CD', statut: 'PLANIFIE', passagers: 30 },
  { id: 'dep_3', ligne: 'Yaoundé - Bafoussam', date: '2024-01-21', heure: '08:00', bus: 'LT-789-EF', statut: 'PLANIFIE', passagers: 55 },
  { id: 'dep_4', ligne: 'Yaoundé - Douala', date: '2024-01-19', heure: '08:00', bus: 'LT-123-AB', statut: 'TERMINE', passagers: 68 },
  { id: 'dep_5', ligne: 'Douala - Bamenda', date: '2024-01-19', heure: '14:00', bus: 'LT-456-CD', statut: 'TERMINE', passagers: 52 },
  { id: 'dep_6', ligne: 'Yaoundé - Garoua', date: '2024-01-18', heure: '06:00', bus: 'LT-111-GH', statut: 'TERMINE', passagers: 40 },
])

const filteredTrajets = computed(() => {
  let result = allTrajets.value
  if (filter.value === 'upcoming') result = result.filter(t => ['PLANIFIE', 'EN_COURS'].includes(t.statut))
  else if (filter.value === 'past') result = result.filter(t => t.statut === 'TERMINE')
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(t => t.ligne.toLowerCase().includes(q) || t.bus.toLowerCase().includes(q))
  }
  return result
})
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Mes trajets</h1>
        <p class="text-gray-600 mt-1">Historique et planning de vos trajets</p>
      </div>
    </div>

    <Card class="p-4">
      <div class="flex flex-wrap gap-4">
        <div class="flex gap-2" role="tablist">
          <button v-for="f in ['upcoming', 'past', 'all']" :key="f" :class="['px-4 py-2 rounded-lg text-sm font-medium', filter === f ? 'bg-purple-600 text-white' : 'bg-gray-100 text-gray-700']" @click="filter = f as any" role="tab">{{ f === 'upcoming' ? 'À venir' : f === 'past' ? 'Passés' : 'Tous' }}</button>
        </div>
        <Input v-model="searchQuery" placeholder="Rechercher ligne, bus..." class="w-64" />
      </div>
    </Card>

    <div class="space-y-3">
      <Card v-for="trajet in filteredTrajets" :key="trajet.id" class="p-4"
        :class="trajet.statut === 'EN_COURS' ? 'border-l-4 border-purple-500 bg-purple-50' : ''">
        <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div class="flex items-center gap-4">
            <div class="p-2 bg-purple-100 rounded-lg">
              <svg class="h-6 w-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
            </div>
            <div>
              <p class="font-medium">{{ trajet.ligne }}</p>
              <p class="text-sm text-gray-500">{{ trajet.date }} à {{ trajet.heure }} • Bus {{ trajet.bus }}</p>
            </div>
          </div>
          <div class="flex items-center gap-4">
            <span class="text-sm text-gray-500">{{ trajet.passagers }} passagers</span>
            <Badge :variant="trajet.statut === 'EN_COURS' ? 'success' : trajet.statut === 'PLANIFIE' ? 'info' : 'gray'" :dot="trajet.statut === 'EN_COURS'">{{ trajet.statut }}</Badge>
            <Button v-if="trajet.statut === 'EN_COURS'" variant="primary" size="sm" @click="$router.push('/chauffeur/position')">Position</Button>
            <Button v-if="trajet.statut === 'PLANIFIE'" variant="outline" size="sm">Détails</Button>
          </div>
        </div>
      </Card>
    </div>

    <div v-if="filteredTrajets.length === 0" class="text-center py-12">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">Aucun trajet</h3>
    </div>
  </div>
</template>