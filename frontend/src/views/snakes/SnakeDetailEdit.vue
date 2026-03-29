<template>
  <div class="snake-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-button :icon="ArrowLeft" @click="handleCancel" text>返回</el-button>
          <span class="title">編輯蛇隻 — {{ originalCode }}</span>
        </div>
      </template>

      <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
          v-loading="loading"
          class="edit-form"
      >
        <!-- 蛇代號 | 性別 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="蛇代號">
              <el-input v-model="formData.code" disabled/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性別" prop="gender">
              <el-radio-group v-model="formData.gender" @change="generateSnakeCode">
                <el-radio value="M">公</el-radio>
                <el-radio value="F">母</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 工作室 | 品種 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作室" prop="studioId">
              <el-select v-model="formData.studioId" style="width: 100%">
                <el-option v-for="s in studioOptions" :key="s.id" :label="s.name" :value="s.id"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品種" prop="speciesId">
              <el-select v-model="formData.speciesId" style="width: 100%" @change="generateSnakeCode">
                <el-option v-for="s in speciesOptions" :key="s.id" :label="s.name" :value="s.id"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 品系(英文) | 品系(中文) -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品系(英文)">
              <el-input v-model="formData.morphEn" placeholder="選填"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品系(中文)">
              <el-input v-model="formData.morphZh" placeholder="選填"/>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 父代號 | 母代號 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="父代號" prop="fatherCode">
              <el-select
                  v-model="formData.fatherCode"
                  placeholder="選填"
                  clearable
                  filterable
                  style="width: 100%"
                  @change="handleParentChange('father', $event)"
              >
                <el-option v-for="code in maleSnakeCodes" :key="code" :label="code" :value="code"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="母代號" prop="motherCode">
              <el-select
                  v-model="formData.motherCode"
                  placeholder="選填"
                  clearable
                  filterable
                  style="width: 100%"
                  @change="handleParentChange('mother', $event)"
              >
                <el-option v-for="code in femaleSnakeCodes" :key="code" :label="code" :value="code"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 出生日期 | 出生年 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker
                  v-model="formData.birthDate"
                  type="date"
                  placeholder="選填"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  @change="handleBirthDateChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生年" prop="birthYear">
              <el-input
                  v-model="formData.birthYear"
                  placeholder="兩位數字，如 26"
                  maxlength="2"
                  @input="generateSnakeCode"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 階段 | 目前狀態 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="階段" prop="growthStage">
              <el-select v-model="formData.growthStage" style="width: 100%">
                <el-option label="幼體" value="JUVENILE"/>
                <el-option label="亞成" value="SUB_ADULT"/>
                <el-option label="成體" value="ADULT"/>
                <el-option label="繁殖" value="BREEDER"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="狀態" prop="status">
              <el-select v-model="formData.status" style="width: 100%">
                <el-option label="在庫" value="IN_STOCK"/>
                <el-option label="死亡" value="DEAD"/>
                <el-option label="生病" value="SICK"/>
                <el-option v-if="formData.status === 'SOLD'" label="售出" value="SOLD" style="display:none"/>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 來源 | 預計用途 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="來源" prop="source">
              <el-select v-model="formData.source" style="width: 100%">
                <el-option label="自繁" value="SELF_BRED"/>
                <el-option label="廠商" value="VENDOR"/>
                <el-option label="交換" value="EXCHANGE"/>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="預計用途">
              <el-input v-model="formData.intendedUse" placeholder="如：繁殖、寵物、展示等"/>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 入手成本 | 售出價格 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入手成本">
              <el-input v-model="formData.acquisitionCost" type="number" placeholder="NT$"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售出價格">
              <el-input v-model="formData.salePrice" type="number" placeholder="NT$"/>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 到場日期 | 離場日期 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="到場日期" prop="arrivalDate">
              <el-date-picker
                  v-model="formData.arrivalDate"
                  type="date"
                  placeholder="選擇日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  @change="handleArrivalDateChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="離場日期" prop="departureDate">
              <el-date-picker
                  v-model="formData.departureDate"
                  type="date"
                  placeholder="選填"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  clearable
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 上次進食日期 | 下次餵食日期 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上次進食日期">
              <el-date-picker
                  v-model="formData.lastFedDate"
                  type="date"
                  placeholder="選填"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次餵食日期">
              <el-date-picker
                  v-model="formData.nextFeedDate"
                  type="date"
                  placeholder="選填"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  clearable
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 耗材更新日期 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="耗材更新日期">
              <el-date-picker
                  v-model="formData.lastSupplyDate"
                  type="date"
                  placeholder="選填"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                  clearable
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 備註 -->
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3"/>
        </el-form-item>

        <!-- 獸醫備註 -->
        <el-form-item label="獸醫備註">
          <el-input v-model="formData.vetNotes" type="textarea" :rows="3" disabled/>
          <div style="font-size:12px; color:#909399; margin-top:4px;">獸醫備註來自健康記錄，請至下方「健康記錄」區塊編輯。</div>
        </el-form-item>

      </el-form>


      <div class="form-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">儲存</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { snakeApi, type SnakeData } from '@/api/snakeApi'
import { studioApi, type StudioData } from '@/api/studioApi'
import { useSnakeStore } from '@/stores/snakeStore'

const route = useRoute()
const router = useRouter()
const snakeStore = useSnakeStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const saving = ref(false)
const originalCode = ref('')
const snakeId = ref<number>(0)

const speciesOptions = [
  { id: 1, name: '豬鼻蛇' },
  { id: 2, name: '球蟒' }
]

const studioOptions = ref<StudioData[]>([])

// 所有蛇隻代號（用於親代選擇）
const allSnakes = ref<SnakeData[]>([])
const maleSnakeCodes = computed(() =>
  allSnakes.value
    .filter(s => s.gender === 'M' && s.code !== originalCode.value)
    .map(s => s.code)
)
const femaleSnakeCodes = computed(() =>
  allSnakes.value
    .filter(s => s.gender === 'F' && s.code !== originalCode.value)
    .map(s => s.code)
)

const formData = ref<SnakeData>({
  code: '',
  gender: '',
  status: '',
  speciesId: undefined,
  studioId: undefined,
  morphZh: '',
  morphEn: '',
  birthDate: '',
  birthYear: '',
  growthStage: '',
  source: '',
  arrivalDate: '',
  departureDate: '',
  acquisitionCost: undefined,
  salePrice: undefined,
  intendedUse: '',
  fatherCode: '',
  motherCode: '',
  lastFedDate: '',
  nextFeedDate: '',
  lastSupplyDate: '',
  vetNotes: '',
  notes: ''
})

const formRules: FormRules = {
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
      validator: (rule, value, callback) => {
        if (value && formData.value.arrivalDate) {
          if (new Date(value) < new Date(formData.value.arrivalDate)) {
            callback(new Error('離場日期不能早於到場日期'))
            return
          }
        }
        callback()
      },
      trigger: 'change'
    }
  ],
  fatherCode: [
    {
      validator: (rule, value, callback) => {
        if (!value || !formData.value.birthDate) { callback(); return }
        const father = allSnakes.value.find(s => s.code === value)
        if (!father?.birthDate) { callback(); return }
        if (new Date(father.birthDate) >= new Date(formData.value.birthDate)) {
          callback(new Error(`父代（${value}）出生日期 ${father.birthDate} 必須早於當前蛇隻出生日期`))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ],
  motherCode: [
    {
      validator: (rule, value, callback) => {
        if (!value || !formData.value.birthDate) { callback(); return }
        const mother = allSnakes.value.find(s => s.code === value)
        if (!mother?.birthDate) { callback(); return }
        if (new Date(mother.birthDate) >= new Date(formData.value.birthDate)) {
          callback(new Error(`母代（${value}）出生日期 ${mother.birthDate} 必須早於當前蛇隻出生日期`))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ]
}

// 載入蛇隻資料
const loadSnakeData = async () => {
  const code = route.params.code as string
  originalCode.value = code
  loading.value = true
  try {
    const [snakeRes, , studiosRes] = await Promise.all([
      snakeApi.getSnakeByCode(code),
      snakeStore.loadAll(),
      studioApi.getAllStudios()
    ])
    if (snakeRes.code === 200) {
      const s = snakeRes.data
      snakeId.value = s.id!
      formData.value = {
        id: s.id,
        code: s.code,
        speciesId: s.speciesId,
        morphZh: s.morphZh || '',
        morphEn: s.morphEn || '',
        gender: s.gender,
        birthDate: s.birthDate || '',
        birthYear: s.birthYear || '',
        growthStage: s.growthStage || '',
        source: s.source || '',
        arrivalDate: s.arrivalDate || '',
        departureDate: s.departureDate || '',
        status: s.status,
        acquisitionCost: s.acquisitionCost,
        salePrice: s.salePrice,
        intendedUse: s.intendedUse || '',
        fatherId: s.fatherId,
        fatherCode: s.fatherCode || '',
        motherId: s.motherId,
        motherCode: s.motherCode || '',
        studioId: s.studioId,
        lastFedDate: s.lastFedDate || '',
        nextFeedDate: s.nextFeedDate || '',
        lastSupplyDate: s.lastSupplyDate || '',
        vetNotes: s.vetNotes || '',
        notes: s.notes || ''
      }
    } else {
      ElMessage.error('載入資料失敗：' + snakeRes.message)
      router.back()
    }
    allSnakes.value = snakeStore.snakes
    if (studiosRes.code === 200) {
      studioOptions.value = studiosRes.data
    }
  } catch (error) {
    console.error('載入資料失敗', error)
    ElMessage.error('載入資料失敗')
    router.back()
  } finally {
    loading.value = false
  }
}

// 親代變更時同步 id
const handleParentChange = (parent: 'father' | 'mother', code: string) => {
  if (!code) {
    if (parent === 'father') formData.value.fatherId = undefined
    else formData.value.motherId = undefined
    return
  }
  const snake = allSnakes.value.find(s => s.code === code)
  if (parent === 'father') formData.value.fatherId = snake?.id
  else formData.value.motherId = snake?.id
}

// 自動重新產生蛇代號（僅在關鍵欄位變動時）
const generateSnakeCode = async () => {
  if (!formData.value.gender || !formData.value.speciesId || !formData.value.birthYear) return

  const speciesCodeMap: Record<number, string> = { 1: 'HS', 2: 'BP' }
  const speciesCode = speciesCodeMap[formData.value.speciesId]
  if (!speciesCode) return

  const prefix = `${formData.value.gender}${speciesCode}${formData.value.birthYear}`
  const searchPrefix = `${speciesCode}${formData.value.birthYear}`

  try {
    const res = await snakeApi.getAllCodes()
    const allCodes = res.code === 200 ? res.data : []
    const existingNums = allCodes
      .filter(c => c.slice(1).startsWith(searchPrefix) && c !== originalCode.value)
      .map(c => parseInt(c.slice(prefix.length)) || 0)

    const maxNum = existingNums.length > 0 ? Math.max(...existingNums) : 0
    formData.value.code = `${prefix}${String(maxNum + 1).padStart(4, '0')}`
  } catch {
    // 無法取得代號時維持原代號
  }
}

const handleArrivalDateChange = () => {
  if (formData.value.departureDate) {
    formRef.value?.validateField('departureDate')
  }
}

const handleBirthDateChange = () => {
  if (formData.value.fatherCode) formRef.value?.validateField('fatherCode')
  if (formData.value.motherCode) formRef.value?.validateField('motherCode')
}

const handleCancel = () => {
  router.push(`/snakes/detail/${originalCode.value}`)
}

const handleSave = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }

  // 若蛇代號有變動，先提示確認
  if (formData.value.code !== originalCode.value) {
    try {
      await ElMessageBox.confirm(
        `蛇代號將從 ${originalCode.value} 更新為 ${formData.value.code}，確定要繼續嗎？`,
        '蛇代號變更確認',
        { type: 'warning', confirmButtonText: '確定更新', cancelButtonText: '取消' }
      )
    } catch {
      return
    }
  }

  saving.value = true
  try {
    const response = await snakeApi.updateSnake(snakeId.value, {
      ...formData.value,
      morphEn: formData.value.morphEn || null,
      morphZh: formData.value.morphZh || null,
    })
    if (response.code === 200) {
      ElMessage.success('儲存成功')
      snakeStore.invalidate()
      // 使用新代號導回詳細頁
      router.push(`/snakes/detail/${response.data.code}`)
    } else {
      ElMessage.error(response.message || '儲存失敗')
    }
  } catch (error) {
    console.error('儲存失敗', error)
    ElMessage.error('儲存失敗')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadSnakeData()
})
</script>

<style scoped>
.snake-edit-page {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title {
  font-size: 16px;
  font-weight: 500;
}

.edit-form {
  max-width: 900px;
}

.form-footer {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
