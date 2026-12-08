<script setup lang="ts">
import { ref } from 'vue'
import { Card, Button, Badge, Input, Select, Modal } from '~/components/ui'

const showCreateModal = ref(false)
const searchQuery = ref('')

const bus = ref([
  { id: 'bus_1', immatriculation: 'LT-123-AB', nombreSieges: 70, classe: 'VIP', agence: 'Agence Yaoundé Central', actif: true, dateAchat: '2024-01-15' },
  { id: 'bus_2', immatriculation: 'LT-456-CD', nombreSieges: 70, classe: 'CLASSIQUE', agence: 'Agence Douala Akwa', actif: true, dateAchat: '2024-01-20' },
  { id: 'bus_3', immatriculation: 'LT-789-EF', nombreSieges: 65, classe: 'VIP', agence: 'Agence Bafoussam', actif: true, dateAchat: '2024-02-01' },
  { id: 'bus_4', immatriculation: 'LT-111-GH', nombreSieges: 70, classe: 'CLASSIQUE', agence: 'Agence Yaoundé Central', actif: false, dateAchat: '2023-11-10' },
])

const agences = ref([
  { id: 'agence_1', nom: 'Agence Yaoundé Central' },
  { id: 'agence_2', nom: 'Agence Douala Akwa' },
  { id: 'agence_3', nom: 'Agence Bafoussam' },
])

const form = ref({
  immatriculation: '', nombreSieges: 70, classe: 'CLASSIQUE', agenceId: '', dateAchat: ''
})

function createBus() {
  const agence = agences.value.find(a => a.id === form.value.agenceId)
  bus.value.unshift({ id: 'bus_' + Date.now(), ...form.value, agence: agence?.nom, actif: true, dateAchat: form.value.dateAchat || new Date().toISOString().split('T')[0] })
  showCreateModal.value = false
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Gestion des bus</h1>
        <p class="text-gray-600 mt-1">{{ bus.length }} bus dans la flotte</p>
      </div>
      <Button variant="primary" @click="showCreateModal = true">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
        Nouveau bus
      </Button>
    </div>

    <Card class="p-4">
      <Input v-model="searchQuery" placeholder="Rechercher par immatriculation, agence..." class="w-80" />
    </Card>

    <Card class="p-4">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Immatriculation</th>
              <th class="pb-2 px-3">Places</th>
              <th class="pb-2 px-3">Classe</th>
              <th class="pb-2 px-3">Agence</th>
              <th class="pb-2 px-3">Date achat</th>
              <th class="pb-2 px-3">Statut</th>
              <th class="pb-2 px-3">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="b in bus" :key="b.id" class="hover:bg-gray-50">
              <td class="py-3 px-3 font-medium font-mono">{{ b.immatriculation }}</td>
              <td class="py-3 px-3">{{ b.nombreSieges }}</td>
              <td class="py-3 px-3"><Badge :variant="b.classe === 'VIP' ? 'success' : 'default'">{{ b.classe }}</Badge></td>
              <td class="py-3 px-3">{{ b.agence }}</td>
              <td class="py-3 px-3 text-gray-500">{{ b.dateAchat }}</td>
              <td class="py-3 px-3"><Badge :variant="b.actif ? 'success' : 'danger'" :dot="true">{{ b.actif ? 'Actif' : 'Inactif' }}</Badge></td>
              <td class="py-3 px-3"><Button variant="ghost" size="sm">Modifier</Button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>

    <Modal v-model="showCreateModal" title="Nouveau bus" @close="showCreateModal = false">
      <form @submit.prevent="createBus" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="form.immatriculation" label="Immatriculation" placeholder="LT-123-AB" required />
          <Input v-model.number="form.nombreSieges" type="number" label="Nombre de places" required />
        </div>
        <div class="grid grid-cols-2 gap-4">
          <Select v-model="form.classe" :options="[{ value: 'VIP', label: 'VIP' }, { value: 'CLASSIQUE', label: 'Classique' }]" label="Classe" required />
          <Select v-model="form.agenceId" :options="agences.map(a => ({ value: a.id, label: a.nom }))" label="Agence" required />
        </div>
        <Input v-model="form.dateAchat" type="date" label="Date d'achat" :value="new Date().toISOString().split('T')[0]" required />
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-200">
          <Button variant="secondary" type="button" @click="showCreateModal = false">Annuler</Button>
          <Button type="submit" variant="primary">Ajouter</Button>
        </div>
      </form>
    </Modal>
  </div>
</template>