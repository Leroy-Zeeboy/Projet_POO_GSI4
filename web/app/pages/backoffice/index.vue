<script setup lang="ts">
import { onMounted } from 'vue'
import { useAuthStore } from '~/stores/auth'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
  } else if (!authStore.hasAnyRole(['GUICHETIER', 'ADMIN_AGENCE', 'SUPER_ADMIN'])) {
    router.push('/')
  }
})
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm border-b border-gray-100 sticky top-0 z-10">
      <div class="container-main">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-4">
            <NuxtLink to="/backoffice" class="text-2xl font-bold text-blue-600">VoyageCam Admin</NuxtLink>
            <nav class="hidden md:flex items-center gap-6">
              <NuxtLink to="/backoffice" class="text-sm font-medium text-gray-700 hover:text-blue-600">Tableau de bord</NuxtLink>
              <NuxtLink to="/backoffice/agences" class="text-sm font-medium text-gray-700 hover:text-blue-600">Agences</NuxtLink>
              <NuxtLink to="/backoffice/bus" class="text-sm font-medium text-gray-700 hover:text-blue-600">Bus</NuxtLink>
              <NuxtLink to="/backoffice/lignes" class="text-sm font-medium text-gray-700 hover:text-blue-600">Lignes</NuxtLink>
              <NuxtLink to="/backoffice/tarifs" class="text-sm font-medium text-gray-700 hover:text-blue-600">Tarifs</NuxtLink>
              <NuxtLink to="/backoffice/ventes" class="text-sm font-medium text-gray-700 hover:text-blue-600">Ventes</NuxtLink>
            </nav>
          </div>
          <div class="flex items-center gap-4">
            <span class="text-sm text-gray-600">{{ authStore.displayName }}</span>
            <NuxtLink to="/login" class="btn-secondary text-sm">Déconnexion</NuxtLink>
          </div>
        </div>
      </div>
    </header>

    <main class="container-main page-section">
      <div class="mb-8">
        <h1 class="text-3xl font-bold text-gray-900">Tableau de bord</h1>
        <p class="text-gray-600 mt-1">Vue d'ensemble de l'activité de l'agence</p>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="card">
          <div class="card-body">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-sm text-gray-500">Taux de remplissage</p>
                <p class="text-3xl font-bold text-blue-600">78%</p>
              </div>
              <div class="w-12 h-12 bg-blue-100 rounded-xl flex items-center justify-center">
                <svg class="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"></path></svg>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-body">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-sm text-gray-500">Chiffre d'affaires (mois)</p>
                <p class="text-3xl font-bold text-green-600">2.4M FCFA</p>
              </div>
              <div class="w-12 h-12 bg-green-100 rounded-xl flex items-center justify-center">
                <svg class="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-body">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-sm text-gray-500">Réservations aujourd'hui</p>
                <p class="text-3xl font-bold text-purple-600">142</p>
              </div>
              <div class="w-12 h-12 bg-purple-100 rounded-xl flex items-center justify-center">
                <svg class="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"></path></svg>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-body">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-sm text-gray-500">Colis en souffrance</p>
                <p class="text-3xl font-bold text-red-600">3</p>
              </div>
              <div class="w-12 h-12 bg-red-100 rounded-xl flex items-center justify-center">
                <svg class="w-6 h-6 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"></path></svg>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="card">
          <div class="card-header">
            <h2 class="text-lg font-semibold text-gray-900">Prochains départs</h2>
          </div>
          <div class="card-body p-0">
            <div class="divide-y divide-gray-100">
              <div v-for="i in 5" :key="i" class="px-6 py-4 flex items-center justify-between hover:bg-gray-50">
                <div>
                  <p class="font-medium text-gray-900">Yaoundé → Douala • 08:00</p>
                  <p class="text-sm text-gray-500">Bus VIP - 42/50 places • Bus LT-1234</p>
                </div>
                <span class="badge-success">78% plein</span>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-header">
            <h2 class="text-lg font-semibold text-gray-900">Dernières ventes</h2>
          </div>
          <div class="card-body p-0">
            <div class="divide-y divide-gray-100">
              <div v-for="i in 5" :key="i" class="px-6 py-4 flex items-center justify-between hover:bg-gray-50">
                <div>
                  <p class="font-medium text-gray-900">Jean Dupont • Siège 12</p>
                  <p class="text-sm text-gray-500">Yaoundé → Douala • 15 000 FCFA</p>
                </div>
                <span class="badge-info">Payé</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>