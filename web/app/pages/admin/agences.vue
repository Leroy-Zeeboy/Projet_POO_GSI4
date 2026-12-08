<script setup lang="ts">
import { ref } from 'vue'
import { Card, Button, Badge, Input, Modal } from '~/components/ui'

const showCreateModal = ref(false)
const searchQuery = ref('')

const agences = ref([
  { id: 'agence_1', nom: 'Agence Yaoundé Central', code: 'YAO-CEN', adresse: 'Boulevard de la Réunification', telephone: '+237 222 00 00 00', email: 'yaounde.central@voyagecam.cm', active: true, createdAt: '2024-01-01' },
  { id: 'agence_2', nom: 'Agence Douala Akwa', code: 'DLA-AKW', adresse: 'Rue Joss', telephone: '+237 233 00 00 00', email: 'douala.akwa@voyagecam.cm', active: true, createdAt: '2024-01-05' },
  { id: 'agence_3', nom: 'Agence Bafoussam', code: 'BAF-CEN', adresse: 'Centre-ville', telephone: '+237 233 11 11 11', email: 'bafoussam@voyagecam.cm', active: true, createdAt: '2024-01-10' },
  { id: 'agence_4', nom: 'Agence Bamenda', code: 'BAM-CEN', adresse: 'Commercial Avenue', telephone: '+237 233 22 22 22', email: 'bamenda@voyagecam.cm', active: false, createdAt: '2024-01-15' },
])

const filteredAgences = computed(() => {
  if (!searchQuery.value) return agences.value
  const q = searchQuery.value.toLowerCase()
  return agences.value.filter(a => a.nom.toLowerCase().includes(q) || a.code.toLowerCase().includes(q) || a.ville.toLowerCase().includes(q))
})

const form = ref({
  nom: '', code: '', adresse: '', telephone: '', email: '', ville: ''
})

function openCreateModal() {
  form.value = { nom: '', code: '', adresse: '', telephone: '', email: '', ville: '' }
  showCreateModal.value = true
}

function createAgence() {
  agences.value.unshift({ id: 'agence_' + Date.now(), ...form.value, active: true, createdAt: new Date().toISOString().split('T')[0] })
  showCreateModal.value = false
}

function toggleActive(agence: any) {
  agence.active = !agence.active
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Gestion des agences</h1>
        <p class="text-gray-600 mt-1">{{ agences.length }} agence{{ agences.length > 1 ? 's' : '' }}</p>
      </div>
      <Button variant="primary" @click="openCreateModal">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
        Nouvelle agence
      </Button>
    </div>

    <Card class="p-4">
      <Input v-model="searchQuery" placeholder="Rechercher par nom, code, ville..." class="w-80" />
    </Card>

    <Card class="p-4">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Nom</th>
              <th class="pb-2 px-3">Code</th>
              <th class="pb-2 px-3">Ville</th>
              <th class="pb-2 px-3">Adresse</th>
              <th class="pb-2 px-3">Contact</th>
              <th class="pb-2 px-3">Statut</th>
              <th class="pb-2 px-3">Créée le</th>
              <th class="pb-2 px-3">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="a in filteredAgences" :key="a.id" class="hover:bg-gray-50">
              <td class="py-3 px-3 font-medium">{{ a.nom }}</td>
              <td class="py-3 px-3"><code class="text-sm bg-gray-100 px-2 py-0.5 rounded">{{ a.code }}</code></td>
              <td class="py-3 px-3">{{ a.ville || '-' }}</td>
              <td class="py-3 px-3 text-gray-600">{{ a.adresse }}</td>
              <td class="py-3 px-3 text-gray-600">{{ a.telephone }}<br>{{ a.email }}</td>
              <td class="py-3 px-3">
                <Badge :variant="a.active ? 'success' : 'danger'" :dot="true">{{ a.active ? 'Active' : 'Inactive' }}</Badge>
              </td>
              <td class="py-3 px-3 text-gray-500">{{ a.createdAt }}</td>
              <td class="py-3 px-3">
                <Button variant="ghost" size="sm" @click="toggleActive(a)">
                  {{ a.active ? 'Désactiver' : 'Activer' }}
                </Button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>

    <!-- Create Modal -->
    <Modal v-model="showCreateModal" title="Nouvelle agence" @close="showCreateModal = false">
      <form @submit.prevent="createAgence" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="form.nom" label="Nom" required />
          <Input v-model="form.code" label="Code" placeholder="YAO-CEN" required />
        </div>
        <Input v-model="form.ville" label="Ville" required />
        <Input v-model="form.adresse" label="Adresse" required />
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="form.telephone" type="tel" label="Téléphone" required />
          <Input v-model="form.email" type="email" label="Email" required />
        </div>
        <div class="flex justify-end gap-3 pt-4 border-t border-gray-200">
          <Button variant="secondary" type="button" @click="showCreateModal = false">Annuler</Button>
          <Button type="submit" variant="primary">Créer</Button>
        </div>
      </form>
    </Modal>
  </div>
</template>