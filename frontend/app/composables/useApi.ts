import type { ApiResponse, PageResult } from '~/types'

let memoryToken: string | null = null

export function setToken(token: string | null) {
  memoryToken = token
}

export function getToken(): string | null {
  return memoryToken
}

export async function apiFetch<T>(path: string, options: any = {}): Promise<T> {
  const config = useRuntimeConfig()
  const headers: Record<string, string> = { ...(options.headers || {}) }
  const token = getToken()
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }
  const response = await $fetch<ApiResponse<T>>(`${config.public.apiBase}/api/v1${path}`, {
    ...options,
    headers
  })
  if (response.code !== 0) {
    throw createError({ statusCode: 400, statusMessage: response.message })
  }
  return response.data
}

export function useApi() {
  return { apiFetch }
}
