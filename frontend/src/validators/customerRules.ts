import type { FormRules } from 'element-plus'

const PHONE_PATTERN = /^[0-9+\-() ]{8,15}$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const TAX_ID_PATTERN = /^\d{8}$/
const ACCOUNT_LAST_FIVE_PATTERN = /^\d{5}$/

export function createCustomerFormRules(): FormRules {
  return {
    name: [{ required: true, message: '請輸入姓名', trigger: 'blur' }],
    phone: [
      {
        validator: (_rule, value, callback) => {
          if (value && !PHONE_PATTERN.test(value)) {
            callback(new Error('手機號碼格式不正確'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    email: [
      {
        validator: (_rule, value, callback) => {
          if (value && !EMAIL_PATTERN.test(value)) {
            callback(new Error('Email 格式不正確'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    taxId: [
      {
        validator: (_rule, value, callback) => {
          if (value && !TAX_ID_PATTERN.test(value)) {
            callback(new Error('統一編號需為 8 碼數字'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    accountLastFive: [
      {
        validator: (_rule, value, callback) => {
          if (value && !ACCOUNT_LAST_FIVE_PATTERN.test(value)) {
            callback(new Error('帳號末五碼需為 5 碼數字'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }
}
