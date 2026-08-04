import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'

interface HealthRecordFormData {
  hasVetVisit: boolean
  consultationDate: string
  consultationCost: number
}

interface HealthRecordRuleContext {
  formData: Ref<HealthRecordFormData>
}

export function createHealthRecordFormRules(ctx: HealthRecordRuleContext): FormRules {
  const { formData } = ctx

  return {
    recordDate: [{ required: true, message: '請選擇記錄日期', trigger: 'change' }],
    type: [{ required: true, message: '請選擇類型', trigger: 'change' }],
    consultationDate: [
      {
        validator: (_rule, value, callback) => {
          if (formData.value.hasVetVisit && !value) {
            callback(new Error('請填寫看診日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    consultationCost: [
      {
        validator: (_rule, value, callback) => {
          if (formData.value.hasVetVisit) {
            if (value === null || value === undefined) {
              callback(new Error('請填寫看診金額'))
              return
            }
            if (value < 0) {
              callback(new Error('看診金額不能為負數'))
              return
            }
            if (!Number.isInteger(Number(value))) {
              callback(new Error('看診金額須為整數'))
              return
            }
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
