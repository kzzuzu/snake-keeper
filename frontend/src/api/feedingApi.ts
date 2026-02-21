import http from './http'
import type { ApiResponse } from './authApi'

export type { ApiResponse }

export interface FeedingRecordItem {
  id: number
  fedDate: string
  foodType: string
  quantity: number
  cost: number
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
  }
}

export default feedingApi

