import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

const KURONEKO_TRACKING_NUMBER_PATTERN = /^\d{12}$/

interface OrderLogisticsFormData {
  deliveryMethod?: string | null
  trackingNumber?: string | null
  shippedDate?: string | null
  deliveredDate?: string | null
}

interface OrderLogisticsRuleContext {
  formData: Ref<OrderLogisticsFormData>
}

export function createOrderLogisticsFormRules(ctx: OrderLogisticsRuleContext): FormRules {
  const { formData } = ctx

  return {
    trackingNumber: [
      {
        validator: (_rule, value, callback) => {
          const deliveryMethod = formData.value.deliveryMethod
          if (deliveryMethod !== 'KURONEKO' && deliveryMethod !== 'AIR') {
            callback()
            return
          }
          if (!value) {
            callback(new Error('請輸入物流單號'))
            return
          }
          if (deliveryMethod === 'KURONEKO' && !KURONEKO_TRACKING_NUMBER_PATTERN.test(value)) {
            callback(new Error('黑貓物流單號需為 12 碼數字'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    deliveredDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && formData.value.shippedDate && isDateBefore(value, formData.value.shippedDate)) {
            callback(new Error('送達日期不能早於出貨日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
