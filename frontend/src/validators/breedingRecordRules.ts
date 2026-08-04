import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { isDateBefore } from '@/utils/dateCompare'

export interface BreedingRecordFormData {
  maleSnakeId?: number | null
  breedingStartDate?: string | null
  breedingEndDate?: string | null
  eggLayingDate?: string | null
  hatchingDate?: string | null
  eggCount?: number | null
  survivalCount?: number | null
}

interface BreedingRuleContext {
  formData: Ref<BreedingRecordFormData>
}

export function createBreedingRecordFormRules(ctx: BreedingRuleContext): FormRules {
  const { formData } = ctx

  return {
    maleSnakeId: [{ required: true, message: '請選擇公蛇', trigger: 'change' }],
    breedingStartDate: [{ required: true, message: '請選擇交配開始日期', trigger: 'change' }],
    breedingEndDate: [
      {
        validator: (_rule, value, callback) => {
          if (value && formData.value.breedingStartDate && isDateBefore(value, formData.value.breedingStartDate)) {
            callback(new Error('交配結束日期不能早於交配開始日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    eggLayingDate: [
      {
        validator: (_rule, value, callback) => {
          const lowerBound = formData.value.breedingEndDate || formData.value.breedingStartDate
          if (value && lowerBound && isDateBefore(value, lowerBound)) {
            callback(new Error(formData.value.breedingEndDate ? '產卵日期不能早於交配結束日期' : '產卵日期不能早於交配開始日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    hatchingDate: [
      {
        validator: (_rule, value, callback) => {
          const lowerBound = formData.value.eggLayingDate || formData.value.breedingStartDate
          if (value && lowerBound && isDateBefore(value, lowerBound)) {
            callback(new Error(formData.value.eggLayingDate ? '孵化日期不能早於產卵日期' : '孵化日期不能早於交配開始日期'))
            return
          }
          callback()
        },
        trigger: 'change'
      }
    ],
    eggCount: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          if (!Number.isInteger(Number(value)) || Number(value) < 0) {
            callback(new Error('生蛋數須為 0 以上的整數'))
            return
          }
          if (Number(value) > 999) {
            callback(new Error('生蛋數不能超過 999'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ],
    survivalCount: [
      {
        validator: (_rule, value, callback) => {
          if (value === null || value === undefined || value === '') {
            callback()
            return
          }
          if (!Number.isInteger(Number(value)) || Number(value) < 0) {
            callback(new Error('成功存活數須為 0 以上的整數'))
            return
          }
          const eggCount = formData.value.eggCount
          if (eggCount !== null && eggCount !== undefined && Number(value) > Number(eggCount)) {
            callback(new Error('成功存活數不能大於生蛋數'))
            return
          }
          callback()
        },
        trigger: 'blur'
      }
    ]
  }
}
