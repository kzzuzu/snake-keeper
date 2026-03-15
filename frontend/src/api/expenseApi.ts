import http from './http'
import type { ApiResponse } from './authApi'

export interface ExpenseItem {
  id: number
  expenseDate: string
  category: 'FEED' | 'EQUIPMENT' | 'MEDICAL' | 'WATER' | 'ELECTRICITY' | 'CONSUMABLE' | 'SNAKE_PURCHASE' | 'OTHER'
  categoryLabel?: string
  amount: number
  description: string
  healthRecordId?: number | null
  notes?: string
}

export const expenseApi = {
  getAll(): Promise<ApiResponse<ExpenseItem[]>> {
    return http.get('/expenses')
  },
  getById(id: number): Promise<ApiResponse<ExpenseItem>> {
    return http.get(`/expenses/${id}`)
  },
  getByHealthRecordId(healthRecordId: number): Promise<ApiResponse<ExpenseItem>> {
    return http.get(`/expenses/health-record/${healthRecordId}`)
  },
  create(data: Omit<ExpenseItem, 'id'>): Promise<ApiResponse<ExpenseItem>> {
    return http.post('/expenses', data)
  },
  update(id: number, data: Partial<ExpenseItem>): Promise<ApiResponse<ExpenseItem>> {
    return http.put(`/expenses/${id}`, data)
  },
  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/expenses/${id}`)
  }
}

