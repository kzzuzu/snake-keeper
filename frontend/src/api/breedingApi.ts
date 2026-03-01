import http from './http'
import type { ApiResponse } from './authApi'

export type { ApiResponse }

export interface BreedingRecord {
  id?: number
  maleSnakeId?: number
  maleSnakeCode?: string
  femaleSnakeId?: number
  femaleSnakeCode?: string
  breedingStartDate?: string
  breedingEndDate?: string
  batchCode?: string
  eggLayingDate?: string
  hatchingDate?: string
  eggCount?: number | null
  survivalCount?: number | null
  notes?: string
}

export const breedingApi = {
  getAll(): Promise<ApiResponse<BreedingRecord[]>> {
    return http.get('/breeding-records')
  },

  getByFemaleSnakeId(snakeId: number): Promise<ApiResponse<BreedingRecord[]>> {
    return http.get(`/breeding-records/by-female/${snakeId}`)
  },

  create(data: BreedingRecord): Promise<ApiResponse<BreedingRecord>> {
    return http.post('/breeding-records', data)
  },

  update(id: number, data: BreedingRecord): Promise<ApiResponse<BreedingRecord>> {
    return http.put(`/breeding-records/${id}`, data)
  },

  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/breeding-records/${id}`)
  }
}

export default breedingApi
