import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const http = axios.create({
    baseURL: '/api',
    timeout: 10000,
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json'
    }
})

let _accessToken: string | null = null

export function setAccessToken(token: string | null) {
    _accessToken = token
}

http.interceptors.request.use(
    (config) => {
        if (_accessToken) {
            config.headers.Authorization = `Bearer ${_accessToken}`
        }
        return config
    },
    (error) => Promise.reject(error)
)

http.interceptors.response.use(
    (response) => response.data,
    async (error) => {
        const originalRequest = error.config
        const isAuthUrl = ['/auth/refresh', '/auth/login'].includes(originalRequest.url)

        if (error.response?.status === 401 && !originalRequest._retry && !isAuthUrl) {
            originalRequest._retry = true

            const { useAuthStore } = await import('@/stores/auth')
            const authStore = useAuthStore()
            const success = await authStore.tryRefresh()

            if (success) {
                originalRequest.headers.Authorization = `Bearer ${authStore.token}`
                return http(originalRequest)
            }

            authStore.clearAuth()
            router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
            return Promise.reject(error)
        }

        if (error.response?.status === 400) {
            const body = error.response.data
            const fieldErrors = body?.data
            if (fieldErrors && typeof fieldErrors === 'object' && !Array.isArray(fieldErrors)) {
                const messages = Object.values(fieldErrors as Record<string, string>).join('、')
                ElMessage.error(messages)
            } else if (body?.message) {
                ElMessage.error(body.message)
            }
        }

        return Promise.reject(error)
    }
)

export default http
