import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'

interface FeedRecordFormData {
  result: string
  feederProductId: number | null
  quantity: number | null
}

interface FeedRecordRuleContext {
  formData: Ref<FeedRecordFormData>
}

export function createFeedRecordFormRules(ctx: FeedRecordRuleContext): FormRules {
  const { formData } = ctx

  return {
    fedDate: [{ required: true, message: '請選擇餵食日期', trigger: 'change' }],
    feederProductId: [
      {
        validator: (_rule, value, callback) => {
          if (formData.value.result === '接受' && !value) {
            callback(new Error('請選擇飼料'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    quantity: [
      {
        validator: (_rule, value, callback) => {
          if (formData.value.result === '接受') {
            if (value === null || value === undefined || value === '') {
              callback(new Error('請輸入數量'))
              return
            }
            if (!Number.isInteger(value) || value < 1 || value > 20) {
              callback(new Error('數量須為 1~20 的整數'))
              return
            }
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }
}
