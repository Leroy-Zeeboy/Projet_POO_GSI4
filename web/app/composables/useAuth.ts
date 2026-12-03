import Keycloak from 'keycloak-js'
import type { KeycloakInstance, KeycloakLoginOptions, KeycloakInitOptions } from 'keycloak-js'
import type { UserRole } from '~/utils/types'

interface AuthState {
  keycloak: KeycloakInstance | null
  isAuthenticated: boolean
  isLoading: boolean
  userRoles: UserRole[]
  token: string | null
  refreshToken: string | null
  idToken: string | null
}

export const useAuth = () => {
  const state = useState<AuthState>('auth', () => ({
    keycloak: null,
    isAuthenticated: false,
    isLoading: true,
    userRoles: [],
    token: null,
    refreshToken: null,
    idToken: null,
  }))

  const config = useRuntimeConfig()

  const initKeycloak = async (): Promise<boolean> => {
    if (state.value.keycloak) return state.value.isAuthenticated

    const kc = new Keycloak({
      url: config.public.keycloak.url,
      realm: config.public.keycloak.realm,
      clientId: config.public.keycloak.clientId,
    })

    state.value.keycloak = kc

    try {
      const authenticated = await kc.init({
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      } as KeycloakInitOptions)

      state.value.isAuthenticated = authenticated
      state.value.isLoading = false

      if (authenticated) {
        updateTokens()
        setupTokenRefresh()
      }

      return authenticated
    } catch (error) {
      console.error('Keycloak init failed:', error)
      state.value.isLoading = false
      return false
    }
  }

  const updateTokens = () => {
    const kc = state.value.keycloak
    if (kc?.token) {
      state.value.token = kc.token
      state.value.refreshToken = kc.refreshToken ?? null
      state.value.idToken = kc.idToken ?? null
      state.value.userRoles = extractRoles(kc)
    }
  }

  const extractRoles = (kc: KeycloakInstance): UserRole[] => {
    const roles: UserRole[] = []
    const realmAccess = kc.tokenParsed?.realm_access?.roles || []
    const resourceAccess = kc.tokenParsed?.resource_access?.['voyagecam-backend']?.roles || []

    const allRoles = [...realmAccess, ...resourceAccess]

    const roleMap: Record<string, UserRole> = {
      'VOYAGEUR': 'VOYAGEUR',
      'GUICHETIER': 'GUICHETIER',
      'CONTROLEUR': 'CONTROLEUR',
      'CHAUFFEUR': 'CHAUFFEUR',
      'ADMIN_AGENCE': 'ADMIN_AGENCE',
      'SUPER_ADMIN': 'SUPER_ADMIN',
    }

    allRoles.forEach(role => {
      if (roleMap[role]) roles.push(roleMap[role])
    })

    return roles
  }

  const setupTokenRefresh = () => {
    const kc = state.value.keycloak
    if (!kc) return

    const refreshInterval = setInterval(async () => {
      try {
        const refreshed = await kc.updateToken(30)
        if (refreshed) {
          updateTokens()
        }
      } catch (error) {
        console.error('Token refresh failed:', error)
        await logout()
      }
    }, 60000)

    onBeforeUnmount(() => clearInterval(refreshInterval))
  }

  const login = async (options?: KeycloakLoginOptions) => {
    const kc = state.value.keycloak
    if (!kc) throw new Error('Keycloak not initialized')
    await kc.login({ redirectUri: window.location.origin, ...options })
  }

  const logout = async () => {
    const kc = state.value.keycloak
    if (!kc) return
    await kc.logout({ redirectUri: window.location.origin })
    state.value.isAuthenticated = false
    state.value.token = null
    state.value.refreshToken = null
    state.value.idToken = null
    state.value.userRoles = []
  }

  const hasRole = (role: UserRole): boolean => {
    return state.value.userRoles.includes(role)
  }

  const hasAnyRole = (roles: UserRole[]): boolean => {
    return roles.some(role => state.value.userRoles.includes(role))
  }

  const getAuthHeader = (): Record<string, string> => {
    return state.value.token ? { Authorization: `Bearer ${state.value.token}` } : {}
  }

  return {
    ...toRefs(state),
    initKeycloak,
    login,
    logout,
    hasRole,
    hasAnyRole,
    getAuthHeader,
    updateTokens,
  }
}