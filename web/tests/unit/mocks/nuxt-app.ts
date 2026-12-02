// Mock Nuxt 3 #app module for testing
import { vi } from 'vitest'

// Default runtime config
const defaultRuntimeConfig = {
  public: {
    useMock: false,
    apiBase: 'http://localhost:8080/api/v1',
    mockApiBase: 'http://localhost:4010',
    keycloak: {
      url: 'http://localhost:8180',
      realm: 'voyagecam',
      clientId: 'voyagecam-web',
    },
  },
}

let runtimeConfig = { ...defaultRuntimeConfig }

export const useRuntimeConfig = vi.fn(() => runtimeConfig)

export const setRuntimeConfig = (config: typeof runtimeConfig) => {
  runtimeConfig = { ...defaultRuntimeConfig, ...config }
}

export const resetRuntimeConfig = () => {
  runtimeConfig = { ...defaultRuntimeConfig }
}

// Mock useState
const stateStore = new Map<string, any>()

export const useState = vi.fn(<T>(key: string, factory: () => T) => {
  if (!stateStore.has(key)) {
    stateStore.set(key, { value: factory() })
  }
  return stateStore.get(key)
})

export const clearStateStore = () => {
  stateStore.clear()
}

// Mock useAuth
export const useAuth = vi.fn(() => ({
  getAuthHeader: vi.fn(() => ({ Authorization: 'Bearer test-token' })),
  login: vi.fn(),
  logout: vi.fn(),
  hasRole: vi.fn(() => true),
  hasAnyRole: vi.fn(() => true),
  initKeycloak: vi.fn(() => Promise.resolve(true)),
}))

// Mock onBeforeUnmount
export const onBeforeUnmount = vi.fn()

// Mock toRefs
export const toRefs = <T extends object>(obj: T): T => obj

// Mock navigateTo
export const navigateTo = vi.fn()

// Mock useRoute
export const useRoute = vi.fn(() => ({
  path: '/',
  query: {},
  params: {},
}))

// Mock useRouter
export const useRouter = vi.fn(() => ({
  push: vi.fn(),
  replace: vi.fn(),
}))

// Mock useHead
export const useHead = vi.fn()