<script setup lang="ts">
import { ref, computed } from 'vue'
import { Card, Button, Badge, Input, Select, Loading } from '~/components/ui'

const dateDebut = ref(new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0])
const dateFin = ref(new Date().toISOString().split('T')[0])
const granularite = ref<'jour' | 'semaine' | 'mois'>('jour')

const statsData = ref({
  reservations: { total: 12540, evolution: 12.5, data: [] },
  chiffreAffaires: { total: 187500000, evolution: 8.3, data: [] },
  tauxRemplissage: { total: 78, evolution: 2.1, data: [] },
  colis: { total: 3420, evolution: 15.2, data: [] },
  annulations: { total: 234, evolution: -5.4, data: [] },
  satisfaction: { total: 4.7, evolution: 0.2, data: [] },
})

// Generate mock time series data
function generateTimeSeries() {
  const days = 30
  const labels = []
  const values = {}
  for (let i = days - 1; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    labels.push(d.toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit' }))
    for (const key of Object.keys(statsData.value)) {
      if (!values[key]) values[key] = []
      values[key].push(Math.floor(Math.random() * 100) + 50)
    }
  }
  return { labels, values }
}

const { labels, values } = generateTimeSeries()

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

function getEvolutionVariant(evolution: number) {
  return evolution >= 0 ? 'success' : 'danger'
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Statistiques & Analytics</h1>
        <p class="text-gray-600 mt-1">Analysez les performances de la plateforme</p>
      </div>
      <Button variant="primary">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" /></svg>
        Exporter rapport
      </Button>
    </div>

    <!-- Filters -->
    <Card class="p-4">
      <div class="flex flex-wrap items-end gap-4">
        <Input v-model="dateDebut" type="date" label="Date début" />
        <Input v-model="dateFin" type="date" label="Date fin" />
        <Select v-model="granularite" :options="[{ value: 'jour', label: 'Par jour' }, { value: 'semaine', label: 'Par semaine' }, { value: 'mois', label: 'Par mois' }]" placeholder="Granularité" class="w-40" />
        <Button variant="outline" @click="() => {}">Appliquer</Button>
      </div>
    </Card>

    <!-- KPI Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <Card v-for="(stat, key) in statsData" :key="key" class="p-6"
        :class="key === 'reservations' ? 'border-blue-100 bg-blue-50' : key === 'chiffreAffaires' ? 'border-green-100 bg-green-50' : key === 'tauxRemplissage' ? 'border-purple-100 bg-purple-50' : key === 'colis' ? 'border-orange-100 bg-orange-50' : key === 'annulations' ? 'border-red-100 bg-red-50' : 'border-teal-100 bg-teal-50'">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm" :class="key === 'reservations' ? 'text-blue-600' : key === 'chiffreAffaires' ? 'text-green-600' : key === 'tauxRemplissage' ? 'text-purple-600' : key === 'colis' ? 'text-orange-600' : key === 'annulations' ? 'text-red-600' : 'text-teal-600'">
              {{ key === 'reservations' ? 'Réservations' : key === 'chiffreAffaires' ? 'Chiffre d\'affaires' : key === 'tauxRemplissage' ? 'Taux remplissage' : key === 'colis' ? 'Colis' : key === 'annulations' ? 'Annulations' : 'Satisfaction' }}
            </p>
            <p class="text-3xl font-bold mt-1" :class="key === 'reservations' ? 'text-blue-800' : key === 'chiffreAffaires' ? 'text-green-800' : key === 'tauxRemplissage' ? 'text-purple-800' : key === 'colis' ? 'text-orange-800' : key === 'annulations' ? 'text-red-800' : 'text-teal-800'">
              {{ key === 'chiffreAffaires' ? formatPrice(stat.total) : key === 'tauxRemplissage' || key === 'satisfaction' ? stat.total + (key === 'tauxRemplissage' ? '%' : '/5') : stat.total.toLocaleString('fr-FR') }}
            </p>
          </div>
          <Badge :variant="getEvolutionVariant(stat.evolution)" class="ml-4">
            {{ stat.evolution >= 0 ? '+' : '' }}{{ stat.evolution }}%
          </Badge>
        </div>
      </Card>
    </div>

    <!-- Charts Placeholder -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <Card class="p-6">
        <h2 class="text-lg font-semibold mb-4">Évolution des réservations</h2>
        <div class="aspect-video bg-gray-50 rounded-lg flex items-center justify-center">
          <p class="text-gray-400">Graphique (Chart.js / ApexCharts)</p>
        </div>
        <p class="text-sm text-gray-500 mt-2">Courbe sur {{ labels.length }} jours</p>
      </Card>

      <Card class="p-6">
        <h2 class="text-lg font-semibold mb-4">Répartition par mode de paiement</h2>
        <div class="aspect-video bg-gray-50 rounded-lg flex items-center justify-center">
          <p class="text-gray-400">Camembert (Chart.js)</p>
        </div>
        <div class="mt-4 grid grid-cols-3 gap-4 text-center">
          <div class="p-3 bg-blue-50 rounded-lg"><p class="text-2xl font-bold text-blue-600">52%</p><p class="text-sm text-blue-700">MTN MoMo</p></div>
          <div class="p-3 bg-green-50 rounded-lg"><p class="text-2xl font-bold text-green-600">28%</p><p class="text-sm text-green-700">Orange Money</p></div>
          <div class="p-3 bg-yellow-50 rounded-lg"><p class="text-2xl font-bold text-yellow-600">20%</p><p class="text-sm text-yellow-700">Espèces</p></div>
        </div>
      </Card>

      <Card class="p-6">
        <h2 class="text-lg font-semibold mb-4">Top 5 lignes par remplissage</h2>
        <div class="space-y-3">
          <div v-for="(ligne, i) in [
            { nom: 'Yaoundé - Douala', taux: 92 },
            { nom: 'Yaoundé - Bafoussam', taux: 85 },
            { nom: 'Douala - Bamenda', taux: 78 },
            { nom: 'Yaoundé - Garoua', taux: 65 },
            { nom: 'Douala - Maroua', taux: 58 },
          ]" :key="i" class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
            <div class="flex items-center gap-3">
              <span class="w-8 h-8 bg-red-100 text-red-600 rounded-full flex items-center justify-center font-bold">{{ i + 1 }}</span>
              <span class="font-medium">{{ ligne.nom }}</span>
            </div>
            <div class="text-right">
              <p class="font-bold text-gray-900">{{ ligne.taux }}%</p>
              <div class="w-32 h-2 bg-gray-200 rounded-full overflow-hidden">
                <div class="h-full bg-green-500 rounded-full" :style="{ width: ligne.taux + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </Card>

      <Card class="p-6">
        <h2 class="text-lg font-semibold mb-4">Performance par agence</h2>
        <div class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead>
              <tr class="text-left text-gray-500 border-b border-gray-200">
                <th class="pb-2 px-3">Agence</th>
                <th class="pb-2 px-3">Réservations</th>
                <th class="pb-2 px-3">CA</th>
                <th class="pb-2 px-3">Taux remplissage</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
              <tr v-for="(ag, i) in [
                { nom: 'Yaoundé Central', res: 3420, ca: 51300000, taux: 88 },
                { nom: 'Douala Akwa', res: 2890, ca: 43350000, taux: 82 },
                { nom: 'Bafoussam', res: 1850, ca: 27750000, taux: 75 },
                { nom: 'Bamenda', res: 1230, ca: 18450000, taux: 70 },
                { nom: 'Garoua', res: 980, ca: 14700000, taux: 65 },
              ]" :key="i" class="hover:bg-gray-50">
                <td class="py-3 px-3 font-medium">{{ ag.nom }}</td>
                <td class="py-3 px-3">{{ ag.res.toLocaleString('fr-FR') }}</td>
                <td class="py-3 px-3">{{ formatPrice(ag.ca) }}</td>
                <td class="py-3 px-3"><span class="font-medium" :class="ag.taux >= 80 ? 'text-green-600' : ag.taux >= 70 ? 'text-yellow-600' : 'text-red-600'">{{ ag.taux }}%</span></td>
              </tr>
            </tbody>
          </table>
        </div>
      </Card>
    </div>
  </div>
</template>