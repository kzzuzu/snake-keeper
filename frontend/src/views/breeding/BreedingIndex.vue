<template>
  <div class="breeding-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="header-row">
            <el-radio-group v-model="activeSpecies" @change="currentPage = 1">
              <el-radio-button value="HS">豬鼻</el-radio-button>
              <el-radio-button value="BP">球蟒</el-radio-button>
            </el-radio-group>
            <el-button type="primary" @click="openCreateDialog">＋ 新增</el-button>
          </div>
          <div class="search-row">
            <el-input
                v-model="searchBatch"
                placeholder="編號"
                clearable
                @input="currentPage = 1"
                @clear="currentPage = 1"
            />
            <el-input
                v-model="searchCode"
                placeholder="蛇代號"
                clearable
                @input="currentPage = 1"
                @clear="currentPage = 1"
            />
            <el-input
                v-model="searchMorph"
                placeholder="品系"
                clearable
                @input="currentPage = 1"
                @clear="currentPage = 1"
            />
          </div>
        </div>
      </template>

      <el-table :data="pagedRecords" stripe v-loading="loading">
        <el-table-column type="index" label="序號" width="60" align="center"/>


        <el-table-column label="編號" width="120">
          <template #default="{ row }">{{ parseBatchCode(row.batchCode) }}</template>
        </el-table-column>

        <el-table-column label="公蛇" min-width="150">
          <template #default="{ row }">
            <div>
              <el-link type="primary" @click="goToSnake(row.maleSnakeCode)">
                {{ row.maleSnakeCode }}
              </el-link>
              <div v-if="snakeCodeToMorph[row.maleSnakeCode]" style="color: #909399; font-size: 12px; margin-top: 2px;">
                {{ snakeCodeToMorph[row.maleSnakeCode] }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="母蛇" min-width="150">
          <template #default="{ row }">
            <div>
              <el-link type="primary" @click="goToSnake(row.femaleSnakeCode)">
                {{ row.femaleSnakeCode }}
              </el-link>
              <div v-if="snakeCodeToMorph[row.femaleSnakeCode]"
                  style="color: #909399; font-size: 12px; margin-top: 2px;">
                {{ snakeCodeToMorph[row.femaleSnakeCode] }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="交配開始日期" width="110">
          <template #default="{ row }">{{ row.breedingStartDate || '-' }}</template>
        </el-table-column>

        <el-table-column label="交配結束日期" width="110">
          <template #default="{ row }">{{ row.breedingEndDate || '-' }}</template>
        </el-table-column>

        <el-table-column label="產卵日期" width="110">
          <template #default="{ row }">{{ row.eggLayingDate || '-' }}</template>
        </el-table-column>

        <el-table-column label="孵化日期" width="110">
          <template #default="{ row }">{{ row.hatchingDate || '-' }}</template>
        </el-table-column>

        <el-table-column label="生蛋數" width="80" align="center">
          <template #default="{ row }">{{ row.eggCount ?? '-' }}</template>
        </el-table-column>

        <el-table-column label="成功存活數" width="100" align="center">
          <template #default="{ row }">{{ row.survivalCount ?? '-' }}</template>
        </el-table-column>

        <el-table-column label="備註" min-width="120">
          <template #default="{ row }">{{ row.notes || '-' }}</template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[20, 50, 100]"
            :total="filteredRecords.length"
            layout="total, sizes, prev, pager, next"
            background
        />
      </div>
    </el-card>

    <!-- 新增 / 編輯 Dialog -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEditing ? '編輯交配紀錄' : '新增交配紀錄'"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">

        <el-form-item label="公蛇" prop="maleSnakeId">
          <el-select
              v-model="form.maleSnakeId"
              placeholder="選擇公蛇"
              filterable
              style="width: 100%"
          >
            <el-option
                v-for="s in maleSnakes"
                :key="s.id"
                :label="snakeOptionLabel(s)"
                :value="s.id!"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="母蛇" prop="femaleSnakeId">
          <el-select
              v-model="form.femaleSnakeId"
              placeholder="選擇母蛇"
              filterable
              style="width: 100%"
              @change="generateBatchCode"
          >
            <el-option
                v-for="s in femaleSnakes"
                :key="s.id"
                :label="snakeOptionLabel(s)"
                :value="s.id!"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="編號">
          <el-input
              v-model="form.batchCode"
              placeholder="選擇公蛇和母蛇後自動生成"
              readonly
              disabled
          />
        </el-form-item>

        <el-form-item label="交配開始" prop="breedingStartDate">
          <el-date-picker
              v-model="form.breedingStartDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="revalidateBreedingFields(['breedingEndDate', 'eggLayingDate', 'hatchingDate'])"
          />
        </el-form-item>

        <el-form-item label="交配結束" prop="breedingEndDate">
          <el-date-picker
              v-model="form.breedingEndDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="revalidateBreedingFields(['eggLayingDate'])"
          />
        </el-form-item>

          <el-form-item label="產卵日期" prop="eggLayingDate">
            <el-date-picker
                v-model="form.eggLayingDate"
                type="date"
                placeholder="選填"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
                @change="revalidateBreedingFields(['hatchingDate'])"
            />
          </el-form-item>

          <el-form-item label="孵化日期" prop="hatchingDate">
            <el-date-picker
                v-model="form.hatchingDate"
                type="date"
                placeholder="選填"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="生蛋數" prop="eggCount">
            <el-input-number
                v-model="form.eggCount"
                :precision="0"
                placeholder="選填"
                style="width: 100%"
                @change="revalidateBreedingFields(['survivalCount'])"
            />
          </el-form-item>

          <el-form-item label="成功存活數" prop="survivalCount">
            <el-input-number
                v-model="form.survivalCount"
                :precision="0"
                placeholder="選填"
                style="width: 100%"
            />
          </el-form-item>

        <el-form-item label="備註">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="選填"/>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">儲存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {ref, computed, onMounted} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {breedingApi, type BreedingRecord} from '@/api/breedingApi'
import type {SnakeData} from '@/api/snakeApi'
import {useSnakeStore} from '@/stores/snakeStore'
import {snakeOptionLabel} from '@/utils/snakeUtils'
import {createBreedingIndexFormRules} from '@/validators/breedingIndexRules'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)

const records = ref<BreedingRecord[]>([])
const snakeStore = useSnakeStore()
const snakes = computed(() => snakeStore.snakes)
const searchBatch = ref('')
const searchCode = ref('')
const searchMorph = ref('')
const activeSpecies = ref('HS')

// ── 載入資料 ──────────────────────────────────────────
onMounted(async () => {
  loading.value = true
  try {
    const [recordRes] = await Promise.all([
      breedingApi.getAll(),
      snakeStore.loadAll(),
    ])
    if (recordRes.data) records.value = recordRes.data
  } catch {
    ElMessage.error('資料載入失敗')
  } finally {
    loading.value = false
  }
})

// ── 蛇隻下拉選單 ──────────────────────────────────────
const activeSnakes = computed(() =>
    snakes.value.filter(s => s.status === 'IN_STOCK' || s.status === 'SICK')
)
const maleSnakes = computed(() => {
  const filtered = activeSnakes.value.filter(s => s.gender === 'M' && s.speciesCode === activeSpecies.value)
  return filtered
})
const femaleSnakes = computed(() => {
  const filtered = activeSnakes.value.filter(s => s.gender === 'F' && s.speciesCode === activeSpecies.value)
  return filtered
})

// ── 品系對照 ──────────────────────────────────────────
const snakeCodeToMorph = computed(() => {
  const map: Record<string, string> = {}
  snakes.value.forEach(s => {
    if (s.code) map[s.code] = s.morphEn || s.morphZh || ''
  })
  return map
})

// ── 編號解析 ──────────────────────────────────────
const parseBatchCode = (batchCode?: string): string => {
  if (!batchCode) return '-'
  return batchCode
}


// ── 搜尋篩選 ──────────────────────────────────────────
const filteredRecords = computed(() => {
  const batch = searchBatch.value.toLowerCase()
  const code = searchCode.value.toLowerCase()
  const morph = searchMorph.value.toLowerCase()
  return records.value.filter(r => {
    // 根據品種篩選
    const maleSnake = snakes.value.find(s => s.code === r.maleSnakeCode)
    if (maleSnake?.speciesCode !== activeSpecies.value) return false

    // 編號篩選
    if (batch && !r.batchCode?.toLowerCase().includes(batch)) return false

    // 蛇代號篩選
    if (code && !r.maleSnakeCode?.toLowerCase().includes(code) && !r.femaleSnakeCode?.toLowerCase().includes(code)) return false

    // 品系篩選
    if (morph) {
      const maleMorph = r.maleSnakeCode ? (snakeCodeToMorph.value[r.maleSnakeCode] ?? '') : ''
      const femaleMorph = r.femaleSnakeCode ? (snakeCodeToMorph.value[r.femaleSnakeCode] ?? '') : ''
      if (!maleMorph.toLowerCase().includes(morph) && !femaleMorph.toLowerCase().includes(morph)) return false
    }
    return true
  }).sort((a, b) => {
    // 先按交配開始日期降序，如果都沒有日期則按 ID 降序
    const da = a.breedingStartDate ?? ''
    const db = b.breedingStartDate ?? ''
    if (da && db) {
      return db.localeCompare(da)
    } else if (da && !db) {
      return 1 // 有日期的排在後面
    } else if (!da && db) {
      return -1 // 沒日期的排在前面
    } else {
      // 都沒日期，按 ID 降序（新的在前）
      return (b.id ?? 0) - (a.id ?? 0)
    }
  })
})

// ── 分頁 ──────────────────────────────────────────────
const currentPage = ref(1)
const pageSize = ref(20)

const pagedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredRecords.value.slice(start, start + pageSize.value)
})

// ── 導覽 ──────────────────────────────────────────────
const goToSnake = (code?: string) => {
  if (code) router.push(`/snakes/detail/${code}`)
}

// ── Dialog ────────────────────────────────────────────
const dialogVisible = ref(false)
const isEditing = ref(false)
const editId = ref<number | null>(null)

const emptyForm = (): BreedingRecord => ({
  batchCode: '',
  breedingStartDate: '',
  breedingEndDate: '',
  eggLayingDate: '',
  hatchingDate: '',
  eggCount: null,
  survivalCount: null,
  notes: '',
})

const form = ref<BreedingRecord>(emptyForm())
const formRef = ref<FormInstance>()
const formRules: FormRules = createBreedingIndexFormRules({ formData: form })

const revalidateBreedingFields = (fields: string[]) => {
  formRef.value?.validateField(fields, () => {})
}

const openCreateDialog = () => {
  isEditing.value = false
  editId.value = null
  form.value = emptyForm()
  generateBatchCode()
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

const openEditDialog = (row: BreedingRecord) => {
  isEditing.value = true
  editId.value = row.id!
  form.value = {...row}
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

// ── 自動生成編號 ──────────────────────────────────
const generateBatchCode = () => {
  const year = new Date().getFullYear()
  const yearPrefix = `${year}-`

  const sameSpeciesYearRecords = records.value.filter(r => {
    const snake = snakes.value.find(s => s.code === r.maleSnakeCode)
    return snake?.speciesCode === activeSpecies.value && r.batchCode?.startsWith(yearPrefix)
  })

  let maxSerial = 0
  sameSpeciesYearRecords.forEach(r => {
    const match = r.batchCode?.match(/^(\d{4})-(\d+)$/)
    if (match && match[2]) {
      const serial = parseInt(match[2], 10)
      if (serial > maxSerial) maxSerial = serial
    }
  })

  const newSerial = (maxSerial + 1).toString().padStart(3, '0')
  form.value.batchCode = `${year}-${newSerial}`
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }

  const submitData = {...form.value}

  submitting.value = true
  try {
    if (isEditing.value && editId.value != null) {
      const updated = await breedingApi.update(editId.value, submitData)
      if (updated.data) {
        const idx = records.value.findIndex(r => r.id === editId.value)
        if (idx !== -1) records.value[idx] = updated.data
      }
      ElMessage.success('更新成功')
    } else {
      const created = await breedingApi.create(submitData)
      if (created.data) records.value.unshift(created.data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
  } catch {
    ElMessage.error('儲存失敗，請稍後再試')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row: BreedingRecord) => {
  try {
    await ElMessageBox.confirm(
        `確定刪除批次「${row.batchCode || row.id}」的交配紀錄？`,
        '確認刪除',
        {type: 'warning', confirmButtonText: '刪除', cancelButtonText: '取消'}
    )
    await breedingApi.delete(row.id!)
    records.value = records.value.filter(r => r.id !== row.id)
    ElMessage.success('已刪除')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('刪除失敗，請稍後再試')
  }
}
</script>

<style scoped>
.breeding-page {
  padding: 20px;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-row {
  display: flex;
  gap: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

