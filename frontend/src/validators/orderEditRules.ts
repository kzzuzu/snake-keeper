import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'

interface OrderEditFormData {
  subtotal?: number | null
  discountAmount?: number | null
  totalAmount?: number | null
  depositAmount?: number | null
}

interface OrderEditRuleContext {
  formData: Ref<OrderEditFormData>
}

const nonNegativeRule = (message: string) => ({
  validator: (_rule: unknown, value: number | null | undefined, callback: (error?: Error) => void) => {
    if (value !== null && value !== undefined && Number(value) < 0) {
      callback(new Error(message))
      return
    }
    callback()
  },
  trigger: 'blur' as const
})

export function createOrderEditFormRules(ctx: OrderEditRuleContext): FormRules {
  const { formData } = ctx

  return {
    customerId: [{ required: true, message: '請選擇客戶', trigger: 'change' }],
    orderDate: [{ required: true, message: '請選擇訂單日期', trigger: 'change' }],
    deliveryMethod: [{ required: true, message: '請選擇配送方式', trigger: 'change' }],
    paymentMethod: [{ required: true, message: '請選擇付款方式', trigger: 'change' }],
    orderStatus: [{ required: true, message: '請選擇訂單狀態', trigger: 'change' }],
    paymentStatus: [{ required: true, message: '請選擇付款狀態', trigger: 'change' }],
    subtotal: [nonNegativeRule('原價合計不能為負數')],
    discountAmount: [nonNegativeRule('整筆折扣不能為負數')],
    totalAmount: [nonNegativeRule('總金額不能為負數')],
    depositAmount: [
      nonNegativeRule('訂金金額不能為負數'),
      {
        validator: (_rule, value, callback) => {
          const totalAmount = formData.value.totalAmount
          if (value !== null && value !== undefined && totalAmount !== null && totalAmount !== undefined && Number(value) > Number(totalAmount)) {
            callback(new Error('訂金金額不能超過總金額'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }
}
