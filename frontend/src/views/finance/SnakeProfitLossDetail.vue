<template>
  <div class="finance-pl-detail-page">

    <!-- 返回按鈕 -->
    <div class="back-button-wrapper">
      <el-button :icon="ArrowLeft" @click="router.push('/finance')">返回列表</el-button>
    </div>

    <!-- 蛇隻資訊 -->
    <el-card v-if="selectedSnake" class="info-card" shadow="hover">
      <template #header>
        <el-link type="primary" @click="router.push(`/snakes/detail/${selectedSnake.code}`)" :underline="false">
          {{ selectedSnake.code }}
        </el-link>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="品系">
          <el-tag v-if="selectedSnake.morphEn || selectedSnake.morphZh" type="warning" size="small">
            {{ selectedSnake.morphEn || selectedSnake.morphZh }}
          </el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="狀態">
          <el-tag :type="getStatusTagType(selectedSnake.status)" size="small">
            {{ selectedSnake.statusLabel || selectedSnake.status }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 入手成本 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <span>入手成本</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="來源">{{ selectedSnake?.sourceLabel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="到場日期">{{ selectedSnake?.arrivalDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入手成本" :span="2">NT$ {{ formatNum(acquisitionCost) }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 飼料成本 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>飼料成本</span>
          <span class="header-amount">NT$ {{ formatNum(feedCost) }}</span>
        </div>
      </template>
      <el-table :data="feedingRecords" stripe v-loading="loading">
        <el-table-column label="餵食日期" prop="fedDate" width="130" />
        <el-table-column label="飼料" prop="foodType" min-width="150">
          <template #default="{ row }">{{ row.foodType || '-' }}</template>
        </el-table-column>
        <el-table-column label="數量" width="80" align="center">
          <template #default="{ row }">{{ row.quantity || '-' }}</template>
        </el-table-column>
        <el-table-column label="成本" width="120" align="right">
          <template #default="{ row }">
            <span class="amount-negative">NT$ {{ formatNum(row.cost || 0) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 醫療成本 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>醫療成本</span>
          <span class="header-amount">NT$ {{ formatNum(medicalCost) }}</span>
        </div>
      </template>
      <el-table :data="medicalRecords" stripe v-loading="loading">
        <el-table-column label="日期" prop="recordDate" width="130" />
        <el-table-column label="項目說明" prop="description" min-width="200" />
        <el-table-column label="費用" width="120" align="right">
          <template #default="{ row }">
            <span class="amount-negative">NT$ {{ formatNum(row.cost || 0) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 售出資訊 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <span>售出資訊</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="訂單編號">
          <template v-if="orderInfo">
            <el-link type="primary" @click="router.push(`/orders/${orderInfo.orderId}`)">
              #{{ orderInfo.orderId }}
            </el-link>
            <span v-if="orderInfo.customerName"> - {{ orderInfo.customerName }}</span>
          </template>
          <span v-else style="color: #909399; font-size: 13px;">
            {{ salePrice > 0 ? '手動設定（無訂單記錄）' : '-' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="售出狀態">
          <el-tag :type="salePrice > 0 ? 'success' : 'info'" size="small">
            {{ salePrice > 0 ? '已售出' : '未售出' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="售出價格" :span="2">
          <span :class="salePrice > 0 ? 'amount-positive' : ''">
            NT$ {{ formatNum(salePrice) }}
          </span>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 毛利結算 -->
    <el-card class="summary-card" shadow="hover">
      <template #header>
        <span>毛利結算</span>
      </template>
      <div class="summary-content">
        <div class="summary-row">
          <span class="summary-label">入手成本</span>
          <span class="summary-value negative">NT$ {{ formatNum(acquisitionCost) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">飼料成本</span>
          <span class="summary-value negative">NT$ {{ formatNum(feedCost) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">醫療成本</span>
          <span class="summary-value negative">NT$ {{ formatNum(medicalCost) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">售出價格</span>
          <span class="summary-value positive">NT$ {{ formatNum(salePrice) }}</span>
        </div>
        <div class="summary-divider"></div>
        <div class="summary-row summary-total">
          <span class="summary-label">毛利</span>
          <span class="summary-value" :class="grossProfit >= 0 ? 'positive' : 'negative'">
            {{ grossProfit >= 0 ? '+' : '−' }} NT$ {{ formatNum(Math.abs(grossProfit)) }}
          </span>
        </div>
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { snakeApi, type SnakeData } from '@/api/snakeApi'
import { feedingApi } from '@/api/feedingApi'
import { orderApi } from '@/api/orderApi'
import { expenseApi } from '@/api/expenseApi'

interface FeedingRecord {
  id: number
  fedDate: string
  foodType: string
  result: string
  cost: number
  quantity?: number
  notes?: string
}

interface MedicalRecord {
  id?: number
  recordDate: string
  description: string
  cost: number
  notes?: string
}

interface OrderInfo {
  orderId: number
  customerName?: string
}

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const selectedSnake = ref<SnakeData | null>(null)

const acquisitionCost = ref(0)
const feedCost = ref(0)
const medicalCost = ref(0)
const salePrice = ref(0)
const feedingRecords = ref<FeedingRecord[]>([])
const medicalRecords = ref<MedicalRecord[]>([])
const orderInfo = ref<OrderInfo | null>(null)

const totalCost = computed(() => acquisitionCost.value + feedCost.value + medicalCost.value)
const grossProfit = computed(() => salePrice.value - totalCost.value)

const getStatusTagType = (status: string) => {
  const map: Record<string, string> = {
    IN_STOCK: 'success', DEAD: 'info', SICK: 'warning', SOLD: 'danger'
  }
  return map[status] || ''
}

const formatNum = (n: number) => Math.round(n).toLocaleString()

const loadFeedingRecords = async (snakeId: number) => {
  const res = await feedingApi.getAllFeedingRecords(snakeId)
  if (res.code !== 200) return
  feedingRecords.value = res.data.filter((r: any) => r.result === '接受')
  feedCost.value = feedingRecords.value.reduce((sum, r) => sum + (r.cost || 0), 0)
}

const loadMedicalRecords = async (snakeId: number) => {
  const res = await expenseApi.getAll()
  if (res.code !== 200) return
  medicalRecords.value = res.data
    .filter((e: any) => e.category === 'MEDICAL' && e.healthRecordId)
    .map((e: any) => ({
      id: e.id,
      recordDate: e.expenseDate,
      description: e.description,
      cost: e.amount,
      notes: e.notes || ''
    }))
  medicalCost.value = medicalRecords.value.reduce((sum, r) => sum + (r.cost || 0), 0)
}

const loadSaleInfo = async (snakeId: number, snakeSalePrice: number) => {
  const res = await orderApi.getAllOrders()
  if (res.code !== 200) {
    salePrice.value = snakeSalePrice
    return
  }
  for (const order of res.data) {
    const item = (order.items || []).find((i: any) => i.snakeId === snakeId)
    if (item) {
      salePrice.value = item.actualPrice || 0
      orderInfo.value = { orderId: order.id!, customerName: order.customerName }
      return
    }
  }
  salePrice.value = snakeSalePrice
}

const loadData = async () => {
  const code = route.params.code as string
  if (!code) return

  loading.value = true
  try {
    const snakeRes = await snakeApi.getSnakeByCode(code)
    if (snakeRes.code !== 200 || !snakeRes.data) {
      ElMessage.error('找不到此蛇隻')
      router.push('/finance')
      return
    }

    const snake = snakeRes.data
    selectedSnake.value = snake
    acquisitionCost.value = snake.acquisitionCost || 0

    await Promise.all([
      loadFeedingRecords(snake.id!),
      loadMedicalRecords(snake.id!),
      loadSaleInfo(snake.id!, snake.salePrice || 0)
    ])
  } catch (err) {
    ElMessage.error('載入資料失敗')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.finance-pl-detail-page {
  padding: 20px;
}

.back-button-wrapper {
  margin-bottom: 16px;
}

.finance-pl-detail-page :deep(.el-descriptions__body table) {
  table-layout: fixed;
  width: 100%;
}

.finance-pl-detail-page :deep(.el-descriptions__label) {
  white-space: nowrap;
  width: 90px;
}

.info-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
}

.header-amount {
  font-size: 15px;
  font-weight: 600;
  color: #F56C6C;
}

.amount-positive {
  color: #67C23A;
  font-weight: 500;
}

.amount-negative {
  color: #F56C6C;
  font-weight: 500;
}

.summary-card {
  margin-bottom: 16px;
}

.summary-content {
  padding: 8px 0;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  font-size: 15px;
}

.summary-label {
  color: #606266;
  font-weight: 500;
}

.summary-value {
  font-weight: 600;
}

.summary-value.positive {
  color: #67C23A;
}

.summary-value.negative {
  color: #F56C6C;
}

.summary-divider {
  height: 1px;
  background: #EBEEF5;
  margin: 8px 0;
}


@media (max-width: 768px) {
  .finance-pl-detail-page {
    padding: 10px;
  }
}
</style>
