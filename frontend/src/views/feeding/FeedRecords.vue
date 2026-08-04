<template>
  <div class="records-page">
    <!-- 餵食記錄區塊 -->
    <el-card>
      <template #header>
        <div class="card-header">
<!--          <span class="title">餵食記錄</span>-->
          <el-input
              v-model="searchKeyword"
              placeholder="搜尋蛇代號"
              clearable
              style="width: 200px"
          >
            <template #prefix>
              <el-icon>
                <Search/>
              </el-icon>
            </template>
          </el-input>
        </div>
      </template>

      <el-table :data="pagedRecords" stripe v-loading="loading">
        <el-table-column type="index" label="序號" width="60" align="center"/>

        <el-table-column prop="fedDate" label="餵食日期" width="110" sortable/>

        <el-table-column label="蛇代號" width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="goToSnake(row.snakeCode)">{{ row.snakeCode }}</el-link>
          </template>
        </el-table-column>

        <el-table-column label="性別" width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 'M'" type="primary" size="small">{{ row.genderLabel || '公' }}</el-tag>
            <el-tag v-else-if="row.gender === 'F'" type="danger" size="small">{{ row.genderLabel || '母' }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="species" label="品種" width="150"/>

        <el-table-column label="品系" min-width="150">
          <template #default="{ row }">
            {{ row.morph || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="階段" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getStageType(row.growthStage)">{{ row.growthStageLabel || row.growthStage }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="飼料" width="120" align="center">
          <template #default="{ row }">
            {{ row.feederType || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="數量" width="70" align="center">
          <template #default="{ row }">
            {{ row.quantity > 0 ? row.quantity : '-' }}
          </template>
        </el-table-column>

        <el-table-column label="結果" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="resultType[row.result]" size="small">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="notes" label="備註" min-width="120">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分頁 -->
      <div class="pagination-wrap">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            background
            @current-change="() => loadRecords(true)"
            @size-change="() => { currentPage = 1; loadRecords(true) }"
        />
      </div>
    </el-card>

    <!-- 編輯 Dialog -->
    <el-dialog
        v-model="dialogVisible"
        title="編輯餵食記錄"
        width="540px"
        :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="95px">

        <el-form-item label="蛇代號">
          <el-input v-model="form.snakeCode" disabled/>
        </el-form-item>

        <el-form-item label="餵食日期" prop="fedDate">
          <el-date-picker
              v-model="form.fedDate"
              type="date"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width:100%"
          />
        </el-form-item>

        <el-form-item label="結果">
          <el-radio-group v-model="form.result">
            <el-radio value="接受">接受</el-radio>
            <el-radio value="拒食">拒食</el-radio>
            <el-radio value="脫皮跳過">脫皮跳過</el-radio>
            <el-radio value="繁殖跳過">繁殖跳過</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.result === '接受'" label="飼料" prop="feederProductId">
          <el-select v-model="form.feederProductId" placeholder="選擇飼料" style="width:100%">
            <el-option
                v-for="product in feederProducts"
                :key="product.id"
                :label="product.name"
                :value="product.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item v-if="form.result === '接受'" label="數量" prop="quantity">
          <el-input-number v-model="form.quantity" :precision="0" style="width:100%"/>
        </el-form-item>

        <el-form-item label="備註">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="選填"/>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">儲存</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import {ref, computed, onMounted} from 'vue'
import {useRouter, useRoute} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {Search} from '@element-plus/icons-vue'
import {feedingApi} from '@/api/feedingApi'
import {createFeedRecordFormRules} from '@/validators/feedRecordsRules'

interface FeedRecord {
  id: number
  feedingRecordItemId: number | null
  feederProductId: number | null
  snakeCode: string
  gender: string
  genderLabel?: string
  species: string
  morph: string | null
  growthStage: string
  growthStageLabel?: string
  fedDate: string
  feederType: string
  quantity: number
  unitPrice: number | null
  weightG: number | null
  cost: number | null
  result: string
  nextFeedDate: string
  notes: string
}

const router = useRouter()
const route = useRoute()
const loading = ref(false)

const allRecords = ref<FeedRecord[]>([])
const total = ref(0)
const feederProducts = ref<any[]>([])

// ── 載入資料 ──────────────────────────────────────────
const loadFeederProducts = async () => {
  try {
    const res = await feedingApi.getFeederProducts()
    if (res.code === 200 && res.data) {
      feederProducts.value = res.data
    }
  } catch (error) {
    console.error('載入飼料品項失敗:', error)
  }
}

const loadRecords = async (silent = false) => {
  loading.value = true
  try {
    const res = await feedingApi.getAllRecords(currentPage.value - 1, pageSize.value)
    if (res.code === 200 && res.data) {
      total.value = res.data.total
      allRecords.value = res.data.content.map((item: any) => ({
        id: item.id,
        feedingRecordItemId: item.feedingRecordItemId,
        feederProductId: item.feederProductId,
        snakeCode: item.snakeCode || '',
        gender: item.gender || '',
        genderLabel: item.genderLabel || '',  // 添加性別標籤
        species: item.species || '',
        morph: item.morph,
        growthStage: item.growthStage || '',
        growthStageLabel: item.growthStageLabel || '',  // 添加階段標籤
        fedDate: item.fedDate,
        feederType: item.foodType || '',
        quantity: item.quantity ?? (item.result === '接受' ? 1 : 0),
        unitPrice: item.cost && item.quantity ? Math.round((item.cost / item.quantity) * 100) / 100 : null,
        weightG: null,
        cost: item.cost,
        result: item.result,
        nextFeedDate: '',
        notes: item.notes || ''
      }))
    }
  } catch (error) {
    console.error('載入餵食記錄失敗:', error)
    ElMessage.error('載入資料失敗')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (route.query.snakeCode) {
    searchKeyword.value = route.query.snakeCode as string
  }
  loadRecords()
  loadFeederProducts()
})

// ── 搜尋 ──────────────────────────────────────────────
const searchKeyword = ref('')

// ── 篩選 ──────────────────────────────────────────────
const filteredRecords = computed(() => {
  let result = allRecords.value

  // 根據蛇代號搜尋
  if (searchKeyword.value) {
    result = result.filter(r => r.snakeCode.toUpperCase().includes(searchKeyword.value.toUpperCase()))
  }

  return result.sort((a, b) => b.fedDate.localeCompare(a.fedDate))
})


// ── 分頁 ──────────────────────────────────────────────
const currentPage = ref(1)
const pageSize = ref(20)

const pagedRecords = computed(() => filteredRecords.value)

// ── Label 映射 ────────────────────────────────────────
type TagType = '' | 'success' | 'info' | 'warning' | 'danger'

const stageTypeMap: Record<string, TagType> = {
  JUVENILE: 'info', SUB_ADULT: '', ADULT: 'warning', BREEDER: 'danger'
}
const getStageType = (stage: string): TagType => stageTypeMap[stage] ?? ''

const resultType: Record<string, string> = {
  '接受': 'success', '拒食': 'danger', '脫皮跳過': 'info', '繁殖跳過': 'warning'
}

// ── 導覽 ──────────────────────────────────────────────
const goToSnake = (code: string) => {
  router.push(`/snakes/detail/${code}`)
}

// ── 編輯 Dialog ──────────────────────────────────────
const dialogVisible = ref(false)
const editId = ref<number | null>(null)

const emptyForm = (): {
  snakeCode: string
  fedDate: string
  feedingRecordItemId: number | null
  feederProductId: number | null
  quantity: number
  result: string
  notes: string
} => ({
  snakeCode: '',
  fedDate: '',
  feedingRecordItemId: null,
  feederProductId: null,
  quantity: 1,
  result: '接受',
  notes: ''
})
const form = ref(emptyForm())
const formRef = ref<FormInstance>()
const formRules: FormRules = createFeedRecordFormRules({ formData: form })


const openEditDialog = (row: any) => {
  editId.value = row.id
  form.value = {
    snakeCode: row.snakeCode,
    fedDate: row.fedDate,
    feedingRecordItemId: row.feedingRecordItemId,
    feederProductId: row.feederProductId || null,
    quantity: row.quantity || 1,
    result: row.result,
    notes: row.notes || ''
  }
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (editId.value == null) {
    dialogVisible.value = false
    return
  }

  try {
    await formRef.value?.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }

  try {
    const requestData: Partial<any> = {
      snakeId: 0,
      fedDate: form.value.fedDate,
      result: form.value.result,
      notes: form.value.notes || undefined
    }

    // 結果為「接受」且原本沒有明細 → 後端會新建 item，需重新載入才能取得新 feedingRecordItemId
    const creatingNewItem = form.value.result === '接受' && !form.value.feedingRecordItemId

    if (form.value.result === '接受' && form.value.feederProductId) {
      requestData.items = [{
        itemId: form.value.feedingRecordItemId || undefined,
        feederProductId: form.value.feederProductId,
        quantity: form.value.quantity
      }]
    }

    const res = await feedingApi.updateFeedingRecord(editId.value, requestData)
    if (res.code !== 200) {
      ElMessage.error(res.message || '更新失敗')
      return
    }

    ElMessage.success('更新成功')
    dialogVisible.value = false

    if (creatingNewItem) {
      // 需要後端回傳新 feedingRecordItemId，靜默重載
      await loadRecords(true)
    } else {
      // Local mutation：直接更新陣列
      const idx = allRecords.value.findIndex(r => r.id === editId.value)
      if (idx !== -1) {
        const record = allRecords.value[idx]!
        record.fedDate = form.value.fedDate
        record.result = form.value.result
        record.notes = form.value.notes || ''
        if (form.value.result === '接受' && form.value.feederProductId) {
          record.feederProductId = form.value.feederProductId
          record.quantity = form.value.quantity
          record.feederType = feederProducts.value.find(p => p.id === form.value.feederProductId)?.name || ''
        } else {
          record.feederProductId = null
          record.feedingRecordItemId = null
          record.quantity = 0
          record.feederType = ''
        }
      }
    }
  } catch (error) {
    console.error('更新失敗:', error)
    ElMessage.error('更新失敗，請稍後再試')
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(
        `確定刪除 ${row.snakeCode} 於 ${row.fedDate} 的餵食記錄？`,
        '確認刪除',
        {type: 'warning', confirmButtonText: '刪除', cancelButtonText: '取消'}
    )

    await feedingApi.deleteFeedingRecord(row.id)
    allRecords.value = allRecords.value.filter(r => r.id !== row.id)
    ElMessage.success('已刪除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('刪除失敗:', error)
      ElMessage.error('刪除失敗，請稍後再試')
    }
  }
}
</script>

<style scoped>
.records-page {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

