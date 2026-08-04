import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'

interface OrderRefundFormData {
  refundAmount?: number | null
}

interface OrderRefundRuleContext {
  formData: Ref<OrderRefundFormData>
}

export function createOrderRefundFormRules(ctx: OrderRefundRuleContext): FormRules {
  const { formData } = ctx

  return {
    refundAmount: [
      {
        validator: (_rule, value, callback) => {
          if (value !== null && value !== undefined && Number(value) < 0) {
            callback(new Error('退款金額不能為負數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    refundDate: [
      {
        validator: (_rule, value, callback) => {
          if (!value && Number(formData.value.refundAmount ?? 0) > 0) {
            callback(new Error('有退款金額時請填寫退款日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
