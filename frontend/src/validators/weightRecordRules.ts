import type { FormRules } from 'element-plus'

export function createWeightRecordFormRules(): FormRules {
  return {
    weighedDate: [{ required: true, message: '請選擇記錄日期', trigger: 'change' }],
    weightG: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback(new Error('請輸入體重'))
            return
          }
          if (Number(value) <= 0) {
            callback(new Error('體重必須大於 0'))
            return
          }
          if (!/^\d+(\.\d)?$/.test(String(value).trim())) {
            callback(new Error('體重最多到小數點後一位'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }
}
