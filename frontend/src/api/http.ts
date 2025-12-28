import axios from 'axios'

// 建立 axios 實例
const http = axios.create({
  baseURL: '/api', // 所有請求都會加上 /api 前綴
  timeout: 10000, // 請求超時時間 10 秒
  headers: {
    'Content-Type': 'application/json'
  }
})

// 請求攔截器（可以在這裡加入認證 token 等）
http.interceptors.request.use(
  (config) => {
    // 未來可以在這裡加入 JWT token
    // const token = localStorage.getItem('token')
    // if (token) {
    //   config.headers.Authorization = `Bearer ${token}`
    // }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 回應攔截器（統一處理錯誤）
http.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    // 統一錯誤處理
    if (error.response) {
      switch (error.response.status) {
        case 401:
          console.error('未授權，請重新登入')
          break
        case 404:
          console.error('請求的資源不存在')
          break
        case 500:
          console.error('伺服器錯誤')
          break
        default:
          console.error(`錯誤：${error.response.status}`)
      }
    } else {
      console.error('網路錯誤，請檢查連線')
    }
    return Promise.reject(error)
  }
)

export default http
