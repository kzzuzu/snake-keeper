import http from './http'
import type { ApiResponse, PageResponse } from './authApi'

export type { ApiResponse, PageResponse }

export interface OrderItemData {
  id?: number
  orderId?: number
  snakeId: number | null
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
  customerId: number | null
  customerName?: string
  orderDate: string
  deliveryMethod: string
  deliveryMethodLabel?: string
  orderStatus?: string
  orderStatusLabel?: string
  paymentStatus?: string
  paymentStatusLabel?: string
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
  refundDirection?: string
  refundDirectionLabel?: string
  refundDate?: string
  refundNotes?: string
  bank?: string
  accountLastFive?: string
  paymentNotes?: string
  notes?: string
  items?: OrderItemData[]
  createdAt?: string
  updatedAt?: string
}

export const orderApi = {
  getAllOrders(page = 0, size = 20, orderStatus?: string, customerId?: number | null): Promise<ApiResponse<PageResponse<OrderData>>> {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    if (orderStatus) params.append('orderStatus', orderStatus)
    if (customerId) params.append('customerId', String(customerId))
    return http.get(`/orders?${params}`)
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

  updateBasicInfo(id: number, data: Partial<OrderData>): Promise<ApiResponse<OrderData>> {
    return http.put(`/orders/${id}/basic`, data)
  },

  updatePaymentInfo(id: number, data: Partial<OrderData>): Promise<ApiResponse<OrderData>> {
    return http.put(`/orders/${id}/payment`, data)
  },

  updateLogisticsInfo(id: number, data: Partial<OrderData>): Promise<ApiResponse<OrderData>> {
    return http.put(`/orders/${id}/logistics`, data)
  },

  updateRefundInfo(id: number, data: Partial<OrderData>): Promise<ApiResponse<OrderData>> {
    return http.put(`/orders/${id}/refund`, data)
  },

  cancelOrder(id: number, snakeStatuses: Record<number, string>): Promise<ApiResponse<void>> {
    return http.post(`/orders/${id}/cancel`, snakeStatuses)
  },

  deleteOrder(id: number, snakeStatuses?: Record<number, string>): Promise<ApiResponse<void>> {
    return http.delete(`/orders/${id}`, { data: snakeStatuses })
  },

  addOrderItem(orderId: number, data: OrderItemData): Promise<ApiResponse<OrderItemData>> {
    return http.post(`/orders/${orderId}/items`, data)
  },

  returnOrderItem(orderId: number, itemId: number, returnReason: string, returnNotes?: string): Promise<ApiResponse<void>> {
    return http.post(`/orders/${orderId}/items/${itemId}/return`, { returnReason, returnNotes })
  },

  updateOrderItem(orderId: number, itemId: number, data: Partial<OrderItemData>): Promise<ApiResponse<void>> {
    return http.put(`/orders/${orderId}/items/${itemId}`, data)
  },

  deleteOrderItem(orderId: number, itemId: number): Promise<ApiResponse<void>> {
    return http.delete(`/orders/${orderId}/items/${itemId}`)
  }
}

export default orderApi
