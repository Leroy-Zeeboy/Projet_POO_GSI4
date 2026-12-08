<script setup lang="ts">
import { ref, computed } from 'vue'
import { Card, Button, Badge, Loading } from '~/components/ui'

const stats = ref({
  totalAgences: 12,
  totalBus: 85,
  totalLignes: 42,
  totalUtilisateurs: 1250,
  reservationsAujourdhui: 342,
  chiffreAujourdhui: 4850000,
  tauxRemplissage: 78,
  incidentsOuverts: 3,
})

const recentActivity = ref([
  { id: 1, type: 'RESERVATION', description: 'Nouvelle réservation Yaoundé-Douala', heure: '08:15', user: 'Jean Dupont' },
  { id: 2, type: 'PAIEMENT', description: 'Paiement MTN MoMo 15 000 FCFA', heure: '08:20', user: 'Marie Martin' },
  { id: 3, type: 'INCIDENT', description: 'Retard signalé sur Douala-Bamenda', heure: '08:30', user: 'Chauffeur LT-456-CD' },
  { id: 4, type: 'ANNULATION', description: 'Annulation réservation RES-12345', heure: '08:45', user: 'Guichetier Yaoundé' },
  { id: 5, type: 'NOUVEAU_BUS', description: 'Bus LT-999-IJ ajouté à la flotte', heure: '09:00', user: 'Admin Agence' },
])

const topLignes = ref([
  { ligne: 'Yaoundé - Douala', reservations: 1250, taux: 92 },
  { ligne: 'Douala - Bamenda', reservations: 890, taux: 78 },
  { ligne: 'Yaoundé - Bafoussam', reservations: 756, taux: 85 },
  { ligne: 'Yaoundé - Garoua', reservations: 445, taux: 65 },
])
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Tableau de bord Admin</h1>
      <p class="text-gray-600 mt-1">Vue d'ensemble de la plateforme VoyageCam</p>
    </div>

    <!-- Stats Grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Card class="p-6 bg-red-50 border-red-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-red-600">Agences</p>
            <p class="text-3xl font-bold text-red-800">{{ stats.totalAgences }}</p>
          </div>
          <div class="p-3 bg-red-100 rounded-full">
            <svg class="h-6 w-6 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-blue-50 border-blue-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-blue-600">Bus en flotte</p>
            <p class="text-3xl font-bold text-blue-800">{{ stats.totalBus }}</p>
          </div>
          <div class="p-3 bg-blue-100 rounded-full">
            <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-green-50 border-green-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-green-600">Lignes actives</p>
            <p class="text-3xl font-bold text-green-800">{{ stats.totalLignes }}</p>
          </div>
          <div class="p-3 bg-green-100 rounded-full">
            <svg class="h-6 w-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" /></svg>
          </div>
        </div>
      </Card>
      <Card class="p-6 bg-purple-50 border-purple-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-purple-600">Utilisateurs</p>
            <p class="text-3xl font-bold text-purple-800">{{ stats.totalUtilisateurs.toLocaleString() }}</p>
          </div>
          <div class="p-3 bg-purple-100 rounded-full">
            <svg class="h-6 w-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" /></svg>
          </div>
        </div>
      </Card>
    </div>

    <!-- Today's Performance -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
      <Card class="p-6 bg-orange-50 border-orange-100">
        <p class="text-sm text-orange-600">Réservations aujourd'hui</p>
        <p class="text-3xl font-bold text-orange-800">{{ stats.reservationsAujourdhui }}</p>
      </Card>
      <Card class="p-6 bg-yellow-50 border-yellow-100">
        <p class="text-sm text-yellow-600">Chiffre d'affaires</p>
        <p class="text-3xl font-bold text-yellow-800">{{ (stats.chiffreAujourdhui / 1000000).toFixed(1) }} M FCFA</p>
      </Card>
      <Card class="p-6 bg-teal-50 border-teal-100">
        <p class="text-sm text-teal-600">Taux de remplissage</p>
        <p class="text-3xl font-bold text-teal-800">{{ stats.tauxRemplissage }}%</p>
      </Card>
    </div>

    <!-- Alerts & Top Lines -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <!-- Incidents Alert -->
      <Card class="p-4 lg:col-span-1" :class="stats.incidentsOuverts > 0 ? 'border-yellow-200 bg-yellow-50' : 'border-green-200 bg-green-50'">
        <div class="flex items-center justify-between mb-2">
          <h2 class="text-lg font-semibold">Incidents ouverts</h2>
          <Badge :variant="stats.incidentsOuverts > 0 ? 'warning' : 'success'" :dot="true">{{ stats.incidentsOuverts }}</Badge>
        </div>
        <p class="text-sm" :class="stats.incidentsOuverts > 0 ? 'text-yellow-700' : 'text-green-700'">
          {{ stats.incidentsOuverts > 0 ? `${stats.incidentsOuverts} incident(s) en cours de traitement` : 'Aucun incident signalé' }}
        </p>
        <Button variant="outline" size="sm" class="mt-2 w-full" @click="$router.push('/admin/incidents')">Voir détails</Button>
      </Card>

      <!-- Top Lines -->
      <Card class="p-4 lg:col-span-2">
        <h2 class="text-lg font-semibold mb-4">Top lignes (30 jours)</h2>
        <div class="space-y-3">
          <div v-for="(ligne, index) in topLignes" :key="ligne.ligne" class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
            <div class="flex items-center gap-3">
              <span class="w-8 h-8 bg-red-100 text-red-600 rounded-full flex items-center justify-center font-bold">{{ index + 1 }}</span>
              <div>
                <p class="font-medium">{{ ligne.ligne }}</p>
                <p class="text-sm text-gray-500">{{ ligne.reservations }} réservations</p>
              </div>
            </div>
            <div class="text-right">
              <p class="font-bold text-gray-900">{{ ligne.taux }}%</p>
              <p class="text-xs text-gray-500">Taux remplissage</p>
            </div>
          </div>
        </div>
      </Card>
    </div>

    <!-- Quick Actions -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/admin/agences')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16" /></svg>
        <span class="font-medium">Gérer agences</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/admin/bus')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
        <span class="font-medium">Gérer bus</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/admin/lignes')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857" /></svg>
        <span class="font-medium">Gérer lignes</span>
      </Button>
      <Button variant="outline" class="h-24 flex flex-col gap-2" @click="$router.push('/admin/utilisateurs')">
        <svg class="h-8 w-8 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" /></svg>
        <span class="font-medium">Utilisateurs</span>
      </Button>
    </div>

    <!-- Recent Activity -->
    <Card class="p-4">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold">Activité récente</h2>
        <Button variant="ghost" size="sm" @click="$router.push('/admin/activite')">Voir tout</Button>
      </div>
      <div class="space-y-3">
        <div v-for="act in recentActivity" :key="act.id" class="flex items-center gap-4 p-3 hover:bg-gray-50 rounded-lg">
          <div class="p-2 rounded-lg" :class="act.type === 'RESERVATION' ? 'bg-blue-100' : act.type === 'PAIEMENT' ? 'bg-green-100' : act.type === 'INCIDENT' ? 'bg-yellow-100' : act.type === 'ANNULATION' ? 'bg-red-100' : 'bg-purple-100'">
            <svg class="h-5 w-5" :class="act.type === 'RESERVATION' ? 'text-blue-600' : act.type === 'PAIEMENT' ? 'text-green-600' : act.type === 'INCIDENT' ? 'text-yellow-600' : act.type === 'ANNULATION' ? 'text-red-600' : 'text-purple-600'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path v-if="act.type === 'RESERVATION'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              <path v-else-if="act.type === 'PAIEMENT'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              <path v-else-if="act.type === 'INCIDENT'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              <path v-else-if="act.type === 'ANNULATION'" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
            </svg>
          </div>
          <div class="flex-1 min-w-0">
            <p class="font-medium text-gray-900 truncate">{{ act.description }}</p>
            <p class="text-sm text-gray-500">{{ act.heure }} • {{ act.user }}</p>
          </div>
          <Badge :variant="act.type === 'INCIDENT' ? 'warning' : act.type === 'ANNULATION' ? 'danger' : 'info'" size="sm">{{ act.type }}</Badge>
        </div>
      </div>
    </Card>
  </div>
</template>