import { defineStore } from 'pinia'
import type { UserRole } from '~/utils/types'

interface AuthStoreState {
  user: KeycloakUser | null
  roles: UserRole[]
  agenceId: string | null
  isInitialized: boolean
}

interface KeycloakUser {
  sub: string
  preferred_username: string
  email: string
  given_name: string
  family_name: string
  realm_access: { roles: string[] }
  resource_access: Record<string, { roles: string[] }>
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthStoreState => ({
    user: null,
    roles: [],
    agenceId: null,
    isInitialized: false,
  }),

  getters: {
    isAuthenticated: (state) => !!state.user,
    isGuichetier: (state) => state.roles.includes('GUICHETIER'),
    isControleur: (state) => state.roles.includes('CONTROLEUR'),
    isChauffeur: (state) => state.roles.includes('CHAUFFEUR'),
    isAdminAgence: (state) => state.roles.includes('ADMIN_AGENCE'),
    isSuperAdmin: (state) => state.roles.includes('SUPER_ADMIN'),
    isVoyageur: (state) => state.roles.includes('VOYAGEUR'),
    displayName: (state) => state.user
      ? `${state.user.given_name} ${state.user.family_name}`
      : 'Utilisateur',
    username: (state) => state.user?.preferred_username ?? '',
    userEmail: (state) => state.user?.email ?? '',
  },

  actions: {
    setUser(user: KeycloakUser | null) {
      this.user = user
      if (user) {
        const realmRoles = user.realm_access?.roles || []
        const clientRoles = user.resource_access?.['voyagecam-backend']?.roles || []
        const allRoles = [...realmRoles, ...clientRoles]

        const roleMap: Record<string, UserRole> = {
          'VOYAGEUR': 'VOYAGEUR',
          'GUICHETIER': 'GUICHETIER',
          'CONTROLEUR': 'CONTROLEUR',
          'CHAUFFEUR': 'CHAUFFEUR',
          'ADMIN_AGENCE': 'ADMIN_AGENCE',
          'SUPER_ADMIN': 'SUPER_ADMIN',
        }

        this.roles = allRoles
          .map(r => roleMap[r])
          .filter((r): r is UserRole => !!r)

        this.agenceId = (user as any).agenceId ?? null
      } else {
        this.roles = []
        this.agenceId = null
      }
      this.isInitialized = true
    },

    clearUser() {
      this.user = null
      this.roles = []
      this.agenceId = null
      this.isInitialized = false
    },

    hasRole(role: UserRole): boolean {
      return this.roles.includes(role)
    },

    hasAnyRole(roles: UserRole[]): boolean {
      return roles.some(r => this.roles.includes(r))
    },
  },
})