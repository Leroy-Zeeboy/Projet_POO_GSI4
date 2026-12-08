<script setup lang="ts">
import { ref } from 'vue'
import { Card, Button, Badge, Input, Select, Modal } from '~/components/ui'

const showCreateModal = ref(false)
const searchQuery = ref('')

const lignes = ref([
  { id: 'ligne_1', code: 'YAO-DLA', nom: 'Yaoundé - Douala', gareDepart: 'Gare Yaoundé Central', gareArrivee: 'Gare Douala Central', distance: 270, duree: 240, tarifVip: 15000, tarifClassique: 10000, active: true },
  { id: 'ligne_2', code: 'YAO-BAF', nom: 'Yaoundé - Bafoussam', gareDepart: 'Gare Yaoundé Central', gareArrivee: 'Gare Bafoussam', distance: 285, duree: 300, tarifVip: 18000, tarifClassique: 12000, active: true },
  { id: 'ligne_3', code: 'DLA-BAM', nom: 'Douala - Bamenda', gareDepart: 'Gare Douala Central', gareArrivee: 'Gare Bamenda', distance: 360, duree: 360, tarifVip: 20000, tarifClassique: 15000, active: true },
  { id: 'ligne_4', code: 'YAO-GAR', nom: 'Yaoundé - Garoua', gareDepart: 'Gare Yaoundé Central', gareArrivee: 'Gare Garoua', distance: 950, duree: 900, tarifVip: 45000, tarifClassique: 30000, active: true },
])

const gares = ref([
  { id: 'gare_1', nom: 'Gare Yaoundé Central' },
  { id: 'gare_2', nom: 'Gare Douala Central' },
  { id: 'gare_3', nom: 'Gare Bafoussam' },
  { id: 'gare_4', nom: 'Gare Bamenda' },
  { id: 'gare_5', nom: 'Gare Garoua' },
])

const form = ref({
  code: '', nom: '', gareDepartId: '', gareArriveeId: '', distance: '', duree: '', tarifVip: '', tarifClassique: ''
})

function createLigne() {
  const depart = gares.value.find(g => g.id === form.value.gareDepartId)
  const arrivee = gares.value.find(g => g.id === form.value.gareArriveeId)
  lignes.value.unshift({ id: 'ligne_' + Date.now(), ...form.value, gareDepart: depart?.nom, gareArrivee: arrivee?.nom, active: true })
  showCreateModal.value = false
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Gestion des lignes</h1>
        <p class="text-gray-600 mt-1">{{ lignes.length }} ligne{{ lignes.length > 1 ? 's' : '' }}</p>
      </div>
      <Button variant="primary" @click="showCreateModal = true">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
        Nouvelle ligne
      </Button>
    </div>

    <Card class="p-4">
      <Input v-model="searchQuery" placeholder="Rechercher par code, nom, ville..." class="w-80" />
    </Card>

    <Card class="p-4">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Code</th>
              <th class="pb-2 px-3">Nom</th>
              <th class="pb-2 px-3">Départ → Arrivée</th>
              <th class="pb-2 px-3">Distance</th>
              <th class="pb-2 px-3">Durée</th>
              <th class="pb-2 px-3">Tarif VIP</th>
              <th class="pb-2 px-3">Tarif Classique</th>
              <th class="pb-2 px-3">Statut</th>
              <th class="pb-2 px-3">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="l in lignes" :key="l.id" class="hover:bg-gray-50">
              <td class="py-3 px-3"><code class="text-sm bg-gray-100 px-2 py-0.5 rounded">{{ l.code }}</code></td>
              <td class="py-3 px-3 font-medium">{{ l.nom }}</td>
              <td class="py-3 px-3">{{ l.gareDepart }} → {{ l.gareArrivee }}</td>
              <td class="py-3 px-3">{{ l.distance }} km</td>
              <td class="py-3 px-3">{{ Math.floor(l.duree / 60) }}h{{ (l.duree % 60).toString().padStart(2, '0') }}</td>
              <td class="py-3 px-3 font-medium text-purple-600">{{ l.tarifVip.toLocaleString('fr-FR') }} FCFA</td>
              <td class="py-3 px-3 font-medium">{{ l.tarifClassique.toLocaleString('fr-FR') }} FCFA</td>
              <td class="py-3 px-3"><Badge :variant="l.active ? 'success' : 'danger'" :dot="true">{{ l.active ? 'Active' : 'Inactive' }}</Badge></td>
              <td class="py-3 px-3"><Button variant="ghost" size="sm">Modifier</Button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>

    <Modal v-model="showCreateModal" title="Nouvelle ligne" @close="showCreateModal = false">
      <form @submit.prevent="createLigne" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="form.code" label="Code" placeholder="YAO-DLA" required />
          <Input v-model="form.nom" label="Nom" placeholder="Yaoundé - Douala" required />
        </div>
        <div class="grid grid-cols-2 gap-4">
          <Select v-model="form.gareDepartId" :options="gares.map(g => ({ value: g.id, label: g.nom }))" label="Gare départ" required />
          <Select v-model="form.gareArriveeId" :options="gares.map(g => ({ value: g.id, label: g.nom }))" label="Gare arrivée" required />
        </div>
        <div class="grid grid-cols-4 gap-4">
          <Input v-model.number="form.distance" type="number" label="Distance (km)" required />
          <Input v-model.number="form.duree" type="number" label="Durée (min)" required />
          <Input v-model.number="form.tarifVip" type="number" label="Tarif VIP (FCFA)" required />
          <Input v-model.number="form.tarifClassique" type="number" label="Tarif Classique (FCFA)" required />
        </div>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-200">
          <Button variant="secondary" type="button" @click="showCreateModal = false">Annuler</Button>
          <Button type="submit" variant="primary">Créer</Button>
        </div>
      </form>
    </Modal>
  </div>
</template>