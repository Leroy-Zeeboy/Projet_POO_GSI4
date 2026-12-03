<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Input, Loading } from '~/components/ui'

const todaySales = ref(0)
const todayPassengers = ref(0)
const todayColis = ref(0)
const pendingReservations = ref(0)

const recentTransactions = ref([
  { id: 'tr_1', type: 'VENTE', montant: 15000, mode: 'MTN_MOMO', heure: '08:30', client: 'Jean Dupont' },
  { id: 'tr_2', type: 'VENTE', montant: 10000, mode: 'ESPECES', heure: '09:15', client: 'Marie Martin' },
  { id: 'tr_3', type: 'ANNULATION', montant: -10000, mode: 'REMBOURSEMENT', heure: '10:00', client: 'Pierre Durand' },
  { id: 'tr_4', type: 'COLIS', montant: 5000, mode: 'ESPECES', heure: '10:45', client: 'Sophie Bernard' },
  { id: 'tr_5', type: 'VENTE', montant: 7500, mode: 'ORANGE_MONEY', heure: '11:20', client: 'Ahmed Diallo' },
])

const departsToday = ref([
  { id: 'dep_1', ligne: 'Yaoundé - Douala', heure: '08:00', bus: 'LT-123-AB', places: '45/70', statut: 'EN_COURS' },
  { id: 'dep_2', ligne: 'Yaoundé - Bafoussam', heure: '10:00', bus: 'LT-456-CD', places: '60/70', statut: 'PLANIFIE' },
  { id: 'dep_3', ligne: 'Douala - Bamenda', heure: '14:00', bus: 'LT-789-EF', places: '30/65', statut: 'PLANIFIE' },
  { id: 'dep_4', ligne: 'Yaoundé - Garoua', heure: '18:00', bus: 'LT-111-GH', places: '15/70', statut: 'PLANIFIE' },
])

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Tableau de bord guichetier</h1>
        <p class="text-gray-600 mt-1">Vue d'ensemble des ventes et opérations du jour</p>
      </div>
      <div class="flex gap-3">
        <Button variant="primary" @click="$router.push('/guichetier/vente')">
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
          </svg>
          Nouvelle vente
        </Button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Card class="p-6 bg-orange-50 border-orange-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-orange-600 font-medium">Ventes du jour</p>
            <p class="text-3xl font-bold text-orange-800 mt-1">{{ formatPrice(todaySales) }}</p>
          </div>
          <div class="p-3 bg-orange-100 rounded-full">
            <svg class="h-6 w-6 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
            </svg>
          </div>
        </div>
      </Card>

      <Card class="p-6 bg-blue-50 border-blue-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-blue-600 font-medium">Passagers</p>
            <p class="text-3xl font-bold text-blue-800 mt-1">{{ todayPassengers }}</p>
          </div>
          <div class="p-3 bg-blue-100 rounded-full">
            <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
            </svg>
          </div>
        </div>
      </Card>

      <Card class="p-6 bg-green-50 border-green-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-green-600 font-medium">Colis</p>
            <p class="text-3xl font-bold text-green-800 mt-1">{{ todayColis }}</p>
          </div>
          <div class="p-3 bg-green-100 rounded-full">
            <svg class="h-6 w-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
            </svg>
          </div>
        </div>
      </Card>

      <Card class="p-6 bg-yellow-50 border-yellow-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-yellow-600 font medium">Réservations en attente</p>
            <p class="text-3xl font-bold text-yellow-800 mt-1">{{ pendingReservations }}</p>
          </div>
          <div class="p-3 bg-yellow-100 rounded-full">
            <svg class="h-6 w-6 text-yellow-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
        </div>
      </Card>
    </div>

    <!-- Quick Actions -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/guichetier/vente')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
        </svg>
        <span class="font-medium">Vente billet</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/guichetier/annulation')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
        </svg>
        <span class="font-medium">Annulation</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/guichetier/colis')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
        </svg>
        <span class="font-medium">Dépôt colis</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/guichetier/rapports')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m-4 0v-6a2 2 0 012-2h2a2 2 0 012 2v6" />
        </svg>
        <span class="font-medium">Rapports</span>
      </Button>
    </div>

    <!-- Recent Transactions -->
    <Card class="p-4">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Transactions récentes</h2>
        <Button variant="ghost" size="sm" @click="$router.push('/guichetier/rapports')">Voir tout</Button>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Heure</th>
              <th class="pb-2 px-3">Type</th>
              <th class="pb-2 px-3">Client</th>
              <th class="pb-2 px-3">Mode</th>
              <th class="pb-2 px-3 text-right">Montant</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="t in recentTransactions" :key="t.id" class="hover:bg-gray-50">
              <td class="py-3 px-3 text-gray-600">{{ t.heure }}</td>
              <td class="py-3 px-3">
                <Badge
                  :variant="t.type === 'VENTE' ? 'success' : t.type === 'ANNULATION' ? 'danger' : 'info'"
                  size="sm"
                >
                  {{ t.type }}
                </Badge>
              </td>
              <td class="py-3 px-3 font-medium">{{ t.client }}</td>
              <td class="py-3 px-3 text-gray-600">{{ t.mode }}</td>
              <td class="py-3 px-3 text-right font-medium"
                :class="t.montant >= 0 ? 'text-green-600' : 'text-red-600'">
                {{ formatPrice(Math.abs(t.montant)) }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>

    <!-- Today's Departures -->
    <Card class="p-4">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Départs du jour</h2>

      <div class="space-y-3">
        <Card
          v-for="depart in departsToday"
          :key="depart.id"
          class="p-4"
        >
          <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div class="flex items-center gap-4">
              <div class="p-2 bg-orange-100 rounded-lg">
                <svg class="h-6 w-6 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                </svg>
              </div>
              <div>
                <p class="font-medium text-gray-900">{{ depart.ligne }}</p>
                <p class="text-sm text-gray-500">Bus {{ depart.bus }}</p>
              </div>
            </div>

            <div class="flex items-center gap-4 text-sm">
              <span class="text-gray-500">{{ depart.heure }}</span>
              <span class="px-2 py-1 bg-gray-100 rounded-full">{{ depart.places }}</span>
              <Badge
                :variant="depart.statut === 'EN_COURS' ? 'success' : 'info'"
                size="sm"
              >
                {{ depart.statut }}
              </Badge>
            </div>
          </div>
        </Card>
      </div>
    </Card>
  </div>
</template>