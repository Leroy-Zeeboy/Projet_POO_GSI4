import { useAuthStore } from '~/stores/auth'
import type { UserRole } from '~/utils/types'

export default defineNuxtRouteMiddleware(() => {
  const authStore = useAuthStore()

  if (authStore.isAuthenticated) {
    // Redirect to appropriate dashboard based on user's role
    const redirectPath = getDefaultRouteForRole(authStore.roles)
    return navigateTo(redirectPath)
  }
})

function getDefaultRouteForRole(roles: UserRole[]): string {
  if (roles.includes('SUPER_ADMIN') || roles.includes('ADMIN_AGENCE')) return '/admin'
  if (roles.includes('GUICHETIER')) return '/guichetier'
  if (roles.includes('CONTROLEUR')) return '/controleur/scanner'
  if (roles.includes('CHAUFFEUR')) return '/chauffeur'
  if (roles.includes('VOYAGEUR')) return '/voyageur/rechercher'
  return '/'
}