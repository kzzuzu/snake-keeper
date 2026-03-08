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
        <el-descriptions-item label="入手成本" :span="2">NT$ {{ formatNum(profitLossData?.acquisitionCost ?? 0) }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 飼料成本 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>飼料成本</span>
          <span class="header-amount">NT$ {{ formatNum(profitLossData?.feedCost ?? 0) }}</span>
        </div>
      </template>
      <el-table :data="profitLossData?.feedingRecords ?? []" stripe v-loading="loading">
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
          <span class="header-amount">NT$ {{ formatNum(profitLossData?.medicalCost ?? 0) }}</span>
        </div>
      </template>
      <el-table :data="profitLossData?.medicalRecords ?? []" stripe v-loading="loading">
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
          <template v-if="profitLossData?.orderId">
            <el-link type="primary" @click="router.push(`/orders/${profitLossData.orderId}`)">
              #{{ profitLossData.orderId }}
            </el-link>
            <span v-if="profitLossData.customerName"> - {{ profitLossData.customerName }}</span>
          </template>
          <span v-else style="color: #909399; font-size: 13px;">
            {{ (profitLossData?.salePrice ?? 0) > 0 ? '手動設定（無訂單記錄）' : '-' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="售出狀態">
          <el-tag :type="(profitLossData?.salePrice ?? 0) > 0 ? 'success' : 'info'" size="small">
            {{ (profitLossData?.salePrice ?? 0) > 0 ? '已售出' : '未售出' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="售出價格" :span="2">
          <span :class="(profitLossData?.salePrice ?? 0) > 0 ? 'amount-positive' : ''">
            NT$ {{ formatNum(profitLossData?.salePrice ?? 0) }}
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
          <span class="summary-value negative">NT$ {{ formatNum(profitLossData?.acquisitionCost ?? 0) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">飼料成本</span>
          <span class="summary-value negative">NT$ {{ formatNum(profitLossData?.feedCost ?? 0) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">醫療成本</span>
          <span class="summary-value negative">NT$ {{ formatNum(profitLossData?.medicalCost ?? 0) }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">售出價格</span>
          <span class="summary-value positive">NT$ {{ formatNum(profitLossData?.salePrice ?? 0) }}</span>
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
import { financeApi, type SnakeProfitLossData } from '@/api/financeApi'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const selectedSnake = ref<SnakeData | null>(null)

const profitLossData = ref<SnakeProfitLossData | null>(null)

const totalCost = computed(() =>
  (profitLossData.value?.acquisitionCost ?? 0) +
  (profitLossData.value?.feedCost ?? 0) +
  (profitLossData.value?.medicalCost ?? 0)
)
const grossProfit = computed(() =>
  (profitLossData.value?.salePrice ?? 0) - totalCost.value
)

const getStatusTagType = (status: string) => {
  const map: Record<string, string> = {
    IN_STOCK: 'success', DEAD: 'info', SICK: 'warning', SOLD: 'danger'
  }
  return map[status] || ''
}

const formatNum = (n: number) => Math.round(n).toLocaleString()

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
    selectedSnake.value = snakeRes.data

    if (!snakeRes.data.id) {
      ElMessage.error('蛇隻資料異常：缺少 ID')
      router.push('/finance')
      return
    }

    const plRes = await financeApi.getSnakeProfitLoss(snakeRes.data.id)
    if (plRes.code === 200) {
      profitLossData.value = plRes.data
    }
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
