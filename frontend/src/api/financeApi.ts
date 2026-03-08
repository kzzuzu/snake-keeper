import http from './http'
import type { ApiResponse } from './authApi'

export interface OrderSummaryItem {
  id: number
  orderDate: string
  customerName: string
  orderStatus: string
  orderStatusLabel: string
  totalAmount: number
}

export interface ExpenseCategoryItem {
  categoryKey: string
  categoryLabel: string
  count: number
  amount: number
}

export interface MonthlyFinanceData {
  month: string
  totalRevenue: number
  totalExpense: number
  netProfit: number
  profitMargin: number
  orders: OrderSummaryItem[]
  expenseByCategory: ExpenseCategoryItem[]
}

export interface MonthTrendRow {
  month: string
  feed: number
  equipment: number
  medical: number
  water: number
  electricity: number
  consumable: number
  snakeAcquisition: number
  other: number
  revenue: number
  profit: number
}

export interface YearlyFinanceData {
  year: string
  totalRevenue: number
  totalExpense: number
  netProfit: number
  profitMargin: number
  monthlyTrend: MonthTrendRow[]
}

export interface FeedingCostItem {
  fedDate: string
  foodType: string
  quantity: number
  cost: number
}

export interface MedicalCostItem {
  recordDate: string
  description: string
  cost: number
}

export interface SnakeProfitLossData {
  acquisitionCost: number
  feedCost: number
  medicalCost: number
  salePrice: number
  grossProfit: number
  orderId: number | null
  customerName: string | null
  feedingRecords: FeedingCostItem[]
  medicalRecords: MedicalCostItem[]
}

export const financeApi = {
  getMonthly(month: string): Promise<ApiResponse<MonthlyFinanceData>> {
    return http.get(`/finance/monthly?month=${month}`)
  },
  getYearly(year: string): Promise<ApiResponse<YearlyFinanceData>> {
    return http.get(`/finance/yearly?year=${year}`)
  },
  getSnakeProfitLoss(snakeId: number): Promise<ApiResponse<SnakeProfitLossData>> {
    return http.get(`/finance/snake/${snakeId}`)
  }
}
