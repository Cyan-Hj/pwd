import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getMe, login as loginApi, loginByPassword as loginByPasswordApi } from '../api/auth'
import type { LoginResponse, UserProfile } from '../types/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(sessionStorage.getItem('token') || '')
  const profile = ref<UserProfile | null>(null)

  const isLoggedIn = computed(() => Boolean(token.value))
  const role = computed(() => profile.value?.role ?? null)

  function persistAuth(data: LoginResponse) {
    token.value = data.token
    sessionStorage.setItem('token', data.token)
    sessionStorage.setItem('role', data.role)
  }

  async function login(phone: string, code: string) {
    const response = await loginApi(phone, code)
    persistAuth(response.data)
    await fetchMe()
    return response.data
  }

  async function fetchMe() {
    if (!token.value) return null
    const response = await getMe()
    profile.value = response.data
    return response.data
  }

  function defaultRoute() {
    if (!profile.value) return '/login'
    if (profile.value.role === 'PLAYER') return '/player/profile'
    if (profile.value.role === 'BOSS') return '/showcase'
    if (profile.value.role === 'ADMIN' || profile.value.role === 'CUSTOMER_SERVICE') return '/admin/review-hub'
    return '/showcase'
  }

  function logout() {
    token.value = ''
    profile.value = null
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('role')
  }

  async function loginByPassword(phone: string, password: string) {
    const response = await loginByPasswordApi(phone, password)
    persistAuth(response.data)
    await fetchMe()
    return response.data
  }

  return { token, profile, isLoggedIn, role, login, loginByPassword, fetchMe, defaultRoute, logout }
})
