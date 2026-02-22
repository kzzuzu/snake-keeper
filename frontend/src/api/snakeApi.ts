import http from './http'
import type { ApiResponse } from './authApi'

export type { ApiResponse }

export interface SnakeData {
  id?: number
  code: string
  speciesId?: number
  speciesName?: string
  morphZh?: string
  morphEn?: string
  gender: string          // M / F
  birthDate?: string
  birthYear?: string
  growthStage?: string    // JUVENILE / SUB_ADULT / ADULT / BREEDER
  source?: string         // SELF_BRED / VENDOR / EXCHANGE
  arrivalDate?: string
  departureDate?: string
  status: string          // IN_STOCK / DEAD / SICK / SOLD
  acquisitionCost?: number
  salePrice?: number
  intendedUse?: string
  fatherId?: number
  fatherCode?: string
  motherId?: number
  motherCode?: string
  notes?: string
  studioId?: number
  studioName?: string
  lastFedDate?: string
  nextFeedDate?: string
  lastSupplyDate?: string   // 最後耗材更新日期
  vetNotes?: string         // 獸醫備註
}

export const snakeApi = {
  getAllSnakes(): Promise<ApiResponse<SnakeData[]>> {
    return http.get('/snakes')
  },

  getSnakeByCode(code: string): Promise<ApiResponse<SnakeData>> {
    return http.get(`/snakes/code/${code}`)
  },

  getAllCodes(): Promise<ApiResponse<string[]>> {
    return http.get('/snakes/codes')
  },

  createSnake(data: SnakeData): Promise<ApiResponse<SnakeData>> {
    return http.post('/snakes', data)
  },

  updateSnake(id: number, data: SnakeData): Promise<ApiResponse<SnakeData>> {
    return http.put(`/snakes/${id}`, data)
  },

  deleteSnake(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/snakes/${id}`)
  }
}

export default snakeApi
