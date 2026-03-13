import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const http = axios.create({
    baseURL: '/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 請求攔截器：自動附加 JWT token
http.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 回應攔截器：統一錯誤處理
http.interceptors.response.use(
    (response) => {
        return response.data
    },
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('username')
            localStorage.removeItem('role')
            router.push({path: '/login', query: {redirect: router.currentRoute.value.fullPath}})
        } else if (error.response?.status === 400) {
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
