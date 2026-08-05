<template>
  <div class="feeding-page">
    <!-- 今日待餵區塊 -->
    <el-card class="today-feed-card">
      <template #header>
        <div class="card-header">
          <span class="title">今日待餵</span>
          <el-tag type="danger" v-if="todaySnakes.length > 0">{{ todaySnakes.length }} 隻待餵</el-tag>
        </div>
      </template>
      <el-table :data="todaySnakes" stripe v-loading="loading">
        <el-table-column type="index" label="序號" width="60" align="center"/>
        <el-table-column prop="code" label="蛇代號" width="140">
          <template #default="{ row }">
            <router-link :to="`/snakes/detail/${row.code}`">
              <el-link type="primary">{{ row.code }}</el-link>
            </router-link>
          </template>
        </el-table-column>
        <el-table-column label="性別" width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 'M'" type="primary" size="small">公</el-tag>
            <el-tag v-else-if="row.gender === 'F'" type="danger" size="small">母</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="speciesName" label="品種" width="70"/>
        <el-table-column label="品系" width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.morphEn || row.morphZh || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="階段" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getStageType(row.growthStage)">{{ row.growthStageLabel || row.growthStage }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次飼料" width="120">
          <template #default="{ row }">
            {{ row.lastFedFeederNames || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="上次進食日期" width="120">
          <template #default="{ row }">
            {{ row.lastFedDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="餵食週期" width="90" align="center">
          <template #default="{ row }">
            {{ row.feedIntervalDays ? row.feedIntervalDays + '天' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="下次餵食" width="130">
          <template #default="{ row }">
            {{ row.nextFeedDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openFeedDialog(row)">記錄</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && todaySnakes.length === 0" description="今日無待餵蛇隻" :image-size="60"/>
    </el-card>

    <!-- 餵食情況區塊 -->
    <el-card class="feed-status-card">
      <template #header>
        <div class="card-header">
          <span class="title">餵食情況</span>
        </div>
      </template>

      <!-- 搜尋欄 -->
      <div class="search-bar">
        <el-input
            v-model="searchCode"
            placeholder="搜尋蛇代號"
            clearable
            style="width: 200px"
        />
        <el-input
            v-model="searchSpeciesMorph"
            placeholder="搜尋品種或品系"
            clearable
            style="width: 200px"
        />
      </div>

      <!-- 餵食情況表格 -->
      <el-table :data="filteredSnakes" stripe v-loading="loading" style="margin-top: 12px">
        <el-table-column type="index" label="序號" width="60" align="center"/>
        <el-table-column label="蛇代號" width="140">
          <template #default="{ row }">
            <router-link :to="`/snakes/detail/${row.code}`">
              <el-link type="primary">{{ row.code }}</el-link>
            </router-link>
            <el-tooltip v-if="!row.feedIntervalDays || !row.lastFedDate || !row.nextFeedDate" placement="top">
              <template #content>
                <div>缺少以下資料：</div>
                <div v-if="!row.lastFedDate">• 上次進食日期</div>
                <div v-if="!row.feedIntervalDays">• 餵食週期</div>
                <div v-if="!row.nextFeedDate">• 下次餵食日期</div>
              </template>
              <el-icon color="#E6A23C" style="margin-left: 4px; vertical-align: middle;">
                <Warning/>
              </el-icon>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="性別" width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 'M'" type="primary" size="small">{{ row.genderLabel || '公' }}</el-tag>
            <el-tag v-else-if="row.gender === 'F'" type="danger" size="small">{{ row.genderLabel || '母' }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="speciesName" label="品種" width="70"/>
        <el-table-column label="品系" width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.morphEn || row.morphZh || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="階段" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="getStageType(row.growthStage)">{{ row.growthStageLabel || row.growthStage }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次飼料" width="120">
          <template #default="{ row }">
            {{ row.lastFedFeederNames || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="上次進食日期" width="120">
          <template #default="{ row }">
            {{ row.lastFedDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="餵食週期" width="90" align="center">
          <template #default="{ row }">
            {{ row.feedIntervalDays ? row.feedIntervalDays + '天' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="原預定餵食日期" width="130">
          <template #default="{ row }">
            {{ row.nextFeedDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openFeedDialog(row)">記錄</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 餵食記錄 Dialog -->
    <el-dialog v-model="feedDialogVisible" title="記錄餵食" width="580px" :close-on-click-modal="false">
      <el-form ref="feedFormRef" :model="feedForm" :rules="feedFormRules" label-width="100px">
        <el-form-item label="蛇代號">
          <el-input :value="feedForm.snakeCode" disabled/>
        </el-form-item>
        <el-form-item label="餵食日期" prop="fedDate">
          <el-date-picker
              v-model="feedForm.fedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="autoFillNextFeedDate"
          />
        </el-form-item>
        <el-form-item label="結果">
          <el-radio-group v-model="feedForm.result">
            <el-radio value="ATE">接受</el-radio>
            <el-radio value="REFUSED">拒食</el-radio>
            <el-radio value="SKIPPED_SHEDDING">脫皮跳過</el-radio>
            <el-radio value="SKIPPED_BREEDING">繁殖跳過</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 飼料列表（只有接受時顯示） -->
        <el-form-item label="飼料" v-if="feedForm.result === 'ATE'">
          <div style="width: 100%">
            <div v-for="(item, index) in feedForm.foodItems" :key="index" style="margin-bottom: 8px">
              <el-row :gutter="8" align="middle">
                <el-col :span="14">
                  <el-form-item :prop="`foodItems.${index}.feederProductId`" :rules="foodItemFeederProductIdRules" :show-message="false" label-width="0" style="margin-bottom: 0">
                    <el-select v-model="item.feederProductId" placeholder="選擇飼料" style="width: 100%">
                      <el-option
                          v-for="p in feederProducts"
                          :key="p.id"
                          :label="`${p.name}`"
                          :value="p.id"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item :prop="`foodItems.${index}.quantity`" :rules="foodItemQuantityRules" :show-message="false" label-width="0" style="margin-bottom: 0">
                    <el-input-number
                        v-model="item.quantity"
                        :precision="0"
                        style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="4">
                  <el-button
                      type="danger"
                      size="small"
                      @click="removeFoodItem(index)"
                      :disabled="feedForm.foodItems.length === 1"
                  >刪除
                  </el-button>
                </el-col>
              </el-row>
            </div>
            <!-- 純粹用來顯示整體錯誤訊息，刻意不包住上面的欄位，避免 Element Plus 的
                 .el-form-item.is-error 樣式往下波及所有巢狀 input（不分是哪一列出錯都會標紅）。
                 margin-bottom 需明確指定，否則會被 .el-form-item .el-form-item{margin-bottom:0}
                 這條巢狀規則蓋掉，導致絕對定位的錯誤文字跟下方的「＋新增飼料」按鈕重疊 -->
            <el-form-item prop="foodItems" label-width="0" style="margin-bottom: 18px"/>
            <el-button type="primary" plain size="small" @click="addFoodItem" style="width: 100%">
              ＋ 新增飼料
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="下次餵食" prop="nextFeedDate">
          <el-date-picker
              v-model="feedForm.nextFeedDate"
              type="date"
              placeholder="選擇下次餵食日"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="feedForm.notes" type="textarea" :rows="2" placeholder="選填"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleFeedSubmit">儲存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {ref, computed, watch, onMounted} from 'vue'
import {ElMessage} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {Warning} from '@element-plus/icons-vue'
import type {SnakeData} from '@/api/snakeApi'
import {feedingApi, type FeederProduct} from '@/api/feedingApi'
import {useSnakeStore} from '@/stores/snakeStore'
import {createFeedingRecordFormRules, foodItemFeederProductIdRules, foodItemQuantityRules} from '@/validators/feedingRecordRules'

// ── 常數 ──────────────────────────────────────────────
const _now = new Date()
const TODAY: string = [
  _now.getFullYear(),
  String(_now.getMonth() + 1).padStart(2, '0'),
  String(_now.getDate()).padStart(2, '0')
].join('-')

// ── 資料 ──────────────────────────────────────────────
const loading = ref(false)
const submitting = ref(false)
const snakeStore = useSnakeStore()
const snakes = computed(() =>
  snakeStore.snakes.filter(s => s.status === 'IN_STOCK' || s.status === 'SICK')
)
const feederProducts = ref<FeederProduct[]>([])
const searchCode = ref('')
const searchSpeciesMorph = ref('')

// ── 載入資料 ──────────────────────────────────────────
onMounted(async () => {
  loading.value = true
  try {
    const [productRes] = await Promise.all([
      feedingApi.getFeederProducts(),
      snakeStore.loadAll(),
    ])
    if (productRes.data) feederProducts.value = productRes.data
  } catch (e) {
    ElMessage.error('資料載入失敗')
  } finally {
    loading.value = false
  }
})

// ── 今日待餵 ──────────────────────────────────────────
const todaySnakes = computed(() =>
    snakes.value.filter(s => s.nextFeedDate === TODAY)
)

// ── 餵食情況列表 ──────────────────────────────────────
const filteredSnakes = computed(() => {
  const filtered = snakes.value.filter(s => {
    // 如果下次餵食日期是今天，只顯示在「今日待餵」區塊，不在此顯示
    if (s.nextFeedDate === TODAY) return false

    // 檢查是否缺少關鍵欄位（餵食週期、上次進食日期、下次餵食日期）
    const missingData = !s.feedIntervalDays || !s.lastFedDate || !s.nextFeedDate

    // 如果缺少任何一個關鍵欄位，顯示（需要設定或餵食）
    if (missingData) return true

    // 所有欄位都有，計算上次進食日期與今天的間隔天數
    const daysSinceLastFed = Math.floor(
        (new Date(TODAY).getTime() - new Date(s.lastFedDate!).getTime()) / (1000 * 60 * 60 * 24)
    )

    // 只顯示週期超過或等於餵食週期的蛇隻
    return daysSinceLastFed >= s.feedIntervalDays!
  }).filter(s => {
    // 搜尋欄過濾：蛇代號
    if (searchCode.value && !s.code.toLowerCase().includes(searchCode.value.toLowerCase())) {
      return false
    }

    // 搜尋欄過濾：品種或品系
    if (searchSpeciesMorph.value) {
      const searchTerm = searchSpeciesMorph.value.toLowerCase()
      const matchesSpecies = s.speciesName?.toLowerCase().includes(searchTerm)
      const matchesMorphEn = s.morphEn?.toLowerCase().includes(searchTerm)
      const matchesMorphZh = s.morphZh?.toLowerCase().includes(searchTerm)
      if (!matchesSpecies && !matchesMorphEn && !matchesMorphZh) {
        return false
      }
    }

    return true
  })

  // 排序：缺少關鍵欄位的排最前（置頂），其次是超過天數最多的
  return filtered.sort((a, b) => {
    const aMissingData = !a.feedIntervalDays || !a.lastFedDate || !a.nextFeedDate
    const bMissingData = !b.feedIntervalDays || !b.lastFedDate || !b.nextFeedDate

    // 缺少資料的優先顯示
    if (aMissingData && !bMissingData) return -1
    if (!aMissingData && bMissingData) return 1
    if (aMissingData && bMissingData) return 0 // 兩個都缺資料，維持原順序

    // 都沒缺資料，按超過天數排序
    const getDaysOver = (s: SnakeData) => {
      if (!s.lastFedDate || !s.feedIntervalDays) return 0
      const daysSince = Math.floor(
          (new Date(TODAY).getTime() - new Date(s.lastFedDate).getTime()) / (1000 * 60 * 60 * 24)
      )
      return daysSince - s.feedIntervalDays
    }

    return getDaysOver(b) - getDaysOver(a)
  })
})

// ── Label / Type 映射 ────────────────────────────────
type TagType = '' | 'success' | 'info' | 'warning' | 'danger'

const stageTypeMap: Record<string, TagType> = {
  JUVENILE: 'info', SUB_ADULT: '', ADULT: 'warning', BREEDER: 'danger'
}
const getStageType = (stage: string): TagType => stageTypeMap[stage] ?? ''


// ── 記錄餵食 Dialog ───────────────────────────────────
const feedDialogVisible = ref(false)

const feedForm = ref<{
  snakeId: number
  snakeCode: string
  feedIntervalDays: number | null
  fedDate: string
  result: string
  nextFeedDate: string
  notes: string
  foodItems: Array<{ feederProductId: number; quantity: number }>
}>({
  snakeId: 0,
  snakeCode: '',
  feedIntervalDays: null,
  fedDate: TODAY,
  result: 'ATE',
  nextFeedDate: '',
  notes: '',
  foodItems: [{feederProductId: 0, quantity: 1}],
})
const feedFormRef = ref<FormInstance>()
const feedFormRules: FormRules = createFeedingRecordFormRules({ formData: feedForm })

const openFeedDialog = (row: SnakeData) => {
  const defaultProductId = row.lastFedFeederProductId ?? feederProducts.value[0]?.id ?? 0
  feedForm.value = {
    snakeId: row.id ?? 0,
    snakeCode: row.code,
    feedIntervalDays: row.feedIntervalDays ?? null,
    fedDate: TODAY,
    result: 'ATE',
    nextFeedDate: computeNextFeedDate(TODAY, row.feedIntervalDays ?? null),
    notes: '',
    foodItems: [{feederProductId: defaultProductId, quantity: 1}],
  }
  feedFormRef.value?.clearValidate()
  feedDialogVisible.value = true
}

function computeNextFeedDate(fromDate: string, intervalDays: number | null): string {
  if (!intervalDays) return ''
  const d = new Date(fromDate)
  d.setDate(d.getDate() + intervalDays)
  return d.toISOString().split('T')[0]!
}

const autoFillNextFeedDate = () => {
  // 拒食不自動預設下次餵食日期，next_feed_date 維持原值，讓蛇隻自然落回「餵食情況」區塊
  if (feedForm.value.result === 'REFUSED') return
  if (feedForm.value.fedDate && feedForm.value.feedIntervalDays) {
    feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
  }
}

// 結果改變時重設飼料列表，並自動計算下次餵食日期
watch(() => feedForm.value.result, (newResult) => {
  if (newResult !== 'ATE') {
    feedForm.value.foodItems = []
    if (newResult === 'REFUSED') {
      // 拒食：不自動預設下次餵食日期，next_feed_date 維持原值不送出更新
      feedForm.value.nextFeedDate = ''
    } else if (feedForm.value.feedIntervalDays && feedForm.value.fedDate) {
      // 脫皮跳過、繁殖跳過屬於計畫性跳過，自動設定下次餵食日期為餵食日期加上間隔天數
      feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
    }
  } else if (feedForm.value.foodItems.length === 0) {
    const defaultProductId = feederProducts.value[0]?.id ?? 0
    feedForm.value.foodItems = [{feederProductId: defaultProductId, quantity: 1}]
  }
})

const addFoodItem = () => {
  const defaultProductId = feederProducts.value[0]?.id ?? 0
  feedForm.value.foodItems.push({feederProductId: defaultProductId, quantity: 1})
}

const removeFoodItem = (index: number) => {
  if (feedForm.value.foodItems.length > 1) {
    feedForm.value.foodItems.splice(index, 1)
    feedFormRef.value?.clearValidate()
  }
}

const handleFeedSubmit = async () => {
  try {
    await feedFormRef.value?.validate()
  } catch {
    return
  }
  if (!feedForm.value.snakeId) {
    ElMessage.error('蛇隻 ID 遺失，請重新開啟記錄視窗')
    return
  }

  submitting.value = true
  try {
    await feedingApi.createFeedingRecord({
      snakeId: feedForm.value.snakeId,
      fedDate: feedForm.value.fedDate,
      result: feedForm.value.result,
      nextFeedDate: feedForm.value.nextFeedDate || undefined,
      notes: feedForm.value.notes || undefined,
      items: feedForm.value.result === 'ATE' ? feedForm.value.foodItems : undefined,
    })
    // 更新本地資料（不重新 fetch）
    const snake = snakes.value.find(s => s.id === feedForm.value.snakeId)
    if (snake) {
      if (feedForm.value.result === 'ATE') {
        snake.lastFedDate = feedForm.value.fedDate
        const items = feedForm.value.foodItems
        snake.lastFedFeederNames = items
          .map(i => feederProducts.value.find(p => p.id === i.feederProductId)?.name ?? '')
          .filter(Boolean)
          .join('、') || undefined
        snake.lastFedFeederProductId = items.length === 1 ? items[0]?.feederProductId : undefined
      }
      if (feedForm.value.nextFeedDate) {
        snake.nextFeedDate = feedForm.value.nextFeedDate
      }
    }

    ElMessage.success('餵食記錄儲存成功')
    feedDialogVisible.value = false
  } catch (e) {
    ElMessage.error('儲存失敗，請稍後再試')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.feeding-page {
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

.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>
