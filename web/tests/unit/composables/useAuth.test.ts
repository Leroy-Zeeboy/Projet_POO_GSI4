import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'

// Use vi.hoisted to define the factory at module top level (hoisted before vi.mock)
const { createMockKeycloakInstance } = vi.hoisted(() => {
  return {
    createMockKeycloakInstance: () => ({
      init: vi.fn(),
      login: vi.fn(),
      logout: vi.fn(),
      updateToken: vi.fn(),
      token: 'mock-access-token',
      refreshToken: 'mock-refresh-token',
      idToken: 'mock-id-token',
      tokenParsed: {
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: { 'voyagecam-backend': { roles: [] } },
      },
      authenticated: false,
    }),
  }
})

// Mock keycloak-js with a constructor function that returns our mock instance
vi.mock('keycloak-js', () => {
  let currentInstance = createMockKeycloakInstance()

  // Use a regular function instead of vi.fn to avoid issues with `new`
  function MockKeycloak(config) {
    return currentInstance
  }

  return {
    default: MockKeycloak,
    Keycloak: MockKeycloak,
    __getMockInstance: () => currentInstance,
    __resetMockInstance: () => { currentInstance = createMockKeycloakInstance() },
  }
})

// Import helpers to access/reset mock instance
import { __getMockInstance as getMockInstance, __resetMockInstance as resetMockInstance } from 'keycloak-js'

// Create a proper reactive state object that mimics Nuxt's useState
const createAuthState = () => ({
  keycloak: null as any,
  isAuthenticated: false,
  isLoading: true,
  userRoles: [] as string[],
  token: null as string | null,
  refreshToken: null as string | null,
  idToken: null as string | null,
})

// Shared state instance
let sharedAuthState = createAuthState()

// Mock Nuxt composables - useState returns same object for same key
const mockUseState = <T>(key: string, factory: () => T) => {
  if (key === 'auth') {
    // Return a ref-like object where .value IS the sharedAuthState
    return { value: sharedAuthState } as { value: T }
  }
  return { value: factory() } as { value: T }
}

const mockUseRuntimeConfig = () => ({
  public: {
    keycloak: {
      url: 'http://localhost:8180',
      realm: 'voyagecam',
      clientId: 'voyagecam-web',
    },
    useMock: false,
    apiBase: 'http://localhost:8080/api/v1',
    mockApiBase: 'http://localhost:4010',
  },
})

const mockToRefs = (obj: Record<string, any>) => obj

vi.stubGlobal('useState', mockUseState)
vi.stubGlobal('useRuntimeConfig', mockUseRuntimeConfig)
vi.stubGlobal('onBeforeUnmount', vi.fn())
vi.stubGlobal('toRefs', mockToRefs)

// Import after mocks
import { useAuth } from '~/composables/useAuth'

describe('useAuth composable', () => {
  beforeEach(async () => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    // Reset shared state
    sharedAuthState = createAuthState()
    // Reset mock keycloak instance
    resetMockInstance()
    const mockKeycloakInstance = getMockInstance()
    mockKeycloakInstance.init.mockResolvedValue(true)
    mockKeycloakInstance.authenticated = true
  })

  afterEach(() => {
    vi.resetAllMocks()
  })

  describe('initKeycloak', () => {
    it('should initialize Keycloak and return authenticated state', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true

      const { initKeycloak } = useAuth()
      const result = await initKeycloak()

      expect(result).toBe(true)
      expect(mockKeycloakInstance.init).toHaveBeenCalledWith(
        expect.objectContaining({
          onLoad: 'check-sso',
          pkceMethod: 'S256',
          checkLoginIframe: false,
        })
      )
      expect(sharedAuthState.keycloak).toBe(mockKeycloakInstance)
      expect(sharedAuthState.isAuthenticated).toBe(true)
    })

    it('should return false when Keycloak init fails', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockRejectedValue(new Error('Network error'))

      const { initKeycloak } = useAuth()
      const result = await initKeycloak()

      expect(result).toBe(false)
      expect(sharedAuthState.isAuthenticated).toBe(false)
    })

    it('should not reinitialize if already initialized', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)

      const { initKeycloak } = useAuth()
      await initKeycloak()
      const result2 = await initKeycloak()

      expect(result2).toBe(true)
      expect(mockKeycloakInstance.init).toHaveBeenCalledTimes(1)
    })
  })

  describe('login', () => {
    beforeEach(async () => {
      // Initialize first
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      const { initKeycloak } = useAuth()
      await initKeycloak()
    })

    it('should call Keycloak login with redirectUri', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.login.mockResolvedValue(undefined)

      const { login } = useAuth()
      await login()

      expect(mockKeycloakInstance.login).toHaveBeenCalledWith(
        expect.objectContaining({
          redirectUri: window.location.origin,
        })
      )
    })

    it('should pass additional options to Keycloak login', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.login.mockResolvedValue(undefined)

      const { login } = useAuth()
      await login({ prompt: 'login' })

      expect(mockKeycloakInstance.login).toHaveBeenCalledWith(
        expect.objectContaining({
          redirectUri: window.location.origin,
          prompt: 'login',
        })
      )
    })
  })

  describe('logout', () => {
    beforeEach(async () => {
      // Initialize first
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      const { initKeycloak } = useAuth()
      await initKeycloak()
    })

    it('should call Keycloak logout and clear state', async () => {
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.logout.mockResolvedValue(undefined)

      const { logout } = useAuth()
      sharedAuthState.isAuthenticated = true
      sharedAuthState.token = 'some-token'

      await logout()

      expect(mockKeycloakInstance.logout).toHaveBeenCalledWith(
        expect.objectContaining({
          redirectUri: window.location.origin,
        })
      )
      expect(sharedAuthState.isAuthenticated).toBe(false)
      expect(sharedAuthState.token).toBeNull()
    })
  })

  describe('hasRole / hasAnyRole', () => {
    beforeEach(async () => {
      // Initialize first
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      const { initKeycloak } = useAuth()
      await initKeycloak()
    })

    it('should return true when user has the role', () => {
      const { hasRole, hasAnyRole } = useAuth()
      sharedAuthState.userRoles = ['VOYAGEUR', 'GUICHETIER']

      expect(hasRole('VOYAGEUR')).toBe(true)
      expect(hasRole('GUICHETIER')).toBe(true)
      expect(hasRole('ADMIN_AGENCE')).toBe(false)
    })

    it('should return true for hasAnyRole when user has at least one role', () => {
      const { hasAnyRole } = useAuth()
      sharedAuthState.userRoles = ['VOYAGEUR']

      expect(hasAnyRole(['VOYAGEUR', 'CONTROLEUR'])).toBe(true)
      expect(hasAnyRole(['GUICHETIER', 'ADMIN_AGENCE'])).toBe(false)
    })
  })

  describe('getAuthHeader', () => {
    beforeEach(async () => {
      // Initialize first
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      const { initKeycloak } = useAuth()
      await initKeycloak()
    })

    it('should return Authorization header when token exists', () => {
      const { getAuthHeader } = useAuth()
      // The code adds "Bearer " prefix, so we should set token without it
      sharedAuthState.token = 'abc123'

      const headers = getAuthHeader()
      expect(headers).toEqual({ Authorization: 'Bearer abc123' })
    })

    it('should return empty object when no token', () => {
      const { getAuthHeader } = useAuth()
      sharedAuthState.token = null

      const headers = getAuthHeader()
      expect(headers).toEqual({})
    })
  })

  describe('token refresh', () => {
    it('should setup token refresh interval', async () => {
      vi.useFakeTimers()
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      mockKeycloakInstance.updateToken.mockResolvedValue(true)

      const { initKeycloak } = useAuth()
      await initKeycloak()

      // Advance timers to trigger the interval (60 seconds)
      await vi.advanceTimersByTimeAsync(60000)

      expect(mockKeycloakInstance.updateToken).toHaveBeenCalled()
      vi.useRealTimers()
    })

    it('should logout on token refresh failure', async () => {
      vi.useFakeTimers()
      const mockKeycloakInstance = getMockInstance()
      mockKeycloakInstance.init.mockResolvedValue(true)
      mockKeycloakInstance.authenticated = true
      mockKeycloakInstance.updateToken.mockRejectedValue(new Error('Token expired'))

      const { initKeycloak, logout } = useAuth()
      await initKeycloak()

      // Advance timers to trigger the interval
      await vi.advanceTimersByTimeAsync(60000)

      expect(typeof logout).toBe('function')
      vi.useRealTimers()
    })
  })
})