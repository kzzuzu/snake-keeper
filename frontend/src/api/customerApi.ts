import http from './http'
import type { ApiResponse, PageResponse } from './authApi'

export type { ApiResponse, PageResponse }

export interface CustomerData {
  id?: number
  name: string
  gender?: string           // MALE / FEMALE / OTHER
  genderLabel?: string      // 男 / 女 / 其他
  birthday?: string
  phone: string
  email?: string
  country?: string
  address?: string
  postalCode?: string
  taxId?: string
  preferredDeliveryTime?: string
  customerType?: string
  customerLevel?: string
  blacklisted?: boolean
  bank?: string
  accountLastFive?: string
  notes?: string
  createdAt?: string
  updatedAt?: string
}

export const customerApi = {
  getAllCustomers(page = 0, size = 20, keyword?: string): Promise<ApiResponse<PageResponse<CustomerData>>> {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    if (keyword) params.append('keyword', keyword)
    return http.get(`/customers?${params}`)
  },

  getCustomerById(id: number): Promise<ApiResponse<CustomerData>> {
    return http.get(`/customers/${id}`)
  },

  createCustomer(data: CustomerData): Promise<ApiResponse<CustomerData>> {
    return http.post('/customers', data)
  },

  updateCustomer(id: number, data: CustomerData): Promise<ApiResponse<CustomerData>> {
    return http.put(`/customers/${id}`, data)
  },

  deleteCustomer(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/customers/${id}`)
  }
}

export default customerApi
