import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

interface OrderLogisticsFormData {
  shippedDate?: string | null
  deliveredDate?: string | null
}

interface OrderLogisticsRuleContext {
  formData: Ref<OrderLogisticsFormData>
}

export function createOrderLogisticsFormRules(ctx: OrderLogisticsRuleContext): FormRules {
  const { formData } = ctx

  return {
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
