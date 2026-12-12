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
  feedIntervalDays?: number    // 與目前生效週期不同時，存成該蛇的自訂週期
  resetFeedInterval?: boolean  // true：清除自訂週期，回到品種預設
}

// 編輯不帶 snakeId：記錄所屬的蛇隻以資料庫為準
export interface UpdateFeedingRecordRequest {
  fedDate: string
  result: string
  notes?: string
  items?: Array<{ itemId?: number; feederProductId: number; quantity: number }>
}

// 批次快速記錄中，單一蛇隻的設定
export interface QuickFeedBatchItem {
  snakeId: number
  feedIntervalDays?: number    // 與目前生效週期不同時存成自訂週期
  resetFeedInterval?: boolean  // true：回到品種預設
}

// 批次快速記錄中，單一蛇隻的結果
export interface QuickFeedResult {
  snakeId: number
  success: boolean
  message: string | null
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

  // 批次快速記錄：每隻蛇照抄各自上一餐，今天、接受，下次餵食＝今天＋各自週期；部分失敗時其他照存
  quickFeedBatch(items: QuickFeedBatchItem[]): Promise<ApiResponse<QuickFeedResult[]>> {
    return http.post('/feeding-records/quick-batch', { items })
  },

  // 查詢所有餵食記錄（所有蛇隻）
  getAllRecords(page = 0, size = 20, snakeCode?: string): Promise<ApiResponse<PageResponse<FeedingRecordDetail>>> {
    const q = snakeCode ? `&snakeCode=${encodeURIComponent(snakeCode)}` : ''
    return http.get(`/feeding-records?page=${page}&size=${size}${q}`)
  },

  // 更新餵食記錄
  updateFeedingRecord(id: number, data: UpdateFeedingRecordRequest): Promise<ApiResponse<void>> {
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

