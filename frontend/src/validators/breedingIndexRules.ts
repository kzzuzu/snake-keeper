import type { FormRules } from 'element-plus'
import type { Ref } from 'vue'
import { createBreedingRecordFormRules, type BreedingRecordFormData } from './breedingRecordRules'

interface BreedingIndexFormData extends BreedingRecordFormData {
  femaleSnakeId?: number | null
}

interface BreedingIndexRuleContext {
  formData: Ref<BreedingIndexFormData>
}

export function createBreedingIndexFormRules(ctx: BreedingIndexRuleContext): FormRules {
  return {
    ...createBreedingRecordFormRules({ formData: ctx.formData }),
    femaleSnakeId: [{ required: true, message: '請選擇母蛇', trigger: 'change' }]
  }
}
