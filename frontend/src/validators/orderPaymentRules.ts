import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

const ACCOUNT_LAST_FIVE_PATTERN = /^\d{5}$/

interface OrderPaymentFormData {
  paymentStatus: string
  accountLastFive?: string | null
  discountAmount?: number | null
  depositAmount?: number | null
  depositPaidDate?: string | null
  balancePaidDate?: string | null
}

interface OrderPaymentRuleContext {
  formData: Ref<OrderPaymentFormData>
  totalAmount: Ref<number>
  orderDate?: Ref<string | null | undefined>
}

export function createOrderPaymentFormRules(ctx: OrderPaymentRuleContext): FormRules {
  const { formData, totalAmount, orderDate } = ctx

  return {
    paymentStatus: [{ required: true, message: '請選擇付款狀態', trigger: 'change' }],
    accountLastFive: [
      {
        validator: (_rule, value, callback) => {
          if (value && !ACCOUNT_LAST_FIVE_PATTERN.test(value)) {
            callback(new Error('帳號末五碼需為 5 碼數字'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    discountAmount: [
      {
        validator: (_rule, value, callback) => {
          if (value !== null && value !== undefined && Number(value) < 0) {
            callback(new Error('整筆折扣不能為負數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    depositAmount: [
      {
        validator: (_rule, value, callback) => {
          if (value !== null && value !== undefined && Number(value) < 0) {
            callback(new Error('訂金金額不能為負數'))
            return
          }
          if (value !== null && value !== undefined && Number(value) > totalAmount.value) {
            callback(new Error('訂金金額不能超過總金額'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    depositPaidDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && orderDate?.value && isDateBefore(value, orderDate.value)) {
            callback(new Error('訂金付款日期不能早於訂單日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    balancePaidDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && orderDate?.value && isDateBefore(value, orderDate.value)) {
            callback(new Error('尾款付款日期不能早於訂單日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
