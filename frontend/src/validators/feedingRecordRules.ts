import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

interface FeedingRecordFormData {
  fedDate: string
  nextFeedDate: string
}

interface FeedingRuleContext {
  formData: Ref<FeedingRecordFormData>
}

export function createFeedingRecordFormRules(ctx: FeedingRuleContext): FormRules {
  const { formData } = ctx

  return {
    fedDate: [{ required: true, message: '請選擇餵食日期', trigger: 'change' }],
    nextFeedDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && formData.value.fedDate && isDateBefore(value, formData.value.fedDate)) {
            callback(new Error('下次餵食日期不能早於本次餵食日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
