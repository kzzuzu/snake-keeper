import http from './http'
import type { ApiResponse } from './authApi'

export type { ApiResponse }

export interface SpeciesData {
  id: number
  code: string
  nameZh: string
  nameEn: string
}

export const speciesApi = {
  // 查詢所有品種
  getAllSpecies(): Promise<ApiResponse<SpeciesData[]>> {
    return http.get('/species')
  }
}

export default speciesApi

