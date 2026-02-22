import http from './http'
import type { ApiResponse } from './authApi'

// ── 體重記錄 ──────────────────────────────────────────────────────
export interface WeightRecordItem {
  id: number
  snakeId: number
  weighedDate: string
  weightG: number
  weighTiming: 'PRE_FEED' | 'POST_FEED' | 'UNSPECIFIED'
  notes: string
}

// ── 蛻皮記錄 ──────────────────────────────────────────────────────
export interface SheddingRecordItem {
  id: number
  snakeId: number
  shedDate: string
  bluePhaseStartDate: string | null
  status: 'COMPLETE' | 'PARTIAL' | 'ASSISTED'
  notes: string
}

// ── 健康記錄 ──────────────────────────────────────────────────────
export interface HealthRecordItem {
  id: number
  snakeId: number
  recordDate: string
  type: 'ILLNESS' | 'INJURY' | 'PARASITE' | 'CHECKUP' | 'OTHER'
  description: string
  treatment: string
  vetVisited: boolean
  vetNotes: string
  status: 'ONGOING' | 'RESOLVED'
  notes: string
}

// ── API ──────────────────────────────────────────────────────────
export const weightRecordApi = {
  getBySnakeId(snakeId: number): Promise<ApiResponse<WeightRecordItem[]>> {
    return http.get(`/weight-records/snake/${snakeId}`)
  },
  create(data: Omit<WeightRecordItem, 'id'>): Promise<ApiResponse<WeightRecordItem>> {
    return http.post('/weight-records', data)
  },
  update(id: number, data: Partial<WeightRecordItem>): Promise<ApiResponse<WeightRecordItem>> {
    return http.put(`/weight-records/${id}`, data)
  },
  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/weight-records/${id}`)
  }
}

export const sheddingRecordApi = {
  getBySnakeId(snakeId: number): Promise<ApiResponse<SheddingRecordItem[]>> {
    return http.get(`/shedding-records/snake/${snakeId}`)
  },
  create(data: Omit<SheddingRecordItem, 'id'>): Promise<ApiResponse<SheddingRecordItem>> {
    return http.post('/shedding-records', data)
  },
  update(id: number, data: Partial<SheddingRecordItem>): Promise<ApiResponse<SheddingRecordItem>> {
    return http.put(`/shedding-records/${id}`, data)
  },
  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/shedding-records/${id}`)
  }
}

export const healthRecordApi = {
  getBySnakeId(snakeId: number): Promise<ApiResponse<HealthRecordItem[]>> {
    return http.get(`/health-records/snake/${snakeId}`)
  },
  create(data: Omit<HealthRecordItem, 'id'>): Promise<ApiResponse<HealthRecordItem>> {
    return http.post('/health-records', data)
  },
  update(id: number, data: Partial<HealthRecordItem>): Promise<ApiResponse<HealthRecordItem>> {
    return http.put(`/health-records/${id}`, data)
  },
  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/health-records/${id}`)
  }
}
