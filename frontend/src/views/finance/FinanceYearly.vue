<template>
  <div class="finance-yearly-page">

    <!-- 統計摘要 -->
    <el-card class="info-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>年度財務總表</span>
          <div class="header-actions">
            <el-button size="small" type="warning" plain @click="router.push('/expenses')">新增支出</el-button>
            <el-button size="small" type="success" plain @click="exportExcel">匯出 Excel</el-button>
            <el-date-picker
              v-model="selectedYear"
              type="year"
              placeholder="選擇年份"
              format="YYYY"
              value-format="YYYY"
              style="width: 150px"
              @change="loadData"
            />
          </div>
        </div>
      </template>
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度總收入" :value="financeData?.totalRevenue ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度總支出" :value="financeData?.totalExpense ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度淨利" :value="financeData?.netProfit ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="利潤率" :value="financeData?.profitMargin ?? 0" suffix="%" :precision="1" />
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 月度趨勢 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span>月度趨勢</span>
        </div>
      </template>
      <div class="table-scroll">
        <el-table :data="financeData?.monthlyTrend ?? []" stripe v-loading="loading" show-summary :summary-method="getSummary">
          <el-table-column prop="month" label="月份" width="90" align="center" fixed />
          <el-table-column label="飼料" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.feed > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.feed > 0 ? formatCurrency(row.feed) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="設備" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.equipment > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.equipment > 0 ? formatCurrency(row.equipment) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="醫療" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.medical > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.medical > 0 ? formatCurrency(row.medical) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="水費" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.water > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.water > 0 ? formatCurrency(row.water) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="電費" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.electricity > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.electricity > 0 ? formatCurrency(row.electricity) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="耗材" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.consumable > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.consumable > 0 ? formatCurrency(row.consumable) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="蛇隻採購" align="right" min-width="120">
            <template #default="{ row }">
              <span :class="row.snakeAcquisition > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.snakeAcquisition > 0 ? formatCurrency(row.snakeAcquisition) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="其他支出" align="right" min-width="110">
            <template #default="{ row }">
              <span :class="row.other > 0 ? 'amount-negative' : 'amount-zero'">
                {{ row.other > 0 ? formatCurrency(row.other) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="蛇隻銷售" align="right" min-width="120">
            <template #default="{ row }">
              <span :class="row.revenue > 0 ? 'amount-positive' : 'amount-zero'">
                {{ row.revenue > 0 ? formatCurrency(row.revenue) : '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="當月淨利" align="right" min-width="130" fixed="right">
            <template #default="{ row }">
              <span :style="{ color: row.profit > 0 ? '#67C23A' : row.profit < 0 ? '#F56C6C' : '#909399', fontWeight: '600' }">
                {{ row.profit !== 0 ? (row.profit > 0 ? '' : '−') + formatCurrency(Math.abs(row.profit)) : '-' }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { financeApi, type YearlyFinanceData } from '@/api/financeApi'

const router = useRouter()
const loading = ref(false)
const selectedYear = ref(new Date().getFullYear().toString())

const financeData = ref<YearlyFinanceData | null>(null)

interface MonthRow {
  month: string
  feed: number
  equipment: number
  medical: number
  water: number
  electricity: number
  consumable: number
  snakeAcquisition: number
  other: number
  revenue: number
  profit: number
}

const getSummary = () => {
  const rows = financeData.value?.monthlyTrend ?? []
  const sum = (key: keyof MonthRow) => rows.reduce((s, r) => s + (r[key] as number), 0)
  const totalRevenue = sum('revenue')
  const totalExpense = sum('feed') + sum('equipment') + sum('medical') + sum('water') + sum('electricity') + sum('consumable') + sum('snakeAcquisition') + sum('other')
  const totalProfit = totalRevenue - totalExpense
  return [
    '全年合計',
    formatCurrency(sum('feed')),
    formatCurrency(sum('equipment')),
    formatCurrency(sum('medical')),
    formatCurrency(sum('water')),
    formatCurrency(sum('electricity')),
    formatCurrency(sum('consumable')),
    formatCurrency(sum('snakeAcquisition')),
    formatCurrency(sum('other')),
    formatCurrency(totalRevenue),
    (totalProfit >= 0 ? '' : '−') + formatCurrency(Math.abs(totalProfit)),
  ]
}

const formatCurrency = (value: number) => `NT$ ${Math.round(value).toLocaleString()}`

const loadData = async () => {
  loading.value = true
  try {
    const res = await financeApi.getYearly(selectedYear.value)
    if (res.code === 200) {
      financeData.value = res.data
    } else {
      ElMessage.error(res.message || '載入失敗')
    }
  } catch {
    ElMessage.error('載入資料失敗')
  } finally {
    loading.value = false
  }
}

const exportExcel = () => {
  const wb = XLSX.utils.book_new()

  const trend = financeData.value?.monthlyTrend ?? []
  const trendRows = trend.map(r => ({
    月份: r.month,
    飼料: r.feed,
    設備: r.equipment,
    醫療: r.medical,
    水費: r.water,
    電費: r.electricity,
    耗材: r.consumable,
    蛇隻採購: r.snakeAcquisition,
    其他支出: r.other,
    蛇隻銷售: r.revenue,
    當月淨利: r.profit,
  }))
  trendRows.push({
    月份: '全年合計',
    飼料: trend.reduce((sum, r) => sum + r.feed, 0),
    設備: trend.reduce((sum, r) => sum + r.equipment, 0),
    醫療: trend.reduce((sum, r) => sum + r.medical, 0),
    水費: trend.reduce((sum, r) => sum + r.water, 0),
    電費: trend.reduce((sum, r) => sum + r.electricity, 0),
    耗材: trend.reduce((sum, r) => sum + r.consumable, 0),
    蛇隻採購: trend.reduce((sum, r) => sum + r.snakeAcquisition, 0),
    其他支出: trend.reduce((sum, r) => sum + r.other, 0),
    蛇隻銷售: financeData.value?.totalRevenue ?? 0,
    當月淨利: financeData.value?.netProfit ?? 0,
  })
  const ws1 = XLSX.utils.json_to_sheet(trendRows)
  XLSX.utils.book_append_sheet(wb, ws1, '月度趨勢')

  const summaryRows = [
    { 項目: '年度總收入', 金額: financeData.value?.totalRevenue ?? 0 },
    { 項目: '年度總支出', 金額: financeData.value?.totalExpense ?? 0 },
    { 項目: '年度淨利',   金額: financeData.value?.netProfit ?? 0 },
    { 項目: '利潤率',     金額: `${financeData.value?.profitMargin ?? 0}%` },
  ]
  const ws2 = XLSX.utils.json_to_sheet(summaryRows)
  XLSX.utils.book_append_sheet(wb, ws2, '年度總覽')

  XLSX.writeFile(wb, `年度財務總表_${selectedYear.value}.xlsx`)
}

onMounted(loadData)
</script>

<style scoped>
.finance-yearly-page {
  padding: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stat-row .el-col {
  margin-bottom: 12px;
}

.table-scroll {
  overflow-x: auto;
}

.amount-positive {
  color: #67C23A;
  font-weight: 600;
}

.amount-negative {
  color: #F56C6C;
  font-weight: 600;
}

.amount-zero {
  color: #C0C4CC;
}

:deep(.el-statistic__head) {
  font-size: 14px;
  color: #909399;
}

:deep(.el-statistic__content) {
  font-size: 22px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .finance-yearly-page {
    padding: 10px;
  }

  .header-actions {
    flex-wrap: wrap;
    justify-content: flex-end;
  }
}
</style>
