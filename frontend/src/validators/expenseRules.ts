import type { FormRules } from 'element-plus'

export function createExpenseFormRules(): FormRules {
  return {
    expenseDate: [{ required: true, message: '請選擇日期', trigger: 'change' }],
    category:    [{ required: true, message: '請選擇類別', trigger: 'change' }],
    description: [{ required: true, message: '請填寫說明', trigger: 'blur' }],
    amount: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback(new Error('請輸入金額'))
            return
          }
          if (Number(value) <= 0) {
            callback(new Error('金額需大於 0'))
            return
          }
          if (!Number.isInteger(Number(value))) {
            callback(new Error('金額須為整數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
  }
}
