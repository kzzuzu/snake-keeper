import type { FormRules } from 'element-plus'

const PHONE_PATTERN = /^[0-9+\-() ]{8,15}$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const TAX_ID_PATTERN = /^\d{8}$/
const ACCOUNT_LAST_FIVE_PATTERN = /^\d{5}$/
const POSTAL_CODE_PATTERN = /^\d{3}(\d{3})?$/

const TAX_ID_WEIGHTS = [1, 2, 1, 2, 1, 2, 4, 1]

function isValidTaxId(taxId: string): boolean {
  let sum = 0
  for (let i = 0; i < 8; i++) {
    const product = Number(taxId[i]) * TAX_ID_WEIGHTS[i]!
    sum += Math.floor(product / 10) + (product % 10)
  }
  if (sum % 10 === 0) {
    return true
  }
  // 第 7 碼（index 6）為 7 時，7*4=28 的十位個位相加會產生「10」這個唯一的雙位數例外，
  // 使總和多算了 9；用 +1 抵銷（-9 與 +1 對 10 取餘同義）
  return taxId[6] === '7' && (sum + 1) % 10 === 0
}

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
          if (!value) {
            callback()
            return
          }
          if (!TAX_ID_PATTERN.test(value)) {
            callback(new Error('統一編號需為 8 碼數字'))
            return
          }
          if (!isValidTaxId(value)) {
            callback(new Error('統一編號檢查碼不正確'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    postalCode: [
      {
        validator: (_rule, value, callback) => {
          if (value && !POSTAL_CODE_PATTERN.test(value)) {
            callback(new Error('郵遞區號需為 3 碼或 6 碼數字'))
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
