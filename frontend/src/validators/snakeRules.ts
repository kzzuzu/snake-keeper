import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import type { SnakeData } from '@/api/snakeApi'
import { isDateBefore, isDateAfterOrEqual } from '@/utils/dateCompare'
import { FEED_INTERVAL_RANGE_MESSAGE, isValidFeedInterval } from '@/validators/feedingRecordRules'

interface SnakeRuleContext {
  formData: Ref<SnakeData>
  // 只有編輯頁（有親代欄位）才需要傳入，用於出生日期交叉驗證
  allSnakes?: Ref<SnakeData[]>
}

export function createSnakeFormRules(ctx: SnakeRuleContext): FormRules {
  const { formData, allSnakes } = ctx

  const rules: FormRules = {
    speciesId: [{ required: true, message: '請選擇品種', trigger: 'change' }],
    gender: [{ required: true, message: '請選擇性別', trigger: 'change' }],
    birthYear: [
      { required: true, message: '請輸入出生年', trigger: 'blur' },
      { pattern: /^\d{2}$/, message: '請輸入兩位數字', trigger: 'blur' }
    ],
    growthStage: [{ required: true, message: '請選擇階段', trigger: 'change' }],
    source: [{ required: true, message: '請選擇來源', trigger: 'change' }],
    arrivalDate: [{ required: true, message: '請選擇到場日期', trigger: 'change' }],
    status: [{ required: true, message: '請選擇目前狀態', trigger: 'change' }],
    departureDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && formData.value.arrivalDate) {
            if (isDateBefore(value, formData.value.arrivalDate)) {
              callback(new Error('離場日期不能早於到場日期'))
              return
            }
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    // 自訂餵食週期：空白代表沿用品種預設
    customFeedIntervalDays: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          if (!isValidFeedInterval(value)) {
            callback(new Error(FEED_INTERVAL_RANGE_MESSAGE))
            return
          }
          callback()
        },
        trigger: ['blur', 'change']
      }
    ],
    acquisitionCost: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          if (Number(value) < 0) {
            callback(new Error('取得成本不能為負數'))
            return
          }
          if (!Number.isInteger(Number(value))) {
            callback(new Error('取得成本須為整數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    salePrice: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          if (Number(value) < 0) {
            callback(new Error('售出價格不能為負數'))
            return
          }
          if (!Number.isInteger(Number(value))) {
            callback(new Error('售出價格須為整數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }

  if (allSnakes) {
    rules.fatherCode = [
      {
        validator: (_rule, value, callback) => {
          if (!value || !formData.value.birthDate) { callback(); return }
          const father = allSnakes.value.find(s => s.code === value)
          if (!father?.birthDate) { callback(); return }
          if (isDateAfterOrEqual(father.birthDate, formData.value.birthDate!)) {
            callback(new Error('父代出生日期必須早於當前蛇隻出生日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
    rules.motherCode = [
      {
        validator: (_rule, value, callback) => {
          if (!value || !formData.value.birthDate) { callback(); return }
          const mother = allSnakes.value.find(s => s.code === value)
          if (!mother?.birthDate) { callback(); return }
          if (isDateAfterOrEqual(mother.birthDate, formData.value.birthDate!)) {
            callback(new Error('母代出生日期必須早於當前蛇隻出生日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }

  return rules
}
