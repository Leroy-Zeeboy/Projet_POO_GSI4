<script setup lang="ts">
import { ref, computed } from 'vue'
import { Card, Button, Badge, Input, Select, Loading } from '~/components/ui'

const dateDebut = ref(new Date().toISOString().split('T')[0])
const dateFin = ref(new Date().toISOString().split('T')[0])
const selectedReport = ref<'ventes' | 'colis' | 'annulations' | 'caisse'>('ventes')

const reports = {
  ventes: {
    title: 'Rapport des ventes',
    total: 1250000,
    count: 45,
    data: [
      { date: '2024-01-15', nb: 12, montant: 180000, espece: 50000, momo: 80000, orange: 50000 },
      { date: '2024-01-14', nb: 15, montant: 225000, espece: 75000, momo: 90000, orange: 60000 },
      { date: '2024-01-13', nb: 18, montant: 270000, espece: 90000, momo: 100000, orange: 80000 },
    ],
  },
  colis: {
    title: 'Rapport des colis',
    total: 125000,
    count: 23,
    data: [
      { date: '2024-01-15', nb: 5, montant: 25000 },
      { date: '2024-01-14', nb: 8, montant: 40000 },
      { date: '2024-01-13', nb: 10, montant: 60000 },
    ],
  },
  annulations: {
    title: 'Rapport des annulations',
    total: 3,
    count: 3,
    data: [
      { date: '2024-01-15', nb: 1, montant: 15000, raison: 'Changement programme' },
      { date: '2024-01-14', nb: 2, montant: 20000, raison: 'Maladie / Autre' },
    ],
  },
  caisse: {
    title: 'État de caisse',
    total: 1375000,
    count: 68,
    data: [
      { libelle: 'Ventes espèces', montant: 215000, type: 'entree' },
      { libelle: 'Ventes MTN MoMo', montant: 270000, type: 'entree' },
      { libelle: 'Ventes Orange Money', montant: 190000, type: 'entree' },
      { libelle: 'Colis', montant: 125000, type: 'entree' },
      { libelle: 'Remboursements annulations', montant: -35000, type: 'sortie' },
      { libelle: 'Fonds caisse initiale', montant: 100000, type: 'entree' },
    ],
  },
}

const currentReport = computed(() => reports[selectedReport.value])

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

function exportReport() {
  alert('Export CSV/PDF - Fonctionnalité à venir')
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Rapports & Statistiques</h1>
        <p class="text-gray-600 mt-1">Consultez et exportez les rapports d'activité</p>
      </div>
      <Button variant="primary" @click="exportReport">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
        </svg>
        Exporter
      </Button>
    </div>

    <!-- Report Type Selector -->
    <Card class="p-4">
      <div class="flex flex-wrap gap-2" role="tablist">
        <button
          v-for="r in ['ventes', 'colis', 'annulations', 'caisse']"
          :key="r"
          :class="[
            'px-4 py-2 rounded-lg text-sm font-medium transition-colors',
            selectedReport === r
              ? 'bg-orange-600 text-white'
              : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
          ]"
          @click="selectedReport = r as any"
          role="tab"
          :aria-selected="selectedReport === r"
        >
          {{ r === 'ventes' ? 'Ventes' : r === 'colis' ? 'Colis' : r === 'annulations' ? 'Annulations' : 'Caisse' }}
        </button>
      </div>
    </Card>

    <!-- Date Filter -->
    <Card class="p-4">
      <div class="flex flex-wrap items-end gap-4">
        <Input v-model="dateDebut" type="date" label="Date début" />
        <Input v-model="dateFin" type="date" label="Date fin" />
        <Button variant="outline" @click="() => {}">Filtrer</Button>
      </div>
    </Card>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Card class="p-6 bg-orange-50 border-orange-100">
        <p class="text-sm text-orange-600">Total {{ selectedReport === 'caisse' ? 'Mouvements' : 'Montant' }}</p>
        <p class="text-3xl font-bold text-orange-800 mt-1">{{ formatPrice(currentReport.total) }}</p>
      </Card>
      <Card class="p-6 bg-blue-50 border-blue-100">
        <p class="text-sm text-blue-600">Nombre d'opérations</p>
        <p class="text-3xl font-bold text-blue-800 mt-1">{{ currentReport.count }}</p>
      </Card>
      <Card class="p-6 bg-green-50 border-green-100">
        <p class="text-sm text-green-600">Moyenne par opération</p>
        <p class="text-3xl font-bold text-green-800 mt-1">{{ formatPrice(currentReport.count > 0 ? currentReport.total / currentReport.count : 0) }}</p>
      </Card>
      <Card class="p-6 bg-purple-50 border-purple-100">
        <p class="text-sm text-purple-600">Période</p>
        <p class="text-sm font-bold text-purple-800 mt-1">{{ dateDebut }} → {{ dateFin }}</p>
      </Card>
    </div>

    <!-- Detail Table -->
    <Card class="p-4">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Détail par jour</h2>
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Date</th>
              <th class="pb-2 px-3" v-if="selectedReport !== 'caisse'">Nb opérations</th>
              <th class="pb-2 px-3">Montant</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'ventes'">Espèces</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'ventes'">MTN MoMo</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'ventes'">Orange Money</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'annulations'">Raison</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'caisse'">Libellé</th>
              <th class="pb-2 px-3" v-if="selectedReport === 'caisse'">Type</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="(row, index) in currentReport.data" :key="index" class="hover:bg-gray-50">
              <td class="py-3 px-3 text-gray-600">{{ row.date }}</td>
              <td class="py-3 px-3" v-if="selectedReport !== 'caisse'">{{ row.nb }}</td>
              <td class="py-3 px-3 font-medium" :class="selectedReport === 'caisse' && row.montant < 0 ? 'text-red-600' : 'text-gray-900'">{{ formatPrice(row.montant) }}</td>
              <td class="py-3 px-3 text-gray-600" v-if="selectedReport === 'ventes'">{{ formatPrice(row.espece) }}</td>
              <td class="py-3 px-3 text-gray-600" v-if="selectedReport === 'ventes'">{{ formatPrice(row.momo) }}</td>
              <td class="py-3 px-3 text-gray-600" v-if="selectedReport === 'ventes'">{{ formatPrice(row.orange) }}</td>
              <td class="py-3 px-3 text-gray-600" v-if="selectedReport === 'annulations'">{{ row.raison }}</td>
              <td class="py-3 px-3 font-medium" v-if="selectedReport === 'caisse'">{{ row.libelle }}</td>
              <td class="py-3 px-3" v-if="selectedReport === 'caisse'">
                <Badge :variant="row.type === 'entree' ? 'success' : 'danger'" size="sm">
                  {{ row.type === 'entree' ? 'Entrée' : 'Sortie' }}
                </Badge>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>
  </div>
</template>