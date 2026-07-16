import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, fetchMe } from '@/api/auth'

const TOKEN_KEY = 'lp_token'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function setToken(value) {
    token.value = value || ''
    if (value) {
      localStorage.setItem(TOKEN_KEY, value)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  }

  async function login(username, password) {
    const res = await loginApi({ username, password })
    setToken(res.data.token)
    user.value = res.data.user
    return user.value
  }

  async function loadProfile() {
    if (!token.value) {
      user.value = null
      return null
    }
    const res = await fetchMe()
    user.value = res.data
    return user.value
  }

  function clear() {
    setToken('')
    user.value = null
  }

  function logout() {
    clear()
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    login,
    loadProfile,
    clear,
    logout
  }
})
