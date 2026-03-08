<template>
  <div class="finance-yearly-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">年度財務總表</span>
          <div class="header-right">
            <el-button size="small" @click="router.push('/expenses')">新增支出</el-button>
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

      <!-- 統計卡片 -->
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度總收入" :value="yearlySummary.totalRevenue" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度總支出" :value="yearlySummary.totalExpense" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="年度淨利" :value="yearlySummary.netProfit" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="利潤率" :value="yearlySummary.profitMargin" suffix="%" :precision="1" />
          </el-card>
        </el-col>
      </el-row>

      <el-divider />

      <!-- 月度趨勢 -->
      <h3 class="section-title">月度趨勢</h3>
      <div class="table-scroll">
        <el-table :data="monthlyTrend" stripe v-loading="loading" border show-summary :summary-method="getSummary">
          <el-table-column prop="month" label="月份" width="72" align="center" fixed />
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { orderApi, type OrderData } from '@/api/orderApi'
import { expenseApi, type ExpenseItem } from '@/api/expenseApi'
import { snakeApi, type SnakeData } from '@/api/snakeApi'

const router = useRouter()
const loading = ref(false)
const selectedYear = ref(new Date().getFullYear().toString())

const allOrders = ref<OrderData[]>([])
const allExpenses = ref<ExpenseItem[]>([])
const allSnakes = ref<SnakeData[]>([])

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

const monthKey = (m: number) => `${selectedYear.value}-${String(m).padStart(2, '0')}`

// 當年訂單收入（非取消）
const yearOrders = computed(() =>
  allOrders.value.filter(o =>
    o.orderStatus !== 'CANCELLED' &&
    o.orderDate?.startsWith(selectedYear.value)
  )
)

// 當年費用
const yearExpenses = computed(() =>
  allExpenses.value.filter(e => e.expenseDate?.startsWith(selectedYear.value))
)

// 當年到場蛇隻入手成本（按月）
const acquisitionByMonth = computed(() => {
  const map = new Map<string, number>()
  for (const s of allSnakes.value) {
    if (!s.arrivalDate || !s.acquisitionCost) continue
    if (!s.arrivalDate.startsWith(selectedYear.value)) continue
    const mk = s.arrivalDate.slice(0, 7)
    map.set(mk, (map.get(mk) || 0) + s.acquisitionCost)
  }
  return map
})

// 月度趨勢（1-12月）
const monthlyTrend = computed<MonthRow[]>(() => {
  return Array.from({ length: 12 }, (_, i) => {
    const mk = monthKey(i + 1)
    const me = yearExpenses.value.filter(e => e.expenseDate?.startsWith(mk))

    const sumCat = (cat: string) => me.filter(e => e.category === cat).reduce((s, e) => s + e.amount, 0)

    const feed = sumCat('FEED')
    const equipment = sumCat('EQUIPMENT')
    const medical = sumCat('MEDICAL')
    const water = sumCat('WATER')
    const electricity = sumCat('ELECTRICITY')
    const consumable = sumCat('CONSUMABLE')
    const snakeAcquisition = (acquisitionByMonth.value.get(mk) || 0) + sumCat('SNAKE_PURCHASE')
    const other = sumCat('OTHER')
    const revenue = yearOrders.value
      .filter(o => o.orderDate?.startsWith(mk))
      .reduce((sum, o) => sum + (o.totalAmount || 0), 0)
    const totalExpense = feed + equipment + medical + water + electricity + consumable + snakeAcquisition + other
    const profit = revenue - totalExpense

    return { month: `${i + 1} 月`, feed, equipment, medical, water, electricity, consumable, snakeAcquisition, other, revenue, profit }
  })
})

const yearlySummary = computed(() => {
  const rows = monthlyTrend.value
  const totalRevenue = rows.reduce((s, r) => s + r.revenue, 0)
  const totalExpense = rows.reduce((s, r) => s + r.feed + r.equipment + r.medical + r.water + r.electricity + r.consumable + r.snakeAcquisition + r.other, 0)
  const netProfit = totalRevenue - totalExpense
  const profitMargin = totalRevenue > 0
    ? Math.round((netProfit / totalRevenue) * 1000) / 10
    : totalExpense > 0 ? -100 : 0
  return { totalRevenue, totalExpense, netProfit, profitMargin }
})

// 合計列
const getSummary = () => {
  const rows = monthlyTrend.value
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
    const [ordersRes, expensesRes, snakesRes] = await Promise.all([
      orderApi.getAllOrders(),
      expenseApi.getAll(),
      snakeApi.getAllSnakes(),
    ])
    if (ordersRes.code === 200) allOrders.value = ordersRes.data
    if (expensesRes.code === 200) allExpenses.value = expensesRes.data
    if (snakesRes.code === 200) allSnakes.value = snakesRes.data
  } catch {
    ElMessage.error('載入資料失敗')
  } finally {
    loading.value = false
  }
}

const exportExcel = () => {
  const wb = XLSX.utils.book_new()

  // 工作表1：月度趨勢
  const trendRows = monthlyTrend.value.map(r => ({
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
  const s = yearlySummary.value
  const totalExpense = s.totalExpense
  trendRows.push({
    月份: '全年合計',
    飼料: monthlyTrend.value.reduce((sum, r) => sum + r.feed, 0),
    設備: monthlyTrend.value.reduce((sum, r) => sum + r.equipment, 0),
    醫療: monthlyTrend.value.reduce((sum, r) => sum + r.medical, 0),
    水費: monthlyTrend.value.reduce((sum, r) => sum + r.water, 0),
    電費: monthlyTrend.value.reduce((sum, r) => sum + r.electricity, 0),
    耗材: monthlyTrend.value.reduce((sum, r) => sum + r.consumable, 0),
    蛇隻採購: monthlyTrend.value.reduce((sum, r) => sum + r.snakeAcquisition, 0),
    其他支出: monthlyTrend.value.reduce((sum, r) => sum + r.other, 0),
    蛇隻銷售: s.totalRevenue,
    當月淨利: s.netProfit,
  })
  const ws1 = XLSX.utils.json_to_sheet(trendRows)
  XLSX.utils.book_append_sheet(wb, ws1, '月度趨勢')

  // 工作表2：年度總覽
  const summaryRows = [
    { 項目: '年度總收入', 金額: s.totalRevenue },
    { 項目: '年度總支出', 金額: totalExpense },
    { 項目: '年度淨利',   金額: s.netProfit },
    { 項目: '利潤率',     金額: `${s.profitMargin}%` },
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-row .el-col {
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 14px 0;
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
}
</style>
