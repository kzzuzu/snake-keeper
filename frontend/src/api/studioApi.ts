import http from './http'
import type { ApiResponse } from './authApi'

export interface StudioData {
  id: number
  name: string
}

export const studioApi = {
  getAllStudios(): Promise<ApiResponse<StudioData[]>> {
    return http.get('/studios')
  }
}

export default studioApi

