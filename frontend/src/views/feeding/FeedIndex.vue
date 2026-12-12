<template>
  <div class="feeding-page">
    <!-- 今日待餵區塊 -->
    <el-card class="today-feed-card">
      <template #header>
        <div class="card-header">
          <span class="title">今日待餵</span>
          <div class="header-actions">
            <el-button
                type="primary"
                size="small"
                :disabled="selectedSnakes.length === 0"
                :loading="batchSubmitting"
                @click="openBatchConfirm"
            >快速記錄已勾選（{{ selectedSnakes.length }} 隻）</el-button>
            <el-tag type="danger" v-if="todaySnakes.length > 0">{{ todaySnakes.length }} 隻待餵</el-tag>
          </div>
        </div>
      </template>
      <!-- 點整列（蛇代號連結、按鈕除外）等同點勾選框；按住 Shift 可範圍選取 -->
      <el-table
          :data="todaySnakes"
          stripe
          v-loading="loading"
          :row-class-name="todayRowClassName"
          @row-click="handleTodayRowClick"
      >
        <!-- 勾選欄：自訂而非 type="selection"，才能在停用的勾選框顯示原因；全選只勾可以記錄的蛇 -->
        <el-table-column width="50" align="center">
          <template #header>
            <el-checkbox
                :model-value="allEligibleSelected"
                :indeterminate="someEligibleSelected"
                :disabled="eligibleTodaySnakes.length === 0"
                @change="toggleSelectAll"
            />
          </template>
          <template #default="{ row }">
            <!-- 停用的勾選框不會觸發滑鼠事件，用 span 包住才能顯示停用原因 -->
            <!-- 勾選框的點擊由 span 接手（需要 Shift 狀態），阻止預設勾選與冒泡到 row-click，避免重複切換 -->
            <el-tooltip :disabled="!quickFeedDisabledReason(row)" :content="quickFeedDisabledReason(row)" placement="top">
              <span @click.stop.prevent="handleSelectClick(row, $event)">
                <el-checkbox
                    :model-value="isSelected(row)"
                    :disabled="!!quickFeedDisabledReason(row)"
                />
              </span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column type="index" label="序號" width="60" align="center"/>
        <el-table-column prop="code" label="蛇代號" width="140">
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

    <!-- 批次快速記錄確認 Dialog -->
    <el-dialog
        v-model="batchConfirmVisible"
        :title="`快速記錄（${batchRows.length} 隻）`"
        width="860px"
        :close-on-click-modal="false"
    >
      <el-table :data="batchRows" stripe max-height="420">
        <el-table-column type="index" label="序號" width="60" align="center"/>
        <el-table-column label="蛇代號" width="120">
          <template #default="{ row }">{{ row.snake.code }}</template>
        </el-table-column>
        <el-table-column label="飼料（同上一餐）" min-width="150">
          <template #default="{ row }">{{ row.snake.lastFedFeederSummary || row.snake.lastFedFeederNames }}</template>
        </el-table-column>
        <!-- 週期：改了會存成這隻蛇的自訂週期；錯誤時標紅並顯示訊息，按儲存時整批檢查 -->
        <el-table-column label="餵食週期" width="320">
          <template #default="{ row }">
            <div style="display:flex; gap:6px; align-items:center">
              <el-input-number
                  v-model="row.interval"
                  :precision="0"
                  :value-on-clear="null"
                  :class="{ 'is-invalid': row.error }"
                  style="width: 120px"
                  @change="handleBatchIntervalChange(row)"
              />
              <span>天</span>
              <el-button
                  class="default-cursor-when-disabled"
                  type="primary"
                  plain
                  size="small"
                  :disabled="row.interval === row.defaultInterval"
                  @click="resetBatchInterval(row)"
              >回到品種預設</el-button>
            </div>
            <div v-if="row.error" class="batch-error">{{ row.error }}</div>
          </template>
        </el-table-column>
        <el-table-column label="下次餵食" width="120">
          <template #default="{ row }">{{ isValidFeedInterval(row.interval) ? addDays(TODAY, row.interval) : '-' }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="batchConfirmVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchSubmitting" @click="handleBatchQuickFeed">儲存</el-button>
      </template>
    </el-dialog>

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
                      class="default-cursor-when-disabled"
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

        <el-form-item label="餵食週期" prop="feedIntervalDays">
          <div style="display:flex; gap:8px; width:100%; align-items:center">
            <el-input-number
                v-model="feedForm.feedIntervalDays"
                :precision="0"
                :value-on-clear="null"
                placeholder="尚未設定"
                style="flex:1"
                @change="handleFeedIntervalChange"
            />
            <span>天</span>
            <el-button
                class="default-cursor-when-disabled"
                type="primary"
                plain
                size="small"
                :disabled="feedForm.feedIntervalDays === feedForm.defaultFeedIntervalDays"
                @click="resetToDefaultInterval"
            >回到品種預設</el-button>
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
import { todayLocal, addDays } from '@/utils/dateUtils'
import {ref, computed, watch, onMounted, nextTick} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {Warning} from '@element-plus/icons-vue'
import type {SnakeData} from '@/api/snakeApi'
import {feedingApi, type FeederProduct} from '@/api/feedingApi'
import {useSnakeStore} from '@/stores/snakeStore'
import {createFeedingRecordFormRules, foodItemFeederProductIdRules, foodItemQuantityRules, isValidFeedInterval, FEED_INTERVAL_RANGE_MESSAGE} from '@/validators/feedingRecordRules'

// ── 常數 ──────────────────────────────────────────────
const TODAY: string = todayLocal()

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
// 資料不完整（顯示驚嘆號）：缺餵食週期、上次進食日期或下次餵食日期
const isMissingFeedData = (s: SnakeData) => !s.feedIntervalDays || !s.lastFedDate || !s.nextFeedDate

// 排序：有驚嘆號的排最上面；其次餵食週期由短到長，週期相同依蛇代號；未設定週期的排最後
const todaySnakes = computed(() =>
    snakes.value
        .filter(s => s.nextFeedDate === TODAY)
        .sort((a, b) => {
          const am = isMissingFeedData(a)
          const bm = isMissingFeedData(b)
          if (am !== bm) return am ? -1 : 1
          const ai = a.feedIntervalDays
          const bi = b.feedIntervalDays
          if (ai && bi && ai !== bi) return ai - bi
          if (ai && !bi) return -1
          if (!ai && bi) return 1
          return a.code.localeCompare(b.code)
        })
)

// ── 批次快速記錄 ──────────────────────────────────────
// 回傳不能快速記錄的原因；可以時回傳空字串
const quickFeedDisabledReason = (row: SnakeData): string => {
  if (!row.lastFedFeederNames) return '尚無餵食記錄，請用「記錄」新增'
  if (!row.feedIntervalDays) return '未設定餵食週期'
  return ''
}

const selectedIds = ref<Set<number>>(new Set())
const eligibleTodaySnakes = computed(() => todaySnakes.value.filter(s => !quickFeedDisabledReason(s)))
// 只算仍在今日待餵且可記錄的蛇：記錄成功的蛇離開列表後自動不算
const selectedSnakes = computed(() =>
    eligibleTodaySnakes.value.filter(s => s.id != null && selectedIds.value.has(s.id))
)
const allEligibleSelected = computed(() =>
    eligibleTodaySnakes.value.length > 0 && selectedSnakes.value.length === eligibleTodaySnakes.value.length
)
const someEligibleSelected = computed(() => selectedSnakes.value.length > 0 && !allEligibleSelected.value)

const isSelected = (row: SnakeData) => row.id != null && selectedIds.value.has(row.id)

// 上一次點選的蛇，Shift 範圍選取的起點
const lastClickedId = ref<number | null>(null)

// 點勾選框或點整列：一般點擊切換這一隻；按住 Shift 時，從上一次點的蛇到這一隻之間全部設成同一狀態（跳過不能記錄的）
const handleSelectClick = (row: SnakeData, event?: MouseEvent) => {
  if (row.id == null || quickFeedDisabledReason(row)) return
  const willSelect = !selectedIds.value.has(row.id)
  const next = new Set(selectedIds.value)
  const list = todaySnakes.value
  const from = event?.shiftKey && lastClickedId.value != null
      ? list.findIndex(s => s.id === lastClickedId.value)
      : -1
  const to = list.findIndex(s => s.id === row.id)
  if (from !== -1 && to !== -1) {
    const [start, end] = from < to ? [from, to] : [to, from]
    for (const s of list.slice(start, end + 1)) {
      if (s.id == null || quickFeedDisabledReason(s)) continue
      if (willSelect) next.add(s.id)
      else next.delete(s.id)
    }
  } else if (willSelect) {
    next.add(row.id)
  } else {
    next.delete(row.id)
  }
  selectedIds.value = next
  lastClickedId.value = row.id
}

// 點整列：點到連結、按鈕時維持原功能，不切換勾選
const handleTodayRowClick = (row: SnakeData, _column: unknown, event: MouseEvent) => {
  if ((event.target as HTMLElement).closest('a, button')) return
  handleSelectClick(row, event)
}

const todayRowClassName = ({row}: { row: SnakeData }) =>
    quickFeedDisabledReason(row) ? '' : 'selectable-row'

// 全選只勾可以記錄的蛇；已全選時再按則全部取消
const toggleSelectAll = () => {
  selectedIds.value = allEligibleSelected.value
      ? new Set()
      : new Set(eligibleTodaySnakes.value.map(s => s.id!))
}

const batchConfirmVisible = ref(false)
const batchSubmitting = ref(false)

// 確認視窗每一列：可調整週期（存成該蛇的自訂週期）
interface BatchRow {
  snake: SnakeData
  interval: number | null          // 視窗中目前的週期
  originalInterval: number | null  // 開啟視窗時的生效週期，清空時還原用
  defaultInterval: number | null   // 品種預設週期
  reset: boolean                   // 是否按了「回到品種預設」
  error: string                    // 週期欄位的錯誤訊息，空字串代表正確
}
const batchRows = ref<BatchRow[]>([])

const openBatchConfirm = () => {
  if (selectedSnakes.value.length === 0) return
  batchRows.value = selectedSnakes.value.map(s => ({
    snake: s,
    interval: s.feedIntervalDays ?? null,
    originalInterval: s.feedIntervalDays ?? null,
    defaultInterval: s.defaultFeedIntervalDays ?? null,
    reset: false,
    error: '',
  }))
  batchConfirmVisible.value = true
}

// 檢查單列週期，回傳是否正確
const validateBatchRow = (row: BatchRow): boolean => {
  if (row.interval == null) row.error = '請輸入餵食週期'
  else if (!isValidFeedInterval(row.interval)) row.error = FEED_INTERVAL_RANGE_MESSAGE
  else row.error = ''
  return !row.error
}

const handleBatchIntervalChange = (row: BatchRow) => {
  row.reset = false
  validateBatchRow(row)
}

const resetBatchInterval = (row: BatchRow) => {
  row.interval = row.defaultInterval
  row.reset = true
  validateBatchRow(row)
}

const handleBatchQuickFeed = async () => {
  const rows = [...batchRows.value]
  const targets = rows.map(r => r.snake)
  if (targets.length === 0) return
  // 先檢查每一列的週期（全部檢查，讓每個錯誤都標出來），有錯就不送出
  const allValid = rows.map(validateBatchRow).every(Boolean)
  if (!allValid) {
    ElMessage.warning('請修正標紅的餵食週期')
    return
  }
  batchSubmitting.value = true
  try {
    const res = await feedingApi.quickFeedBatch(rows.map(r => ({
      snakeId: r.snake.id!,
      feedIntervalDays: r.interval ?? undefined,
      resetFeedInterval: r.reset || undefined,
    })))
    const results = res.data ?? []
    const failedIds = new Set<number>()
    const failedLines: string[] = []
    for (const r of results) {
      const snake = targets.find(s => s.id === r.snakeId)
      if (!snake) continue
      if (r.success) {
        // 本地更新：週期（與後端相同規則）、今天進食、下次餵食＝今天＋週期；上次飼料照抄上一餐所以不變。蛇會因此離開今日待餵
        const row = rows.find(x => x.snake.id === r.snakeId)!
        if (row.reset) {
          snake.customFeedIntervalDays = null
          snake.feedIntervalDays = snake.defaultFeedIntervalDays ?? undefined
        } else if (row.interval != null && row.interval !== row.originalInterval) {
          snake.customFeedIntervalDays = row.interval === row.defaultInterval ? null : row.interval
          snake.feedIntervalDays = row.interval
        }
        snake.lastFedDate = TODAY
        snake.nextFeedDate = addDays(TODAY, snake.feedIntervalDays!)
      } else {
        failedIds.add(r.snakeId)
        failedLines.push(`${snake.code}：${r.message ?? '失敗'}`)
      }
    }
    // 失敗的蛇留在列表上並保持勾選
    selectedIds.value = failedIds
    batchConfirmVisible.value = false

    const okCount = results.filter(r => r.success).length
    if (failedLines.length === 0) {
      ElMessage.success(`已記錄 ${okCount} 隻`)
    } else {
      // 有失敗時重新載入蛇隻清單：前端手上的資料可能已過時（例如上一餐被刪），
      // 重新載入後不能記錄的蛇勾選框會變成停用並顯示原因
      try {
        await snakeStore.refresh()
        // 重新載入後已經不能記錄的蛇取消勾選，仍可記錄的失敗蛇保持勾選
        const eligibleIds = new Set(eligibleTodaySnakes.value.map(s => s.id))
        selectedIds.value = new Set([...failedIds].filter(id => eligibleIds.has(id)))
      } catch {
        // 重新載入失敗不影響結果提示
      }
      ElMessageBox.alert(failedLines.join('\n'), `已記錄 ${okCount} 隻，${failedLines.length} 隻失敗`, {
        type: 'warning',
        confirmButtonText: '知道了',
        customStyle: {whiteSpace: 'pre-line'},
      })
    }
  } catch (e: any) {
    // 400 的錯誤訊息已由 http 攔截器顯示
    if (e?.response?.status !== 400) ElMessage.error('快速記錄失敗，請稍後再試')
  } finally {
    batchSubmitting.value = false
  }
}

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
  feedIntervalDays: number | null          // 視窗中目前的週期（可修改）
  originalFeedIntervalDays: number | null  // 開啟視窗時的生效週期，清空欄位時還原用
  defaultFeedIntervalDays: number | null   // 品種預設週期
  resetFeedInterval: boolean               // 是否按了「回到品種預設」
  fedDate: string
  result: string
  nextFeedDate: string
  notes: string
  foodItems: Array<{ feederProductId: number; quantity: number }>
}>({
  snakeId: 0,
  snakeCode: '',
  feedIntervalDays: null,
  originalFeedIntervalDays: null,
  defaultFeedIntervalDays: null,
  resetFeedInterval: false,
  fedDate: TODAY,
  result: 'ATE',
  nextFeedDate: '',
  notes: '',
  foodItems: [{feederProductId: 0, quantity: 1}],
})
const feedFormRef = ref<FormInstance>()
const feedFormRules: FormRules = createFeedingRecordFormRules({ formData: feedForm })

// 開啟視窗時的預設飼料（上次吃的品項），切回「接受」時沿用
const dialogDefaultProductId = ref(0)

const openFeedDialog = (row: SnakeData) => {
  const defaultProductId = row.lastFedFeederProductId ?? feederProducts.value[0]?.id ?? 0
  dialogDefaultProductId.value = defaultProductId
  feedForm.value = {
    snakeId: row.id ?? 0,
    snakeCode: row.code,
    feedIntervalDays: row.feedIntervalDays ?? null,
    originalFeedIntervalDays: row.feedIntervalDays ?? null,
    defaultFeedIntervalDays: row.defaultFeedIntervalDays ?? null,
    resetFeedInterval: false,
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
  return addDays(fromDate, intervalDays)
}

const autoFillNextFeedDate = () => {
  // 拒食不自動預設下次餵食日期，next_feed_date 維持原值，讓蛇隻自然落回「餵食情況」區塊
  if (feedForm.value.result === 'REFUSED') return
  if (feedForm.value.fedDate && feedForm.value.feedIntervalDays) {
    feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
  }
}

// 週期修改後：取消「回到品種預設」狀態；數值正確才重算下次餵食日期（錯誤由表單驗證提示）
const handleFeedIntervalChange = () => {
  feedForm.value.resetFeedInterval = false
  if (isValidFeedInterval(feedForm.value.feedIntervalDays)) autoFillNextFeedDate()
}

// 週期值一變就重新驗證：數字輸入框清空時不會觸發 change 事件，離開欄位時的驗證又早於值更新，
// 只靠表單內建觸發會留下過時的錯誤訊息
watch(() => feedForm.value.feedIntervalDays, () => {
  if (feedDialogVisible.value) nextTick(() => feedFormRef.value?.validateField('feedIntervalDays'))
})

// 回到品種預設：欄位顯示品種預設週期並重算下次餵食日期，存檔時清除自訂週期
const resetToDefaultInterval = () => {
  feedForm.value.feedIntervalDays = feedForm.value.defaultFeedIntervalDays
  feedForm.value.resetFeedInterval = true
  autoFillNextFeedDate()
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
  } else {
    if (feedForm.value.foodItems.length === 0) {
      feedForm.value.foodItems = [{feederProductId: dialogDefaultProductId.value, quantity: 1}]
    }
    // 切回接受：下次餵食日期可能已在切到拒食時被清空，依餵食日期與週期重算
    if (feedForm.value.feedIntervalDays && feedForm.value.fedDate) {
      feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
    }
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
      feedIntervalDays: feedForm.value.feedIntervalDays ?? undefined,
      resetFeedInterval: feedForm.value.resetFeedInterval || undefined,
    })
    // 更新本地資料（不重新 fetch）
    const snake = snakes.value.find(s => s.id === feedForm.value.snakeId)
    if (snake) {
      // 週期：與後端相同規則，回到品種預設或數值有變才更新
      const newInterval = feedForm.value.feedIntervalDays
      if (feedForm.value.resetFeedInterval) {
        snake.customFeedIntervalDays = null
        snake.feedIntervalDays = snake.defaultFeedIntervalDays ?? undefined
      } else if (newInterval != null && newInterval !== feedForm.value.originalFeedIntervalDays) {
        // 等於品種預設時視為用品種預設（存空白）
        snake.customFeedIntervalDays = newInterval === snake.defaultFeedIntervalDays ? null : newInterval
        snake.feedIntervalDays = newInterval
      }

      // 補登（日期早於目前的上次進食日期）：後端不會動上次進食日期與下次餵食日期，本地也維持原值
      const backfill = !!snake.lastFedDate && feedForm.value.fedDate < snake.lastFedDate
      if (feedForm.value.result === 'ATE' && !backfill) {
        snake.lastFedDate = feedForm.value.fedDate
        const items = feedForm.value.foodItems
        snake.lastFedFeederNames = items
          .map(i => feederProducts.value.find(p => p.id === i.feederProductId)?.name ?? '')
          .filter(Boolean)
          .join('、') || undefined
        snake.lastFedFeederProductId = items.length === 1 ? items[0]?.feederProductId : undefined
      }
      if (feedForm.value.nextFeedDate && !backfill) {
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

/* 停用的勾選框：淡化，在斑馬紋的灰底上也能和可勾選的明顯區分 */
.today-feed-card :deep(.el-checkbox.is-disabled .el-checkbox__inner) {
  opacity: 0.4;
}

/* 停用的勾選框：用一般游標取代 Element Plus 預設的禁止符號，停用原因由滑鼠移上去的提示說明 */
.today-feed-card :deep(.el-checkbox.is-disabled),
.today-feed-card :deep(.el-checkbox.is-disabled *) {
  cursor: default;
}

/* 可勾選的列：滑鼠顯示可點擊，並避免 Shift 點擊時選到文字 */
:deep(.selectable-row) {
  cursor: pointer;
  user-select: none;
}

/* 批次確認視窗：週期錯誤時輸入框標紅 */
:deep(.is-invalid .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--el-color-danger) inset;
}

.batch-error {
  color: var(--el-color-danger);
  font-size: 12px;
  line-height: 1;
  margin-top: 4px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>
