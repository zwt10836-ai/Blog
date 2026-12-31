import { defineStore } from 'pinia'
import type { LoginUser } from '~/types'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<LoginUser | null>(null)
  const token = ref<string | null>(null)
  const ready = ref(false)

  const isAdmin = computed(() => !!user.value?.roles?.includes('ADMIN'))

  function setSession(payload: { accessToken: string; user: LoginUser }) {
    token.value = payload.accessToken
    user.value = payload.user
    setToken(payload.accessToken)
  }

  async function login(username: string, password: string) {
    const config = useRuntimeConfig()
    const res = await $fetch<ApiResponse<{ accessToken: string; user: LoginUser }>>(
      `${config.public.apiBase}/api/v1/auth/login`,
      { method: 'POST', body: { username, password } }
    )
    setSession(res.data)
  }

  async function restore() {
    if (ready.value || token.value) {
      ready.value = true
      return
    }
    try {
      const config = useRuntimeConfig()
      const res = await $fetch<ApiResponse<{ accessToken: string; user: LoginUser }>>(
        `${config.public.apiBase}/api/v1/auth/refresh`,
        { method: 'POST', credentials: 'include' }
      )
      setSession(res.data)
    } catch {
      user.value = null
      token.value = null
    } finally {
      ready.value = true
    }
  }

  async function logout() {
    try {
      const config = useRuntimeConfig()
      await $fetch(`${config.public.apiBase}/api/v1/auth/logout`, { method: 'POST', credentials: 'include' })
    } catch {}
    user.value = null
    token.value = null
    setToken(null)
  }

  return { user, token, ready, isAdmin, login, restore, logout }
})



