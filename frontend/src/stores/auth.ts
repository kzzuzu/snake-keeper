import { ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api/authApi'
import { setAccessToken } from '@/api/http'

export const useAuthStore = defineStore('auth', () => {
    const token = ref<string | null>(null)
    const username = ref<string | null>(null)
    const displayName = ref<string | null>(null)
    const role = ref<string | null>(null)

    function setAuth(t: string, u: string, d: string, r: string) {
        token.value = t
        username.value = u
        displayName.value = d
        role.value = r
        setAccessToken(t)
    }

    function clearAuth() {
        token.value = null
        username.value = null
        displayName.value = null
        role.value = null
        setAccessToken(null)
    }

    async function tryRefresh(): Promise<boolean> {
        try {
            const res = await authApi.refresh()
            if (res.code === 200) {
                const { token: t, username: u, displayName: d, role: r } = res.data
                setAuth(t, u, d, r)
                return true
            }
            return false
        } catch {
            return false
        }
    }

    const isLoggedIn = () => !!token.value

    return { token, username, displayName, role, setAuth, clearAuth, isLoggedIn, tryRefresh }
})
