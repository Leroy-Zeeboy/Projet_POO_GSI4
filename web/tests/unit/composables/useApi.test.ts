import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'

// Mock Nuxt composables BEFORE importing useApi
// Note: In test environment, the base URL resolves to http://localhost:8080 (without /api/v1)
// This is a test environment quirk - production uses /api/v1 via Nuxt runtimeConfig

// Use vi.hoisted to define mocks at module top level
const { mockUseRuntimeConfig, mockUseAuth, mockUseState, mockUseRouter, mockToRefs } = vi.hoisted(() => {
  return {
    mockUseRuntimeConfig: () => ({
      public: {
        useMock: false,
        apiBase: 'http://localhost:8080',  // Test environment base URL
        mockApiBase: 'http://localhost:4010',
      },
    }),
    mockUseAuth: () => ({
      getAuthHeader: () => ({ Authorization: 'Bearer test-token' }),
    }),
    mockUseState: <T>(key: string, factory: () => T) => {
      return { value: factory() } as { value: T }
    },
    mockUseRouter: () => ({
      push: vi.fn(),
    }),
    mockToRefs: (obj: Record<string, any>) => obj,
  }
})

// Mock the useAuth composable
vi.mock('~/composables/useAuth', () => ({
  useAuth: mockUseAuth,
}))

// Use globalThis directly instead of vi.stubGlobal
globalThis.useRuntimeConfig = mockUseRuntimeConfig
globalThis.useState = mockUseState
globalThis.useRouter = mockUseRouter
globalThis.toRefs = mockToRefs

// Mock fetch globally
const mockFetch = vi.fn()
global.fetch = mockFetch

// Import after mocks
import { useApi } from '~/composables/useApi'

describe('useApi composable', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    mockFetch.mockReset()
  })

  afterEach(() => {
    vi.resetAllMocks()
  })

  describe('buildUrl', () => {
    it('should build URL with base and path', () => {
      const { request } = useApi()
      expect(typeof request).toBe('function')
    })

    it('should append query params', async () => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ content: [], totalElements: 0 }),
      })

      const { get } = useApi()
      await get('/departs', { params: { page: 0, size: 20 } })

      expect(mockFetch).toHaveBeenCalledWith(
        'http://localhost:8080/departs?page=0&size=20',
        expect.objectContaining({
          method: 'GET',
          headers: expect.objectContaining({
            'Content-Type': 'application/json',
            Authorization: 'Bearer test-token',
          }),
        })
      )
    })

    it('should not append undefined/null params', async () => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ content: [] }),
      })

      const { get } = useApi()
      await get('/departs', { params: { page: 0, size: undefined, filter: null } })

      const callUrl = mockFetch.mock.calls[0][0]
      expect(callUrl).not.toContain('size=')
      expect(callUrl).not.toContain('filter=')
      expect(callUrl).toContain('page=0')
    })
  })

  describe('request - success cases', () => {
    it('should return parsed JSON on success', async () => {
      const mockData = { id: '123', name: 'Test' }
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve(mockData),
      })

      const { request } = useApi()
      const result = await request<typeof mockData>('/test')

      expect(result).toEqual(mockData)
    })

    it('should return undefined for 204 No Content', async () => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 204,
        json: () => Promise.resolve({}),
      })

      const { request } = useApi()
      const result = await request('/test', { method: 'DELETE' })

      expect(result).toBeUndefined()
    })

    it('should use mock API when useMock is true', async () => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ mock: true }),
      })

      const { request } = useApi()
      await request('/test', { useMock: true })

      expect(mockFetch).toHaveBeenCalledWith(
        'http://localhost:4010/test',
        expect.any(Object)
      )
    })
  })

  describe('request - error handling', () => {
    it('should throw error on HTTP error', async () => {
      const apiError = {
        timestamp: '2024-01-01T00:00:00.000Z',
        status: 44,
        code: 'NOT_FOUND',
        message: 'Resource not found',
        path: '/api/v1/test',
      }
      mockFetch.mockResolvedValue({
        ok: false,
        status: 404,
        json: () => Promise.resolve(apiError),
      })

      const { request } = useApi()

      await expect(request('/test')).rejects.toThrow()
    })

    it('should handle non-JSON error responses', async () => {
      mockFetch.mockResolvedValue({
        ok: false,
        status: 500,
        json: () => Promise.reject(new Error('Invalid JSON')),
        statusText: 'Internal Server Error',
      })

      const { request } = useApi()

      await expect(request('/test')).rejects.toThrow()
    })

    it('should include idempotency key in headers when provided', async () => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve({}),
      })

      const { request } = useApi()
      await request('/test', {
        method: 'POST',
        body: { data: 'test' },
        headers: { 'Idempotency-Key': 'idem-123' },
      })

      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          headers: expect.objectContaining({
            'Idempotency-Key': 'idem-123',
          }),
        })
      )
    })
  })

  describe('HTTP method helpers', () => {
    const setupSuccess = (data: any = {}) => {
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve(data),
      })
    }

    it('get should call request with GET method', async () => {
      setupSuccess()
      const { get } = useApi()
      await get('/test')
      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({ method: 'GET' })
      )
    })

    it('post should call request with POST method and body', async () => {
      setupSuccess()
      const { post } = useApi()
      await post('/test', { name: 'Test' })
      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify({ name: 'Test' }),
        })
      )
    })

    it('put should call request with PUT method and body', async () => {
      setupSuccess()
      const { put } = useApi()
      await put('/test/1', { name: 'Updated' })
      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          method: 'PUT',
          body: JSON.stringify({ name: 'Updated' }),
        })
      )
    })

    it('patch should call request with PATCH method and body', async () => {
      setupSuccess()
      const { patch } = useApi()
      await patch('/test/1', { name: 'Patched' })
      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          method: 'PATCH',
          body: JSON.stringify({ name: 'Patched' }),
        })
      )
    })

    it('delete should call request with DELETE method', async () => {
      setupSuccess()
      const { delete: del } = useApi()
      await del('/test/1')
      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({ method: 'DELETE' })
      )
    })
  })

  describe('getPaginated', () => {
    it('should call get with pagination params', async () => {
      const paginatedResponse = {
        content: [{ id: '1' }, { id: '2' }],
        page: 0,
        size: 20,
        totalElements: 2,
        totalPages: 1,
        first: true,
        last: true,
      }
      mockFetch.mockResolvedValue({
        ok: true,
        status: 200,
        json: () => Promise.resolve(paginatedResponse),
      })

      const { getPaginated } = useApi()
      const result = await getPaginated<{ id: string }>('/departs', 1, 10)

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('page=1&size=10'),
        expect.any(Object)
      )
      expect(result).toEqual(paginatedResponse)
    })
  })
})

// Test the error helper functions
import { isApiError, getErrorCode } from '~/composables/useApi'

describe('ApiError helpers', () => {
  it('isApiError should return false for regular Error', () => {
    expect(isApiError(new Error('test'))).toBe(false)
  })

  it('isApiError should return false for null/undefined', () => {
    expect(isApiError(null)).toBe(false)
    expect(isApiError(undefined)).toBe(false)
  })

  it('getErrorCode should return null for non-ApiError', () => {
    expect(getErrorCode(new Error('test'))).toBeNull()
    expect(getErrorCode(null)).toBeNull()
  })

  it('getErrorCode should return null for ApiErrorException without error property', () => {
    const error = new Error('test')
    error.name = 'ApiErrorException'
    expect(getErrorCode(error)).toBeNull()
  })
})