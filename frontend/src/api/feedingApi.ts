import http from './http'
import type { ApiResponse, PageResponse } from './authApi'

export type { ApiResponse, PageResponse }

export interface FeedingRecordItem {
  id: number
  fedDate: string
  foodType: string
  quantity: number
  cost: number
  result: string
  notes?: string
}

export interface FeederProduct {
  id: number
  name: string
  packageQty: number
  packagePrice: number
  unitPrice: number
}

export interface CreateFeedingRecordRequest {
  snakeId: number
  fedDate: string
  result: string   // ATE | REFUSED | SKIPPED_SHEDDING | SKIPPED_BREEDING
  nextFeedDate?: string
  notes?: string
  items?: Array<{ itemId?: number; feederProductId: number; quantity: number }>
}

export interface FeedingRecordDetail {
  id: number
  feedingRecordItemId: number | null
  feederProductId: number | null
  snakeCode: string
  gender: string
  species: string
  morph: string | null
  growthStage: string
  fedDate: string
  foodType: string
  quantity: number
  cost: number | null
  result: string
  notes: string
}

export const feedingApi = {
  // 根據蛇隻 ID 查詢餵食記錄（最近N筆）
  getRecentFeedingRecords(snakeId: number, limit: number = 10): Promise<ApiResponse<FeedingRecordItem[]>> {
    return http.get(`/feeding-records/snake/${snakeId}/recent?limit=${limit}`)
  },

  // 根據蛇隻 ID 查詢所有餵食記錄
  getAllFeedingRecords(snakeId: number): Promise<ApiResponse<FeedingRecordItem[]>> {
    return http.get(`/feeding-records/snake/${snakeId}`)
  },

  // 建立餵食記錄
  createFeedingRecord(data: CreateFeedingRecordRequest): Promise<ApiResponse<void>> {
    return http.post('/feeding-records', data)
  },

  // 查詢所有餵食記錄（所有蛇隻）
  getAllRecords(page = 0, size = 20): Promise<ApiResponse<PageResponse<FeedingRecordDetail>>> {
    return http.get(`/feeding-records?page=${page}&size=${size}`)
  },

  // 更新餵食記錄
  updateFeedingRecord(id: number, data: Partial<CreateFeedingRecordRequest>): Promise<ApiResponse<void>> {
    return http.put(`/feeding-records/${id}`, data)
  },

  // 刪除餵食記錄
  deleteFeedingRecord(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/feeding-records/${id}`)
  },

  // 查詢所有飼料品項
  getFeederProducts(): Promise<ApiResponse<FeederProduct[]>> {
    return http.get('/feeder-products')
  }
}

export default feedingApi

