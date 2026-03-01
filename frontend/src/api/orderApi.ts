import http from './http'
import type { ApiResponse } from './authApi'

export type { ApiResponse }

export interface OrderItemData {
  id?: number
  orderId?: number
  snakeId: number
  snakeCode?: string
  snakeMorph?: string
  originalPrice: number
  discountAmount?: number
  discountNotes?: string
  actualPrice: number
  status?: string
  statusLabel?: string
  returnReason?: string
  returnReasonLabel?: string
  returnNotes?: string
  createdAt?: string
  updatedAt?: string
}

export interface OrderData {
  id?: number
  customerId: number
  customerName?: string
  orderDate: string
  deliveryMethod: string
  deliveryMethodLabel?: string
  orderStatus?: string
  paymentStatus?: string
  paymentMethod?: string
  paymentMethodLabel?: string
  subtotal?: number
  discountAmount?: number
  discountNotes?: string
  totalAmount?: number
  depositAmount?: number
  depositPaidDate?: string
  balanceAmount?: number
  balancePaidDate?: string
  trackingNumber?: string
  shippedDate?: string
  deliveredDate?: string
  refundAmount?: number
  refundDate?: string
  refundNotes?: string
  paymentNotes?: string
  notes?: string
  items?: OrderItemData[]
  createdAt?: string
  updatedAt?: string
}

export const orderApi = {
  getAllOrders(): Promise<ApiResponse<OrderData[]>> {
    return http.get('/orders')
  },

  getOrdersByCustomerId(customerId: number): Promise<ApiResponse<OrderData[]>> {
    return http.get(`/customers/${customerId}/orders`)
  },

  getOrderById(id: number): Promise<ApiResponse<OrderData>> {
    return http.get(`/orders/${id}`)
  },

  createOrder(data: OrderData): Promise<ApiResponse<OrderData>> {
    return http.post('/orders', data)
  },

  updateOrder(id: number, data: OrderData): Promise<ApiResponse<OrderData>> {
    return http.put(`/orders/${id}`, data)
  },

  deleteOrder(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/orders/${id}`)
  },

  addOrderItem(orderId: number, data: OrderItemData): Promise<ApiResponse<OrderItemData>> {
    return http.post(`/orders/${orderId}/items`, data)
  },

  returnOrderItem(orderId: number, itemId: number, returnReason: string, returnNotes?: string): Promise<ApiResponse<void>> {
    return http.post(`/orders/${orderId}/items/${itemId}/return`, { returnReason, returnNotes })
  },

  exchangeOrderItem(orderId: number, itemId: number, newSnakeId: number): Promise<ApiResponse<void>> {
    return http.post(`/orders/${orderId}/items/${itemId}/exchange`, { snakeId: newSnakeId })
  },

  deleteOrderItem(orderId: number, itemId: number): Promise<ApiResponse<void>> {
    return http.delete(`/orders/${orderId}/items/${itemId}`)
  }
}

export default orderApi
