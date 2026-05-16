import http from './http'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginData {
  token: string
  username: string
  displayName: string
  role: string
  expiresIn: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  total: number
  totalPages: number
}

export const authApi = {
  login(data: LoginRequest): Promise<ApiResponse<LoginData>> {
    return http.post('/auth/login', data)
  },

  refresh(): Promise<ApiResponse<LoginData>> {
    return http.post('/auth/refresh')
  },

  logout(): Promise<ApiResponse<void>> {
    return http.post('/auth/logout')
  }
}

export default authApi
