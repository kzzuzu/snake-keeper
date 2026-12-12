import type { FormItemRule, FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

// 餵食週期：1~255 天的整數（後端 DTO 同樣限制）
export const FEED_INTERVAL_RANGE_MESSAGE = '餵食週期須為 1~255 的整數'
export const isValidFeedInterval = (value: unknown): value is number =>
  typeof value === 'number' && Number.isInteger(value) && value >= 1 && value <= 255

interface FoodItem {
  feederProductId: number
  quantity: number
}

interface FeedingRecordFormData {
  result: string
  fedDate: string
  nextFeedDate: string
  foodItems: FoodItem[]
  feedIntervalDays?: number | null
  originalFeedIntervalDays?: number | null  // 開啟視窗時的生效週期；原本就沒有週期的蛇允許留空
}

interface FeedingRuleContext {
  formData: Ref<FeedingRecordFormData>
}

const isValidFeederProductId = (feederProductId: number) => !!feederProductId
const isValidQuantity = (quantity: number) => Number.isInteger(quantity) && quantity >= 1 && quantity <= 20

// 只用來標示紅框，訊息交給外層 foodItems 規則統一顯示（見 el-form-item 的 show-message="false"）
export const foodItemFeederProductIdRules: FormItemRule[] = [
  {
    validator: (_rule, value, callback) => {
      if (!isValidFeederProductId(value)) {
        callback(new Error())
        return
      }
      callback()
    },
    trigger: 'change'
  }
]

export const foodItemQuantityRules: FormItemRule[] = [
  {
    validator: (_rule, value, callback) => {
      if (!isValidQuantity(value)) {
        callback(new Error())
        return
      }
      callback()
    },
    trigger: 'change'
  }
]

export function createFeedingRecordFormRules(ctx: FeedingRuleContext): FormRules {
  const { formData } = ctx

  return {
    fedDate: [{ required: true, message: '請選擇餵食日期', trigger: 'change' }],
    feedIntervalDays: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            if (formData.value.originalFeedIntervalDays != null) {
              callback(new Error('請輸入餵食週期'))
              return
            }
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
    ],
    foodItems: [
      {
        validator: (_rule, value, callback) => {
          if (formData.value.result !== 'ATE') {
            callback()
            return
          }
          const items = value as FoodItem[]
          if (items.some(i => !isValidFeederProductId(i.feederProductId))) {
            callback(new Error('請選擇飼料品項'))
            return
          }
          if (items.some(i => !isValidQuantity(i.quantity))) {
            callback(new Error('飼料數量須為 1~20 的整數'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ]
  }
}
