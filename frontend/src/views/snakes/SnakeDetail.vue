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
        <el-descriptions-item label="階段">
          <el-tag :type="getStageType(snakeData.stage)" size="small">{{ snakeData.stage }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="目前狀態">
          <el-tag :type="getStatusType(snakeData.status)">
            {{ snakeData.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="來源">
          <el-tag :type="getSourceType(snakeData.source)" size="small">{{ snakeData.source }}</el-tag>
        </el-descriptions-item>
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
        <el-descriptions-item label="耗材更新日期">{{ snakeData.lastSupplyDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工作室">{{ snakeData.studioName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="備註">{{ snakeData.notes || '無' }}</el-descriptions-item>
        <el-descriptions-item label="獸醫備註">{{ snakeData.vetNotes || '-' }}</el-descriptions-item>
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
        <el-table-column prop="result" label="結果" width="120">
          <template #default="{ row }">
            <el-tag :type="getResultType(row.result)">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 交配紀錄（僅母蛇顯示） -->
    <el-card v-if="snakeData.gender === '母'" class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>交配記錄</span>
          <el-button type="primary" size="small" @click="handleAddBreeding">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="breedingData" stripe v-loading="breedingLoading">
        <el-table-column prop="maleSnakeCode" label="公蛇" width="130">
          <template #default="{ row }">
            <router-link v-if="row.maleSnakeCode" :to="`/snakes/detail/${row.maleSnakeCode}`">
              <el-link type="primary">
                {{ row.maleSnakeCode }}
              </el-link>
            </router-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="breedingStartDate" label="交配開始日期" width="130">
          <template #default="{ row }">{{ row.breedingStartDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="breedingEndDate" label="交配結束日期" width="130">
          <template #default="{ row }">{{ row.breedingEndDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="eggLayingDate" label="產卵日期" width="120">
          <template #default="{ row }">{{ row.eggLayingDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="hatchingDate" label="孵化日期" width="120">
          <template #default="{ row }">{{ row.hatchingDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="eggCount" label="生蛋數" width="80" align="center">
          <template #default="{ row }">{{ row.eggCount ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="survivalCount" label="成功存活數" width="100" align="center">
          <template #default="{ row }">{{ row.survivalCount ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="notes" label="備註" min-width="120">
          <template #default="{ row }">{{ row.notes || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditBreeding(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteBreeding(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!breedingLoading && breedingData.length === 0" description="尚無交配記錄" :image-size="60"/>
    </el-card>

    <!-- 體重記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>體重記錄</span>
          <el-button type="primary" size="small" @click="handleAddMeasurement">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="measurementData" stripe v-loading="measurementLoading">
        <el-table-column prop="weighedDate" label="記錄日期" width="120"/>
        <el-table-column prop="weightG" label="體重(g)" width="100">
          <template #default="{ row }">
            {{ row.weightG || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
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
      <el-table :data="sheddingData" stripe v-loading="sheddingLoading">
        <el-table-column prop="shedDate" label="蛻皮日期" width="120"/>
        <el-table-column prop="bluePhaseStartDate" label="霧白開始日期" width="120">
          <template #default="{ row }">{{ row.bluePhaseStartDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="蛻皮狀態" width="120">
          <template #default="{ row }">
            <el-tag :type="getSheddingStatusType(row.status)">
              {{ sheddingStatusLabel[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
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
      <el-table :data="healthData" stripe v-loading="healthLoading">
        <el-table-column prop="recordDate" label="記錄日期" width="120"/>
        <el-table-column label="類型" width="110">
          <template #default="{ row }">
            <el-tag :type="getHealthType(row.type)">
              {{ healthTypeLabel[row.type] || row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述">
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="treatment" label="處理方式">
          <template #default="{ row }">
            {{ row.treatment || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="vetNotes" label="獸醫建議">
          <template #default="{ row }">
            {{ row.vetNotes || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="狀態" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'RESOLVED' ? 'success' : 'warning'" size="small">
              {{ row.status === 'RESOLVED' ? '已解決' : '處理中' }}
            </el-tag>
          </template>
        </el-table-column>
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
              v-model="measurementForm.weighedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="體重(g)">
          <el-input v-model="measurementForm.weightG" type="number"/>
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
              v-model="sheddingForm.shedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="霧白開始日期">
          <el-date-picker
              v-model="sheddingForm.bluePhaseStartDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="蛻皮狀態">
          <el-select v-model="sheddingForm.status" placeholder="請選擇狀態" style="width: 100%">
            <el-option label="完整" value="COMPLETE"/>
            <el-option label="不完整" value="PARTIAL"/>
            <el-option label="人工輔助" value="ASSISTED"/>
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
              v-model="healthForm.recordDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="類型">
          <el-select v-model="healthForm.type" placeholder="請選擇類型" style="width: 100%">
            <el-option label="健康檢查" value="CHECKUP"/>
            <el-option label="疾病" value="ILLNESS"/>
            <el-option label="受傷" value="INJURY"/>
            <el-option label="寄生蟲" value="PARASITE"/>
            <el-option label="其他" value="OTHER"/>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="healthForm.description" type="textarea" :rows="3"/>
        </el-form-item>
        <el-form-item label="處理方式">
          <el-input v-model="healthForm.treatment" type="textarea" :rows="3"/>
        </el-form-item>
        <el-form-item label="獸醫建議">
          <el-input v-model="healthForm.vetNotes" type="textarea" :rows="3" placeholder="若有就醫，請填寫獸醫建議"/>
        </el-form-item>

        <el-form-item label="狀態">
          <el-select v-model="healthForm.status" style="width: 100%">
            <el-option label="處理中" value="ONGOING"/>
            <el-option label="已解決" value="RESOLVED"/>
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="healthForm.notes" type="textarea" :rows="2"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="healthDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveHealth">儲存</el-button>
      </template>
    </el-dialog>
    <!-- 交配記錄對話框 -->
    <el-dialog
        v-model="breedingDialogVisible"
        :title="breedingDialogTitle"
        width="500px"
    >
      <el-form :model="breedingForm" label-width="110px">
        <el-form-item label="公蛇代號">
          <el-select
              v-model="breedingForm.maleSnakeCode"
              placeholder="請選擇公蛇"
              style="width: 100%"
              filterable
          >
            <el-option
                v-for="snake in maleSnakeOptions"
                :key="snake.code"
                :label="snake.label"
                :value="snake.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="交配開始日期">
          <el-date-picker
              v-model="breedingForm.breedingStartDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="交配結束日期">
          <el-date-picker
              v-model="breedingForm.breedingEndDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="產卵日期">
          <el-date-picker
              v-model="breedingForm.eggLayingDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="孵化日期">
          <el-date-picker
              v-model="breedingForm.hatchingDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="生蛋數">
          <el-input v-model="breedingForm.eggCount" type="number" placeholder="選填"/>
        </el-form-item>
        <el-form-item label="成功存活數">
          <el-input v-model="breedingForm.survivalCount" type="number" placeholder="選填"/>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="breedingForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="breedingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveBreeding">儲存</el-button>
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
import {breedingApi, type BreedingRecord} from '@/api/breedingApi'
import {
  weightRecordApi, sheddingRecordApi, healthRecordApi,
  type WeightRecordItem, type SheddingRecordItem, type HealthRecordItem
} from '@/api/recordApi'

const route = useRoute()
const router = useRouter()

// 蛇隻基本資料
const snakeId = ref<number>(0)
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
  lastSupplyDate: '',
  vetNotes: '',
  notes: ''
})

// 計算顯示的品系：優先英文，沒有的話顯示中文
const displayLineage = computed(() => {
  return snakeData.value.morphEn || snakeData.value.morphZh || '-'
})

// 顯示標籤對應
const sheddingStatusLabel: Record<string, string> = {
  COMPLETE: '完整',
  PARTIAL: '不完整',
  ASSISTED: '人工輔助'
}
const healthTypeLabel: Record<string, string> = {
  CHECKUP: '健康檢查',
  ILLNESS: '疾病',
  INJURY: '受傷',
  PARASITE: '寄生蟲',
  OTHER: '其他'
}

// 各記錄資料
const breedingData = ref<BreedingRecord[]>([])
const breedingLoading = ref(false)
const measurementData = ref<WeightRecordItem[]>([])
const measurementLoading = ref(false)
const sheddingData = ref<SheddingRecordItem[]>([])
const sheddingLoading = ref(false)
const healthData = ref<HealthRecordItem[]>([])
const healthLoading = ref(false)
const feedingData = ref<FeedingRecordItem[]>([])
const feedingLoading = ref(false)

// 對話框相關
const measurementDialogVisible = ref(false)
const measurementDialogTitle = ref('新增體重記錄')
const measurementForm = ref({
  id: 0,
  weighedDate: '',
  weightG: 0,
  notes: ''
})

const sheddingDialogVisible = ref(false)
const sheddingDialogTitle = ref('新增蛻皮記錄')
const sheddingForm = ref({
  id: 0,
  shedDate: '',
  bluePhaseStartDate: '' as string | null,
  status: 'COMPLETE' as 'COMPLETE' | 'PARTIAL' | 'ASSISTED',
  notes: ''
})

const breedingDialogVisible = ref(false)
const breedingDialogTitle = ref('新增交配記錄')
const maleSnakeOptions = ref<{ code: string; label: string }[]>([])
const breedingForm = ref({
  id: 0,
  maleSnakeCode: '',
  breedingStartDate: '' as string | null,
  breedingEndDate: '' as string | null,
  eggLayingDate: '' as string | null,
  hatchingDate: '' as string | null,
  eggCount: null as number | null,
  survivalCount: null as number | null,
  notes: ''
})

const healthDialogVisible = ref(false)
const healthDialogTitle = ref('新增健康記錄')
const healthForm = ref({
  id: 0,
  recordDate: '',
  type: 'CHECKUP' as 'ILLNESS' | 'INJURY' | 'PARASITE' | 'CHECKUP' | 'OTHER',
  description: '',
  treatment: '',
  vetNotes: '',
  status: 'ONGOING' as 'ONGOING' | 'RESOLVED',
  notes: ''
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
        lastSupplyDate: s.lastSupplyDate || '',
        vetNotes: s.vetNotes || '',
        notes: s.notes || ''
      }
      if (s.id) {
        snakeId.value = s.id
        const tasks = [
          loadFeedingRecords(s.id),
          loadMeasurements(s.id),
          loadSheddingRecords(s.id),
          loadHealthRecords(s.id)
        ]
        if (s.gender === 'F') tasks.push(loadBreedingRecords(s.id))
        await Promise.all(tasks)
      }
    } else {
      ElMessage.error('載入蛇隻資料失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入蛇隻資料失敗', error)
    ElMessage.error('載入蛇隻資料失敗')
  }
}

// 載入交配記錄
const loadBreedingRecords = async (id: number) => {
  try {
    breedingLoading.value = true
    const response = await breedingApi.getByFemaleSnakeId(id)
    if (response.code === 200) {
      breedingData.value = response.data
    } else {
      ElMessage.error('載入交配記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入交配記錄失敗', error)
  } finally {
    breedingLoading.value = false
  }
}

// 載入餵食記錄
const loadFeedingRecords = async (id: number) => {
  try {
    feedingLoading.value = true
    const response = await feedingApi.getRecentFeedingRecords(id, 10)
    if (response.code === 200) {
      feedingData.value = response.data
    } else {
      ElMessage.error('載入餵食記錄失敗：' + response.message)
      feedingData.value = []
    }
  } catch (error) {
    console.error('載入餵食記錄失敗', error)
    feedingData.value = []
  } finally {
    feedingLoading.value = false
  }
}

// 載入體重記錄
const loadMeasurements = async (id: number) => {
  try {
    measurementLoading.value = true
    const response = await weightRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      measurementData.value = response.data
    } else {
      ElMessage.error('載入體重記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入體重記錄失敗', error)
  } finally {
    measurementLoading.value = false
  }
}

// 載入蛻皮記錄
const loadSheddingRecords = async (id: number) => {
  try {
    sheddingLoading.value = true
    const response = await sheddingRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      sheddingData.value = response.data
    } else {
      ElMessage.error('載入蛻皮記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入蛻皮記錄失敗', error)
  } finally {
    sheddingLoading.value = false
  }
}

// 載入健康記錄
const loadHealthRecords = async (id: number) => {
  try {
    healthLoading.value = true
    const response = await healthRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      healthData.value = response.data
    } else {
      ElMessage.error('載入健康記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入健康記錄失敗', error)
  } finally {
    healthLoading.value = false
  }
}


// 前往餵食記錄頁面
const goToFeeding = () => {
  router.push(`/feeding?snakeCode=${snakeData.value.code}`)
}

// 前往蛇隻詳細資料頁面
const goToSnakeDetail = (snakeCode: string) => {
  router.push(`/snakes/detail/${snakeCode}`)
}

// 編輯基本資料
const handleEditBasic = () => {
  router.push(`/snakes/edit/${snakeData.value.code}`)
}

// 交配記錄操作
const loadMaleSnakeOptions = async () => {
  try {
    const res = await snakeApi.getAllSnakes()
    if (res.code === 200) {
      const currentSpecies = snakeData.value.species
      maleSnakeOptions.value = res.data
        .filter(s => s.gender === 'M' && s.speciesName === currentSpecies && s.status === 'IN_STOCK')
        .map(s => ({
          code: s.code,
          label: s.morphEn ? `${s.code}（${s.morphEn}）` : s.code
        }))
    }
  } catch (error) {
    console.error('載入公蛇列表失敗', error)
  }
}

const handleAddBreeding = async () => {
  breedingDialogTitle.value = '新增交配記錄'
  breedingForm.value = {
    id: 0,
    maleSnakeCode: '',
    breedingStartDate: new Date().toISOString().split('T')[0] ?? null,
    breedingEndDate: null,
    eggLayingDate: null,
    hatchingDate: null,
    eggCount: null,
    survivalCount: null,
    notes: ''
  }
  await loadMaleSnakeOptions()
  breedingDialogVisible.value = true
}

const handleEditBreeding = async (row: BreedingRecord) => {
  breedingDialogTitle.value = '編輯交配記錄'
  breedingForm.value = {
    id: row.id ?? 0,
    maleSnakeCode: row.maleSnakeCode || '',
    breedingStartDate: row.breedingStartDate || null,
    breedingEndDate: row.breedingEndDate || null,
    eggLayingDate: row.eggLayingDate || null,
    hatchingDate: row.hatchingDate || null,
    eggCount: row.eggCount ?? null,
    survivalCount: row.survivalCount ?? null,
    notes: row.notes || ''
  }
  await loadMaleSnakeOptions()
  breedingDialogVisible.value = true
}

const handleDeleteBreeding = async (row: BreedingRecord) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆交配記錄嗎？', '警告', {type: 'warning'})
    const response = await breedingApi.delete(row.id!)
    if (response.code === 200) {
      breedingData.value = breedingData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveBreeding = async () => {
  try {
    const form = breedingForm.value
    const payload = {
      femaleSnakeId: snakeId.value,
      maleSnakeCode: form.maleSnakeCode || null,
      breedingStartDate: form.breedingStartDate || null,
      breedingEndDate: form.breedingEndDate || null,
      eggLayingDate: form.eggLayingDate || null,
      hatchingDate: form.hatchingDate || null,
      eggCount: form.eggCount !== null ? Number(form.eggCount) : null,
      survivalCount: form.survivalCount !== null ? Number(form.survivalCount) : null,
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await breedingApi.create(payload as any)
      if (response.code === 200) {
        breedingData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await breedingApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = breedingData.value.findIndex(item => item.id === form.id)
        if (index !== -1) breedingData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    breedingDialogVisible.value = false
  } catch (error) {
    console.error('儲存交配記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 體重記錄操作
const handleAddMeasurement = () => {
  measurementDialogTitle.value = '新增體重記錄'
  const today = new Date().toISOString().split('T')[0]
  measurementForm.value = {
    id: 0,
    weighedDate: today || '',
    weightG: 0,
    notes: ''
  }
  measurementDialogVisible.value = true
}

const handleEditMeasurement = (row: WeightRecordItem) => {
  measurementDialogTitle.value = '編輯體重記錄'
  measurementForm.value = {
    id: row.id,
    weighedDate: row.weighedDate,
    weightG: row.weightG,
    notes: row.notes || ''
  }
  measurementDialogVisible.value = true
}

const handleDeleteMeasurement = async (row: WeightRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {type: 'warning'})
    const response = await weightRecordApi.delete(row.id)
    if (response.code === 200) {
      measurementData.value = measurementData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveMeasurement = async () => {
  try {
    const form = measurementForm.value
    const payload = {
      snakeId: snakeId.value,
      weighedDate: form.weighedDate,
      weightG: Number(form.weightG),
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await weightRecordApi.create(payload as any)
      if (response.code === 200) {
        measurementData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await weightRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = measurementData.value.findIndex(item => item.id === form.id)
        if (index !== -1) measurementData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    measurementDialogVisible.value = false
  } catch (error) {
    console.error('儲存體重記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 蛻皮記錄操作
const handleAddShedding = () => {
  sheddingDialogTitle.value = '新增蛻皮記錄'
  const today = new Date().toISOString().split('T')[0]
  sheddingForm.value = {
    id: 0,
    shedDate: today || '',
    bluePhaseStartDate: null,
    status: 'COMPLETE',
    notes: ''
  }
  sheddingDialogVisible.value = true
}

const handleEditShedding = (row: SheddingRecordItem) => {
  sheddingDialogTitle.value = '編輯蛻皮記錄'
  sheddingForm.value = {
    id: row.id,
    shedDate: row.shedDate,
    bluePhaseStartDate: row.bluePhaseStartDate || null,
    status: row.status,
    notes: row.notes || ''
  }
  sheddingDialogVisible.value = true
}

const handleDeleteShedding = async (row: SheddingRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {type: 'warning'})
    const response = await sheddingRecordApi.delete(row.id)
    if (response.code === 200) {
      sheddingData.value = sheddingData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveShedding = async () => {
  try {
    const form = sheddingForm.value
    const payload = {
      snakeId: snakeId.value,
      shedDate: form.shedDate,
      bluePhaseStartDate: form.bluePhaseStartDate || null,
      status: form.status,
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await sheddingRecordApi.create(payload as any)
      if (response.code === 200) {
        sheddingData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await sheddingRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = sheddingData.value.findIndex(item => item.id === form.id)
        if (index !== -1) sheddingData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    sheddingDialogVisible.value = false
  } catch (error) {
    console.error('儲存蛻皮記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 健康記錄操作
const handleAddHealth = () => {
  healthDialogTitle.value = '新增健康記錄'
  const today = new Date().toISOString().split('T')[0]
  healthForm.value = {
    id: 0,
    recordDate: today || '',
    type: 'CHECKUP',
    description: '',
    treatment: '',
    vetNotes: '',
    status: 'ONGOING',
    notes: ''
  }
  healthDialogVisible.value = true
}

const handleEditHealth = (row: HealthRecordItem) => {
  healthDialogTitle.value = '編輯健康記錄'
  healthForm.value = {
    id: row.id,
    recordDate: row.recordDate,
    type: row.type,
    description: row.description || '',
    treatment: row.treatment || '',
    vetNotes: row.vetNotes || '',
    status: row.status,
    notes: row.notes || ''
  }
  healthDialogVisible.value = true
}

const handleDeleteHealth = async (row: HealthRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {type: 'warning'})
    const response = await healthRecordApi.delete(row.id)
    if (response.code === 200) {
      healthData.value = healthData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveHealth = async () => {
  try {
    const form = healthForm.value
    const payload = {
      snakeId: snakeId.value,
      recordDate: form.recordDate,
      type: form.type,
      description: form.description,
      treatment: form.treatment,
      vetNotes: form.vetNotes,
      status: form.status,
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await healthRecordApi.create(payload as any)
      if (response.code === 200) {
        healthData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await healthRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = healthData.value.findIndex(item => item.id === form.id)
        if (index !== -1) healthData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    healthDialogVisible.value = false
  } catch (error) {
    console.error('儲存健康記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 取得階段標籤類型
const getStageType = (stage: string) => {
  const map: Record<string, string> = {
    '幼體': 'info', '亞成': '', '成體': 'warning', '繁殖': 'danger'
  }
  return map[stage] ?? ''
}

// 取得來源標籤類型
const getSourceType = (source: string) => {
  const map: Record<string, string> = {
    '自繁': 'success', '廠商': 'info', '交換': 'warning'
  }
  return map[source] ?? ''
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
    CHECKUP: 'success',
    ILLNESS: 'danger',
    INJURY: 'warning',
    PARASITE: 'warning',
    OTHER: 'info'
  }
  return typeMap[type] || ''
}

// 取得蛻皮狀態類型
const getSheddingStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    COMPLETE: 'success',
    PARTIAL: 'warning',
    ASSISTED: 'info'
  }
  return statusMap[status] || ''
}


// 取得餵食記錄結果類型（根據中文值判斷顏色）
const getResultType = (result: string) => {
  const resultMap: Record<string, string> = {
    '接受': 'success',
    '拒食': 'danger',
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
  padding: 0 20px 20px 20px;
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
