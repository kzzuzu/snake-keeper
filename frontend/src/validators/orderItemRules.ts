import type { FormRules } from 'element-plus'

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

export function createOrderEditItemFormRules(): FormRules {
  return {
    originalPrice: [
      { required: true, message: '請輸入原價', trigger: 'blur' },
      nonNegativeRule('原價不能為負數')
    ],
    discountAmount: [nonNegativeRule('品項折扣不能為負數')],
    actualPrice: [{ required: true, message: '請輸入實際售價', trigger: 'blur' }]
  }
}

export function createOrderReturnFormRules(): FormRules {
  return {
    returnReason: [{ required: true, message: '請選擇退貨原因', trigger: 'change' }]
  }
}
