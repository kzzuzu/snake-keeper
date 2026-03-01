<template>
  <div class="finance-yearly-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">年度財務報表</span>
          <el-date-picker
              v-model="selectedYear"
              type="year"
              placeholder="選擇年份"
              format="YYYY"
              value-format="YYYY"
              style="width: 150px"
              @change="loadYearlyData"
          />
        </div>
      </template>

      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="年度總收入" :value="yearlyData.totalRevenue" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="年度總成本" :value="yearlyData.totalCost" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="年度淨利" :value="yearlyData.netProfit" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <el-statistic title="利潤率" :value="yearlyData.profitMargin" suffix="%" :precision="1" />
          </el-card>
        </el-col>
      </el-row>

      <el-divider />

      <h3 style="margin-bottom: 16px;">月度趨勢</h3>
      <el-table :data="monthlyData" stripe v-loading="loading" border>
        <el-table-column prop="month" label="月份" width="100" align="center" />
        <el-table-column prop="revenue" label="收入" align="right">
          <template #default="{ row }">
            {{ formatCurrency(row.revenue) }}
          </template>
        </el-table-column>
        <el-table-column prop="cost" label="成本" align="right">
          <template #default="{ row }">
            {{ formatCurrency(row.cost) }}
          </template>
        </el-table-column>
        <el-table-column prop="profit" label="淨利" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.profit >= 0 ? '#67C23A' : '#F56C6C' }">
              {{ formatCurrency(row.profit) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="profitMargin" label="利潤率" width="120" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.profitMargin >= 0 ? '#67C23A' : '#F56C6C' }">
              {{ row.profitMargin }}%
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const selectedYear = ref(new Date().getFullYear().toString())

interface YearlyData {
  totalRevenue: number
  totalCost: number
  netProfit: number
  profitMargin: number
}

interface MonthlyData {
  month: string
  revenue: number
  cost: number
  profit: number
  profitMargin: number
}

const yearlyData = ref<YearlyData>({
  totalRevenue: 0,
  totalCost: 0,
  netProfit: 0,
  profitMargin: 0
})

const monthlyData = ref<MonthlyData[]>([])

const loadYearlyData = async () => {
  loading.value = true
  try {
    // TODO: 實際串接後端 API
    // const response = await financeApi.getYearlyReport(selectedYear.value)

    // 模擬數據
    await new Promise(resolve => setTimeout(resolve, 500))

    // 生成月度數據
    monthlyData.value = Array.from({ length: 12 }, (_, i) => {
      const month = (i + 1).toString().padStart(2, '0')
      const revenue = Math.floor(Math.random() * 100000) + 50000
      const cost = Math.floor(Math.random() * 60000) + 30000
      const profit = revenue - cost
      const profitMargin = revenue > 0 ? ((profit / revenue) * 100) : 0

      return {
        month: `${selectedYear.value}-${month}`,
        revenue,
        cost,
        profit,
        profitMargin: parseFloat(profitMargin.toFixed(1))
      }
    })

    // 計算年度總計
    yearlyData.value.totalRevenue = monthlyData.value.reduce((sum, m) => sum + m.revenue, 0)
    yearlyData.value.totalCost = monthlyData.value.reduce((sum, m) => sum + m.cost, 0)
    yearlyData.value.netProfit = yearlyData.value.totalRevenue - yearlyData.value.totalCost
    yearlyData.value.profitMargin = yearlyData.value.totalRevenue > 0
      ? ((yearlyData.value.netProfit / yearlyData.value.totalRevenue) * 100)
      : 0

  } catch (error) {
    console.error('載入年度財務數據失敗:', error)
    ElMessage.error('載入資料失敗')
  } finally {
    loading.value = false
  }
}

const formatCurrency = (value: number) => {
  return `NT$ ${value.toLocaleString()}`
}

onMounted(() => {
  loadYearlyData()
})
</script>

<style scoped>
.finance-yearly-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-statistic__head) {
  font-size: 14px;
  color: #909399;
}

:deep(.el-statistic__content) {
  font-size: 24px;
  font-weight: 600;
}
</style>

