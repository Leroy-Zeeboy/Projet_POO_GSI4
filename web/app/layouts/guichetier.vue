<script setup lang="ts">
import { useAuthStore } from '~/stores/auth'
import { useAuth } from '~/composables/useAuth'
import { useRouter } from 'vue-router'
import { ref } from 'vue'

const authStore = useAuthStore()
const { logout: keycloakLogout } = useAuth()
const router = useRouter()

const isMobileMenuOpen = ref(false)

const navigation = [
  { name: 'Dashboard', path: '/guichetier', icon: 'home' },
  { name: 'Vente', path: '/guichetier/vente', icon: 'ticket' },
  { name: 'Annulation', path: '/guichetier/annulation', icon: 'x-circle' },
  { name: 'Colis', path: '/guichetier/colis', icon: 'package' },
  { name: 'Rapports', path: '/guichetier/rapports', icon: 'chart' },
]

const logout = async () => {
  await keycloakLogout()
  authStore.clearUser()
  await router.push('/login')
}
</script>

<template>
  <div class="min-h-screen bg-gray-50 flex flex-col">
    <header class="bg-white shadow-sm sticky top-0 z-40">
      <nav class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8" aria-label="Main navigation">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center">
            <NuxtLink to="/guichetier" class="flex items-center space-x-2">
              <svg class="h-8 w-8 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
              </svg>
              <span class="text-xl font-bold text-gray-900">Guichetier</span>
            </NuxtLink>
          </div>

          <div class="hidden md:flex items-center space-x-8">
            <NuxtLink
              v-for="item in navigation"
              :key="item.path"
              :to="item.path"
              class="text-sm font-medium text-gray-700 hover:text-orange-600 transition-colors"
            >
              {{ item.name }}
            </NuxtLink>
          </div>

          <div class="flex items-center space-x-4">
            <div class="hidden md:flex items-center space-x-3">
              <span class="text-sm text-gray-700">{{ authStore.displayName }}</span>
              <span class="px-2 py-1 text-xs font-medium bg-orange-100 text-orange-800 rounded-full capitalize">
                guichetier
              </span>
            </div>

            <button
              @click="logout"
              class="p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded-lg transition-colors"
              aria-label="Déconnexion"
            >
              <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
              </svg>
            </button>

            <button
              @click="isMobileMenuOpen = !isMobileMenuOpen"
              class="md:hidden p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded-lg"
              aria-label="Menu"
            >
              <svg v-if="!isMobileMenuOpen" class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
              </svg>
              <svg v-else class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>

        <div v-show="isMobileMenuOpen" class="md:hidden py-4 border-t border-gray-100">
          <div class="flex flex-col space-y-2">
            <NuxtLink
              v-for="item in navigation"
              :key="item.path"
              :to="item.path"
              class="px-3 py-2 text-base font-medium text-gray-700 hover:text-orange-600 hover:bg-gray-50 rounded-lg transition-colors"
              @click="isMobileMenuOpen = false"
            >
              {{ item.name }}
            </NuxtLink>
            <button
              @click="logout"
              class="px-3 py-2 text-left text-base font-medium text-red-600 hover:bg-red-50 rounded-lg transition-colors"
            >
              Déconnexion
            </button>
          </div>
        </div>
      </nav>
    </header>

    <main class="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <NuxtPage />
    </main>

    <footer class="bg-white border-t border-gray-200 py-6">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center text-sm text-gray-500">
        &copy; 2024 VoyageCam. Tous droits réservés.
      </div>
    </footer>
  </div>
</template>