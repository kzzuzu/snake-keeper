<template>
  <div class="snake-detail-page">
    <!-- 基本資料卡片 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>基本資料</span>
          <el-button type="primary" size="small" @click="handleEditBasic">編輯</el-button>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="蛇代號">{{ snakeData.code }}</el-descriptions-item>
        <el-descriptions-item label="性別">
          <el-tag :type="snakeData.gender === '公' ? 'primary' : 'danger'">
            {{ snakeData.gender }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="品種">{{ snakeData.species }}</el-descriptions-item>
        <el-descriptions-item label="品系">{{ displayLineage }}</el-descriptions-item>
        <el-descriptions-item label="父代號">{{ snakeData.fatherCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="母代號">{{ snakeData.motherCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ snakeData.birthDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出生年">{{ snakeData.birthYear }}</el-descriptions-item>
        <el-descriptions-item label="階段">{{ snakeData.stage }}</el-descriptions-item>
        <el-descriptions-item label="目前狀態">
          <el-tag :type="getStatusType(snakeData.status)">
            {{ snakeData.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="來源">{{ snakeData.source }}</el-descriptions-item>
        <el-descriptions-item label="預計用途">{{ snakeData.intendedUse || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入手成本">NT$ {{ snakeData.cost?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="售出價格">
          <span v-if="snakeData.salePrice">NT$ {{ snakeData.salePrice?.toLocaleString() }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="到場日期">{{ snakeData.arrivalDate }}</el-descriptions-item>
        <el-descriptions-item label="離場日期">{{ snakeData.departureDate || '未離場' }}</el-descriptions-item>
        <el-descriptions-item label="上次進食日期">{{ snakeData.lastFedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下次餵食日期">{{ snakeData.nextFeedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工作室">{{ snakeData.studioName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="備註" :span="2">{{ snakeData.notes || '無' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 餵食記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>餵食記錄（最近10筆）</span>
          <el-button type="primary" size="small" @click="goToFeeding">查看完整記錄</el-button>
        </div>
      </template>
      <el-table :data="feedingData" stripe v-loading="feedingLoading">
        <el-table-column prop="fedDate" label="餵食日期" width="120"/>
        <el-table-column label="食物類型" width="120">
          <template #default="{ row }">
            {{ row.foodType || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="數量" width="80" align="center">
          <template #default="{ row }">
            {{ row.quantity || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="花費" width="90" align="center" >
          <template #default="{ row }">
            <div style="display: flex; justify-content: space-between; padding: 0 2px;">
              <span>NT$</span>
              <span>{{ row.cost?.toLocaleString() || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="結果" width="120">
          <template #default="{ row }">
            <el-tag :type="getResultType(row.result)">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註"/>
      </el-table>
    </el-card>

    <!-- 體重記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>體重記錄</span>
          <el-button type="primary" size="small" @click="handleAddMeasurement">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="measurementData" stripe>
        <el-table-column prop="date" label="記錄日期" width="120"/>
        <el-table-column prop="weight" label="體重(g)" width="100"/>
        <el-table-column prop="notes" label="備註"/>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditMeasurement(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteMeasurement(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 蛻皮記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>蛻皮記錄</span>
          <el-button type="primary" size="small" @click="handleAddShedding">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="sheddingData" stripe>
        <el-table-column prop="date" label="蛻皮日期" width="120"/>
        <el-table-column prop="status" label="蛻皮狀態" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '完整' ? 'success' : 'warning'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註"/>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditShedding(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteShedding(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 健康記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>健康記錄</span>
          <el-button type="primary" size="small" @click="handleAddHealth">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="healthData" stripe>
        <el-table-column prop="date" label="記錄日期" width="120"/>
        <el-table-column prop="type" label="類型" width="120">
          <template #default="{ row }">
            <el-tag :type="getHealthType(row.type)">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述"/>
        <el-table-column prop="treatment" label="處理方式"/>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditHealth(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteHealth(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 體重記錄對話框 -->
    <el-dialog
        v-model="measurementDialogVisible"
        :title="measurementDialogTitle"
        width="500px"
    >
      <el-form :model="measurementForm" label-width="100px">
        <el-form-item label="記錄日期">
          <el-date-picker
              v-model="measurementForm.date"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="體重(g)">
          <el-input v-model="measurementForm.weight" type="number"/>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="measurementForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="measurementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMeasurement">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 蛻皮記錄對話框 -->
    <el-dialog
        v-model="sheddingDialogVisible"
        :title="sheddingDialogTitle"
        width="500px"
    >
      <el-form :model="sheddingForm" label-width="100px">
        <el-form-item label="蛻皮日期">
          <el-date-picker
              v-model="sheddingForm.date"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="蛻皮狀態">
          <el-select v-model="sheddingForm.status" placeholder="請選擇狀態" style="width: 100%">
            <el-option label="完整" value="完整"/>
            <el-option label="不完整" value="不完整"/>
            <el-option label="產脫" value="產脫"/>
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="sheddingForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sheddingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveShedding">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 健康記錄對話框 -->
    <el-dialog
        v-model="healthDialogVisible"
        :title="healthDialogTitle"
        width="600px"
    >
      <el-form :model="healthForm" label-width="100px">
        <el-form-item label="記錄日期">
          <el-date-picker
              v-model="healthForm.date"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="類型">
          <el-select v-model="healthForm.type" placeholder="請選擇類型" style="width: 100%">
            <el-option label="健康檢查" value="健康檢查"/>
            <el-option label="疾病" value="疾病"/>
            <el-option label="受傷" value="受傷"/>
            <el-option label="寄生蟲" value="寄生蟲"/>
            <el-option label="其他" value="其他"/>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="healthForm.description" type="textarea" :rows="3"/>
        </el-form-item>
        <el-form-item label="處理方式">
          <el-input v-model="healthForm.treatment" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="healthDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveHealth">儲存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {ref, onMounted, computed} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {feedingApi, type FeedingRecordItem} from '@/api/feedingApi'
import {snakeApi} from '@/api/snakeApi'

const route = useRoute()
const router = useRouter()

// 蛇隻基本資料
const snakeData = ref({
  code: '',
  species: '',
  morphEn: '',
  morphZh: '',
  gender: '',
  birthDate: '',
  birthYear: '',
  stage: '',
  status: '',
  source: '',
  arrivalDate: '',
  departureDate: '',
  cost: 0,
  salePrice: 0,
  intendedUse: '',
  fatherCode: '',
  motherCode: '',
  studioName: '',
  lastFedDate: '',
  nextFeedDate: '',
  notes: ''
})

// 計算顯示的品系：優先英文，沒有的話顯示中文
const displayLineage = computed(() => {
  return snakeData.value.morphEn || snakeData.value.morphZh || '-'
})

// 體重記錄
interface MeasurementRecord {
  id: number
  date: string
  weight: number
  notes: string
}

const measurementData = ref<MeasurementRecord[]>([
  {id: 1, date: '2026-02-15', weight: 95, notes: '健康狀況良好'},
  {id: 2, date: '2026-01-15', weight: 92, notes: ''},
  {id: 3, date: '2025-12-15', weight: 88, notes: '剛蛻皮完'}
])

// 蛻皮記錄
const sheddingData = ref([
  {id: 1, date: '2026-01-20', status: '完整', notes: '蛻皮過程順利'},
  {id: 2, date: '2025-11-10', status: '完整', notes: ''},
  {id: 3, date: '2025-09-05', status: '不完整', notes: '眼罩未完全脫落'}
])

// 健康記錄
const healthData = ref([
  {id: 1, date: '2026-02-10', type: '健康檢查', description: '定期健康檢查', treatment: '狀況良好，無需處理'},
  {id: 2, date: '2025-10-15', type: '疾病', description: '輕微呼吸道感染', treatment: '隔離觀察，提高溫度'},
  {id: 3, date: '2025-08-20', type: '健康檢查', description: '半年例行檢查', treatment: '健康狀況良好'}
])

// 餵食記錄
const feedingData = ref<FeedingRecordItem[]>([])
const feedingLoading = ref(false)


// 對話框相關
const measurementDialogVisible = ref(false)
const measurementDialogTitle = ref('新增體重記錄')
const measurementForm = ref({
  id: 0,
  date: '',
  weight: 0,
  notes: ''
})

const sheddingDialogVisible = ref(false)
const sheddingDialogTitle = ref('新增蛻皮記錄')
const sheddingForm = ref({
  id: 0,
  date: '',
  status: '完整',
  notes: ''
})

const healthDialogVisible = ref(false)
const healthDialogTitle = ref('新增健康記錄')
const healthForm = ref({
  id: 0,
  date: '',
  type: '健康檢查',
  description: '',
  treatment: ''
})

// 載入蛇隻資料
const loadSnakeData = async () => {
  const snakeCode = route.params.code as string
  try {
    const response = await snakeApi.getSnakeByCode(snakeCode)
    if (response.code === 200) {
      const s = response.data
      snakeData.value = {
        code: s.code,
        species: s.speciesName || '',
        morphEn: s.morphEn || '',
        morphZh: s.morphZh || '',
        gender: s.gender === 'M' ? '公' : '母',
        birthDate: s.birthDate || '',
        birthYear: s.birthYear || '',
        stage: ({
          JUVENILE: '幼體',
          SUB_ADULT: '亞成',
          ADULT: '成體',
          BREEDER: '繁殖'
        })[s.growthStage || ''] || s.growthStage || '',
        status: ({IN_STOCK: '在庫', DEAD: '死亡', SICK: '生病', SOLD: '售出'})[s.status || ''] || s.status || '',
        source: ({SELF_BRED: '自繁', VENDOR: '廠商', EXCHANGE: '交換'})[s.source || ''] || s.source || '',
        arrivalDate: s.arrivalDate || '',
        departureDate: s.departureDate || '',
        cost: s.acquisitionCost || 0,
        salePrice: s.salePrice || 0,
        intendedUse: s.intendedUse || '',
        fatherCode: s.fatherCode || '',
        motherCode: s.motherCode || '',
        studioName: s.studioName || '',
        lastFedDate: s.lastFedDate || '',
        nextFeedDate: s.nextFeedDate || '',
        notes: s.notes || ''
      }
      if (s.id) {
        await loadFeedingRecords(s.id)
      }
    } else {
      ElMessage.error('載入蛇隻資料失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入蛇隻資料失敗', error)
    ElMessage.error('載入蛇隻資料失敗')
  }
}

// 載入餵食記錄
const loadFeedingRecords = async (snakeId: number) => {
  try {
    feedingLoading.value = true
    const response = await feedingApi.getRecentFeedingRecords(snakeId, 10)
    if (response.code === 200) {
      feedingData.value = response.data.map(item => ({
        id: item.id,
        fedDate: item.fedDate,
        foodType: item.foodType,
        quantity: item.quantity,
        cost: item.cost,
        result: item.result,
        notes: item.notes || ''
      }))
    } else {
      ElMessage.error('載入餵食記錄失敗：' + response.message)
      feedingData.value = []
    }
  } catch (error) {
    console.error('載入餵食記錄失敗', error)
    ElMessage.error('載入餵食記錄失敗')
    feedingData.value = []
  } finally {
    feedingLoading.value = false
  }
}

// 返回列表
const goBack = () => {
  router.push('/snakes')
}

// 前往餵食記錄頁面
const goToFeeding = () => {
  router.push(`/feeding?snakeCode=${snakeData.value.code}`)
}

// 編輯基本資料
const handleEditBasic = () => {
  router.push(`/snakes/edit/${snakeData.value.code}`)
}

// 體重記錄操作
const handleAddMeasurement = () => {
  measurementDialogTitle.value = '新增體重記錄'
  const today = new Date().toISOString().split('T')[0]
  measurementForm.value = {
    id: 0,
    date: today || '',
    weight: 0,
    notes: ''
  }
  measurementDialogVisible.value = true
}

const handleEditMeasurement = (row: any) => {
  measurementDialogTitle.value = '編輯體重記錄'
  measurementForm.value = {...row}
  measurementDialogVisible.value = true
}

const handleDeleteMeasurement = async (row: any) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {
      type: 'warning'
    })
    // TODO: 呼叫後端 API 刪除
    measurementData.value = measurementData.value.filter(item => item.id !== row.id)
    ElMessage.success('刪除成功')
  } catch {
    // 取消刪除
  }
}

const handleSaveMeasurement = () => {
  // TODO: 呼叫後端 API 儲存
  if (measurementForm.value.id === 0) {
    // 新增
    measurementData.value.unshift({
      ...measurementForm.value,
      id: Date.now()
    })
  } else {
    // 編輯
    const index = measurementData.value.findIndex(item => item.id === measurementForm.value.id)
    if (index !== -1) {
      measurementData.value[index] = {...measurementForm.value}
    }
  }
  ElMessage.success('儲存成功')
  measurementDialogVisible.value = false
}

// 蛻皮記錄操作
const handleAddShedding = () => {
  sheddingDialogTitle.value = '新增蛻皮記錄'
  const today = new Date().toISOString().split('T')[0]
  sheddingForm.value = {
    id: 0,
    date: today || '',
    status: '完整',
    notes: ''
  }
  sheddingDialogVisible.value = true
}

const handleEditShedding = (row: any) => {
  sheddingDialogTitle.value = '編輯蛻皮記錄'
  sheddingForm.value = {...row}
  sheddingDialogVisible.value = true
}

const handleDeleteShedding = async (row: any) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {
      type: 'warning'
    })
    // TODO: 呼叫後端 API 刪除
    sheddingData.value = sheddingData.value.filter(item => item.id !== row.id)
    ElMessage.success('刪除成功')
  } catch {
    // 取消刪除
  }
}

const handleSaveShedding = () => {
  // TODO: 呼叫後端 API 儲存
  if (sheddingForm.value.id === 0) {
    // 新增
    sheddingData.value.unshift({
      ...sheddingForm.value,
      id: Date.now()
    })
  } else {
    // 編輯
    const index = sheddingData.value.findIndex(item => item.id === sheddingForm.value.id)
    if (index !== -1) {
      sheddingData.value[index] = {...sheddingForm.value}
    }
  }
  ElMessage.success('儲存成功')
  sheddingDialogVisible.value = false
}

// 健康記錄操作
const handleAddHealth = () => {
  healthDialogTitle.value = '新增健康記錄'
  healthForm.value = {
    id: 0,
    date: new Date().toISOString().split('T')[0] || '',
    type: '健康檢查',
    description: '',
    treatment: ''
  }
  healthDialogVisible.value = true
}

const handleEditHealth = (row: any) => {
  healthDialogTitle.value = '編輯健康記錄'
  healthForm.value = {...row}
  healthDialogVisible.value = true
}

const handleDeleteHealth = async (row: any) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {
      type: 'warning'
    })
    // TODO: 呼叫後端 API 刪除
    healthData.value = healthData.value.filter(item => item.id !== row.id)
    ElMessage.success('刪除成功')
  } catch {
    // 取消刪除
  }
}

const handleSaveHealth = () => {
  // TODO: 呼叫後端 API 儲存
  if (healthForm.value.id === 0) {
    // 新增
    healthData.value.unshift({
      ...healthForm.value,
      id: Date.now()
    })
  } else {
    // 編輯
    const index = healthData.value.findIndex(item => item.id === healthForm.value.id)
    if (index !== -1) {
      healthData.value[index] = {...healthForm.value}
    }
  }
  ElMessage.success('儲存成功')
  healthDialogVisible.value = false
}

// 取得狀態類型
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    '在庫': 'success',
    '死亡': 'danger',
    '生病': 'warning',
    '售出': 'info'
  }
  return statusMap[status] || ''
}

// 取得健康記錄類型
const getHealthType = (type: string) => {
  const typeMap: Record<string, string> = {
    '健康檢查': 'success',
    '疾病': 'danger',
    '受傷': 'warning',
    '寄生蟲': 'warning',
    '其他': 'info'
  }
  return typeMap[type] || ''
}

// 取得餵食記錄結果類型
const getResultType = (result: string) => {
  const resultMap: Record<string, string> = {
    '吃': 'success',
    '拒吃': 'danger',
    '脫皮跳過': 'warning',
    '繁殖跳過': 'info'
  }
  return resultMap[result] || ''
}

onMounted(() => {
  loadSnakeData()
})
</script>

<style scoped>
.snake-detail-page {
  padding: 0px 20px 20px 20px;
}

.page-title {
  font-size: 18px;
  font-weight: 500;
}

.info-card {
  margin-top: 20px;
}

.info-card:first-child {
  margin-top: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 響應式設計 */
@media screen and (max-width: 768px) {
  .snake-detail-page {
    padding: 10px;
  }
}
</style>

