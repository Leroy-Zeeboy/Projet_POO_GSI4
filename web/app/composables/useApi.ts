import type { PaginatedResponse, ApiError } from '~/utils/types'
import { useAuth } from './useAuth'

interface RequestOptions extends RequestInit {
  params?: Record<string, string | number | boolean | undefined>
  useMock?: boolean
}

const buildUrl = (base: string, path: string, params?: Record<string, unknown>): string => {
  const url = new URL(path, base)
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null) {
        url.searchParams.append(key, String(value))
      }
    })
  }
  return url.toString()
}

export const useApi = () => {
  const config = useRuntimeConfig()
  const { getAuthHeader } = useAuth()

  const request = async <T>(
    path: string,
    options: RequestOptions = {}
  ): Promise<T> => {
    const { params, useMock, headers, ...fetchOptions } = options
    const baseUrl = useMock || config.public.useMock
      ? config.public.mockApiBase
      : config.public.apiBase

    const url = buildUrl(baseUrl, path, params)
    const authHeaders = getAuthHeader()

    const response = await fetch(url, {
      ...fetchOptions,
      headers: {
        'Content-Type': 'application/json',
        ...authHeaders,
        ...headers,
      },
    })

    if (!response.ok) {
      const error: ApiError = await response.json().catch(() => ({
        timestamp: new Date().toISOString(),
        status: response.status,
        code: 'UNKNOWN_ERROR',
        message: response.statusText,
        path: url,
      }))
      throw new ApiErrorException(error)
    }

    if (response.status === 204) return undefined as T
    return response.json()
  }

  const get = <T>(path: string, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'GET' })

  const post = <T>(path: string, body: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'POST', body: JSON.stringify(body) })

  const put = <T>(path: string, body: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'PUT', body: JSON.stringify(body) })

  const patch = <T>(path: string, body: unknown, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'PATCH', body: JSON.stringify(body) })

  const del = <T>(path: string, options?: RequestOptions) =>
    request<T>(path, { ...options, method: 'DELETE' })

  const getPaginated = <T>(
    path: string,
    page = 0,
    size = 20,
    options?: RequestOptions
  ) => get<PaginatedResponse<T>>(path, {
    ...options,
    params: { page, size, ...options?.params },
  })

  return { get, post, put, patch, delete: del, getPaginated, request }
}

class ApiErrorException extends Error {
  constructor(public error: ApiError) {
    super(error.message)
    this.name = 'ApiErrorException'
  }
}

export const isApiError = (error: unknown): error is ApiErrorException => {
  return error instanceof ApiErrorException
}

export const getErrorCode = (error: unknown): string | null => {
  if (isApiError(error)) return error.error.code
  return null
}