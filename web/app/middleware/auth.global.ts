import { useAuth } from '~/composables/useAuth'
import { useAuthStore } from '~/stores/auth'

export default defineNuxtRouteMiddleware(async (to, from) => {
  // Skip on server side for initial load
  if (import.meta.server) return

  const { initKeycloak, isAuthenticated } = useAuth()
  const authStore = useAuthStore()

  // Initialize Keycloak if not already done
  if (!authStore.isInitialized) {
    await initKeycloak()
    if (isAuthenticated.value) {
      const kc = useAuth().state.value.keycloak
      if (kc?.tokenParsed) {
        authStore.setUser(kc.tokenParsed)
      }
    }
  }

  // Public routes that don't require authentication
  const publicRoutes = [
    '/',
    '/login',
    '/register',
    '/forgot-password',
    '/reset-password',
    '/silent-check-sso.html',
  ]

  const isPublicRoute = publicRoutes.some(route => to.path.startsWith(route))

  if (!isPublicRoute && !authStore.isAuthenticated) {
    // Redirect to login with return URL
    return navigateTo({
      path: '/login',
      query: { redirect: to.fullPath },
    })
  }
})