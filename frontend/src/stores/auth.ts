import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const username = ref<string | null>(localStorage.getItem('username'))
  const displayName = ref<string | null>(localStorage.getItem('displayName'))
  const role = ref<string | null>(localStorage.getItem('role'))

  function setAuth(t: string, u: string, d: string, r: string) {
    token.value = t
    username.value = u
    displayName.value = d
    role.value = r
    localStorage.setItem('token', t)
    localStorage.setItem('username', u)
    localStorage.setItem('displayName', d)
    localStorage.setItem('role', r)
  }

  function clearAuth() {
    token.value = null
    username.value = null
    displayName.value = null
    role.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('displayName')
    localStorage.removeItem('role')
  }

  const isLoggedIn = () => !!token.value

  return { token, username, displayName, role, setAuth, clearAuth, isLoggedIn }
})
