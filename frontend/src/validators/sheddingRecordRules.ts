import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateAfter } from '@/utils/dateCompare'

interface SheddingRecordFormData {
  shedDate: string
  bluePhaseStartDate: string | null
}

interface SheddingRuleContext {
  formData: Ref<SheddingRecordFormData>
}

export function createSheddingRecordFormRules(ctx: SheddingRuleContext): FormRules {
  const { formData } = ctx

  return {
    shedDate: [{ required: true, message: '請選擇蛻皮日期', trigger: 'change' }],
    bluePhaseStartDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && formData.value.shedDate && isDateAfter(value, formData.value.shedDate)) {
            callback(new Error('霧白開始日期不能晚於蛻皮日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
