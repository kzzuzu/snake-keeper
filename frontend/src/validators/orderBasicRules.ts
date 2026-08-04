import type { FormRules } from 'element-plus'

export function createOrderBasicFormRules(): FormRules {
  return {
    orderDate: [{ required: true, message: '請選擇訂單日期', trigger: 'change' }],
    deliveryMethod: [{ required: true, message: '請選擇配送方式', trigger: 'change' }],
    orderStatus: [{ required: true, message: '請選擇訂單狀態', trigger: 'change' }]
  }
}
