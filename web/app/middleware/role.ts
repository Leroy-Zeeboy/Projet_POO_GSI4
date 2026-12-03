import { useAuthStore } from '~/stores/auth'
import type { UserRole } from '~/utils/types'

interface RoleMiddlewareOptions {
  roles: UserRole[]
  redirect?: string
}

export default defineNuxtRouteMiddleware((to, from) => {
  // This middleware should be used on specific routes, not globally
  // It expects the route to have meta.roles defined
  const routeRoles = to.meta.roles as UserRole[] | undefined

  if (!routeRoles || routeRoles.length === 0) return

  const authStore = useAuthStore()

  if (!authStore.isAuthenticated) {
    return navigateTo({
      path: '/login',
      query: { redirect: to.fullPath },
    })
  }

  const hasAccess = routeRoles.some(role => authStore.roles.includes(role))

  if (!hasAccess) {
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