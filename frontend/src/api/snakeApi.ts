import http from './http'
import type { ApiResponse, PageResponse } from './authApi'

export type { ApiResponse, PageResponse }

export interface SnakeData {
  id?: number
  code: string
  speciesId?: number
  speciesCode?: string
  speciesName?: string
  morphZh?: string | null
  morphEn?: string | null
  gender: string          // M / F
  genderLabel?: string    // 公 / 母
  birthDate?: string
  birthYear?: string
  growthStage?: string    // JUVENILE / SUB_ADULT / ADULT / BREEDER
  growthStageLabel?: string // 幼體 / 亞成 / 成體 / 繁殖
  source?: string         // SELF_BRED / VENDOR / EXCHANGE
  sourceLabel?: string    // 自繁 / 廠商 / 交換
  arrivalDate?: string
  departureDate?: string
  status: string          // IN_STOCK / DEAD / SICK / SOLD
  statusLabel?: string    // 在庫 / 死亡 / 生病 / 售出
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
  feedIntervalDays?: number // 餵食間隔天數（來自 feeding_rules）
  lastFedFeederNames?: string      // 上次餵食飼料名稱（多種以頓號分隔）
  lastFedFeederProductId?: number  // 單一飼料時才有值，多種時為 null
}

export const snakeApi = {
  getAllSnakes(page = 0, size = 20, statuses?: string[]): Promise<ApiResponse<PageResponse<SnakeData>>> {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    statuses?.forEach(s => params.append('statuses', s))
    return http.get(`/snakes?${params.toString()}`)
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
