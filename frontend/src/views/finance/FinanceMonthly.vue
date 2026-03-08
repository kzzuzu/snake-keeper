<template>
  <div class="finance-monthly-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">月度財務總表</span>
          <div class="header-right">
            <el-button size="small" @click="router.push('/expenses')">新增支出</el-button>
            <el-button size="small" type="success" plain @click="exportExcel">匯出 Excel</el-button>
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="選擇月份"
              format="YYYY-MM"
              value-format="YYYY-MM"
              style="width: 160px"
              @change="loadData"
            />
          </div>
        </div>
      </template>

      <!-- 統計卡片 -->
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="月度收入" :value="financeData?.totalRevenue ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="月度支出" :value="financeData?.totalExpense ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="月度淨利" :value="financeData?.netProfit ?? 0" :precision="0" prefix="NT$" />
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover">
            <el-statistic title="利潤率" :value="financeData?.profitMargin ?? 0" suffix="%" :precision="1" />
          </el-card>
        </el-col>
      </el-row>

      <el-divider />

      <!-- 訂單收入 -->
      <h3 class="section-title">蛇隻銷售收入</h3>
      <el-table :data="financeData?.orders ?? []" stripe v-loading="loading" border>
        <el-table-column prop="id" label="訂單編號" width="100" align="center">
          <template #default="{ row }">
            <el-link type="primary" @click="router.push(`/orders/${row.id}`)">#{{ row.id }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="orderDate" label="訂單日期" width="120" />
        <el-table-column prop="customerName" label="客戶" min-width="120" />
        <el-table-column label="訂單狀態" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getOrderStatusType(row.orderStatus)" size="small">
              {{ row.orderStatusLabel || row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金額" width="140" align="right">
          <template #default="{ row }">
            <span class="amount-positive">{{ formatCurrency(row.totalAmount || 0) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="section-footer">
        <span>共 {{ (financeData?.orders ?? []).length }} 筆</span>
        <span>收入合計：<b class="amount-positive">{{ formatCurrency(financeData?.totalRevenue ?? 0) }}</b></span>
      </div>

      <el-divider />

      <!-- 支出分類彙總 -->
      <h3 class="section-title">支出彙總</h3>
      <el-table :data="financeData?.expenseByCategory ?? []" stripe v-loading="loading" border>
        <el-table-column prop="categoryLabel" label="費用類別" />
        <el-table-column prop="count" label="筆數" width="80" align="center" />
        <el-table-column label="金額" width="160" align="right">
          <template #default="{ row }">
            <span class="amount-negative">{{ formatCurrency(row.amount) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="section-footer">
        <span></span>
        <span>支出合計：<b class="amount-negative">{{ formatCurrency(financeData?.totalExpense ?? 0) }}</b></span>
      </div>

    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx'
import { financeApi, type MonthlyFinanceData } from '@/api/financeApi'

const router = useRouter()
const loading = ref(false)

const now = new Date()
const selectedMonth = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)

const financeData = ref<MonthlyFinanceData | null>(null)

const getOrderStatusType = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'info', CONFIRMED: 'warning', SHIPPED: 'primary', COMPLETED: 'success', CANCELLED: 'danger'
  }
  return map[status] || ''
}

const formatCurrency = (value: number) => `NT$ ${Math.round(value).toLocaleString()}`

const loadData = async () => {
  if (!selectedMonth.value) return
  loading.value = true
  try {
    const res = await financeApi.getMonthly(selectedMonth.value)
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

  // 工作表1：蛇隻銷售收入
  const revenueRows = (financeData.value?.orders ?? []).map(o => ({
    訂單編號: o.id,
    訂單日期: o.orderDate,
    客戶: o.customerName || '',
    訂單狀態: o.orderStatusLabel || o.orderStatus,
    金額: o.totalAmount || 0,
  }))
  revenueRows.push({ 訂單編號: '' as any, 訂單日期: '', 客戶: '合計', 訂單狀態: '', 金額: financeData.value?.totalRevenue ?? 0 })
  const ws1 = XLSX.utils.json_to_sheet(revenueRows)
  XLSX.utils.book_append_sheet(wb, ws1, '蛇隻銷售收入')

  // 工作表2：支出彙總
  const expenseRows = (financeData.value?.expenseByCategory ?? []).map(e => ({
    費用類別: e.categoryLabel,
    筆數: e.count,
    金額: e.amount,
  }))
  expenseRows.push({ 費用類別: '合計', 筆數: '' as any, 金額: financeData.value?.totalExpense ?? 0 })
  const ws2 = XLSX.utils.json_to_sheet(expenseRows)
  XLSX.utils.book_append_sheet(wb, ws2, '支出彙總')

  // 工作表3：總覽
  const summaryRows = [
    { 項目: '月度收入', 金額: financeData.value?.totalRevenue ?? 0 },
    { 項目: '月度支出', 金額: financeData.value?.totalExpense ?? 0 },
    { 項目: '月度淨利', 金額: financeData.value?.netProfit ?? 0 },
    { 項目: '利潤率',   金額: `${financeData.value?.profitMargin ?? 0}%` },
  ]
  const ws3 = XLSX.utils.json_to_sheet(summaryRows)
  XLSX.utils.book_append_sheet(wb, ws3, '總覽')

  XLSX.writeFile(wb, `月度財務總表_${selectedMonth.value}.xlsx`)
}

onMounted(loadData)
</script>

<style scoped>
.finance-monthly-page {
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

.section-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 4px 0;
  font-size: 14px;
  color: #606266;
}

.amount-positive {
  color: #67C23A;
  font-weight: 600;
}

.amount-negative {
  color: #F56C6C;
  font-weight: 600;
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
  .finance-monthly-page {
    padding: 10px;
  }
}
</style>
