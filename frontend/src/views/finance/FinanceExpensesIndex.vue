<template>
  <div class="expenses-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>支出記錄</span>
          <el-button size="small" type="warning" plain @click="handleAdd">新增支出</el-button>
        </div>
      </template>

      <!-- 篩選列 -->
      <div class="toolbar">
        <el-date-picker
          v-model="filterMonth"
          type="month"
          placeholder="篩選月份"
          format="YYYY-MM"
          value-format="YYYY-MM"
          clearable
          style="width: 160px"
          @change="currentPage = 1"
        />
        <el-select
          v-model="filterCategory"
          placeholder="篩選類別"
          clearable
          style="width: 150px"
          @change="currentPage = 1"
        >
          <el-option v-for="c in CATEGORY_OPTIONS" :key="c.value" :label="c.label" :value="c.value" />
        </el-select>
      </div>

      <!-- 表格 -->
      <div class="table-container">
        <el-table :data="pagedData" stripe v-loading="loading">
          <el-table-column type="index" label="序號" width="70" :index="indexMethod" />
          <el-table-column prop="expenseDate" label="日期" width="120" />
          <el-table-column label="類別" width="130">
            <template #default="{ row }">
              <el-tag :type="getCategoryTagType(row.category)" size="small">
                {{ row.categoryLabel || row.category }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="說明" min-width="180" />
          <el-table-column label="金額" width="140" align="right">
            <template #default="{ row }">
              <span class="amount-negative">NT$ {{ Math.round(row.amount).toLocaleString() }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="備註" min-width="150">
            <template #default="{ row }">{{ row.notes || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEdit(row)">編輯</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">刪除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分頁 -->
      <div class="pagination-wrapper">
        <span class="total-hint">合計：<b class="amount-negative">NT$ {{ filteredTotal.toLocaleString() }}</b></span>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="filteredData.length"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 新增 / 編輯 Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '編輯支出' : '新增支出'"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="日期" prop="expenseDate">
          <el-date-picker
            v-model="form.expenseDate"
            type="date"
            placeholder="選擇日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="類別" prop="category">
          <el-select v-model="form.category" placeholder="選擇類別" style="width: 100%">
            <el-option v-for="c in CATEGORY_OPTIONS" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="說明" prop="description">
          <el-input v-model="form.description" placeholder="費用說明" />
        </el-form-item>
        <el-form-item label="金額" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0"
            :precision="0"
            style="width: 100%"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">確認</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { expenseApi, type ExpenseItem } from '@/api/expenseApi'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<ExpenseItem[]>([])
const filterMonth = ref('')
const filterCategory = ref('')
const currentPage = ref(1)
const pageSize = ref(20)

const dialogVisible = ref(false)
const isEditing = ref(false)
const formRef = ref<FormInstance>()

const CATEGORY_OPTIONS = [
  { value: 'FEED',              label: '飼料費' },
  { value: 'EQUIPMENT',         label: '設備費' },
  { value: 'MEDICAL',           label: '醫療費' },
  { value: 'WATER',             label: '水費' },
  { value: 'ELECTRICITY',       label: '電費' },
  { value: 'CONSUMABLE',        label: '耗材費' },
  { value: 'SNAKE_PURCHASE',    label: '蛇隻採購' },
  { value: 'OTHER',             label: '其他' },
]

const CATEGORY_TAG_TYPES: Record<string, string> = {
  FEED: '', EQUIPMENT: 'warning', MEDICAL: 'danger',
  WATER: 'info', ELECTRICITY: 'info', CONSUMABLE: '',
  SNAKE_PURCHASE: 'warning', OTHER: 'info',
}

const getCategoryTagType = (cat: string) => CATEGORY_TAG_TYPES[cat] || ''

const defaultForm = (): Omit<ExpenseItem, 'id'> => ({
  expenseDate: new Date().toISOString().slice(0, 10),
  category: 'OTHER',
  amount: 0,
  description: '',
  notes: '',
  healthRecordId: null,
})

const form = ref<Omit<ExpenseItem, 'id'> & { id?: number }>(defaultForm())

const formRules: FormRules = {
  expenseDate: [{ required: true, message: '請選擇日期', trigger: 'change' }],
  category:    [{ required: true, message: '請選擇類別', trigger: 'change' }],
  description: [{ required: true, message: '請填寫說明', trigger: 'blur' }],
  amount:      [{ required: true, type: 'number', min: 1, message: '金額需大於 0', trigger: 'blur' }],
}

const filteredData = computed(() => {
  let data = tableData.value
  if (filterMonth.value) data = data.filter(e => e.expenseDate?.startsWith(filterMonth.value))
  if (filterCategory.value) data = data.filter(e => e.category === filterCategory.value)
  return [...data].sort((a, b) => b.expenseDate.localeCompare(a.expenseDate))
})

const filteredTotal = computed(() =>
  filteredData.value.reduce((sum, e) => sum + e.amount, 0)
)

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const indexMethod = (index: number) => (currentPage.value - 1) * pageSize.value + index + 1

const loadData = async () => {
  loading.value = true
  try {
    const res = await expenseApi.getAll()
    if (res.code === 200) tableData.value = res.data
    else ElMessage.error(res.message || '載入失敗')
  } catch {
    ElMessage.error('無法連接到後端服務')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEditing.value = false
  form.value = defaultForm()
  dialogVisible.value = true
}

const handleEdit = (row: ExpenseItem) => {
  isEditing.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      expenseDate: form.value.expenseDate,
      category: form.value.category,
      amount: form.value.amount,
      description: form.value.description,
      notes: form.value.notes || '',
      healthRecordId: form.value.healthRecordId ?? null,
    }

    if (isEditing.value && form.value.id != null) {
      const res = await expenseApi.update(form.value.id, payload)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        const idx = tableData.value.findIndex(e => e.id === form.value.id)
        if (idx !== -1) tableData.value[idx] = res.data
        dialogVisible.value = false
      } else {
        ElMessage.error(res.message || '更新失敗')
      }
    } else {
      const res = await expenseApi.create(payload)
      if (res.code === 200) {
        ElMessage.success('新增成功')
        tableData.value.unshift(res.data)
        dialogVisible.value = false
      } else {
        ElMessage.error(res.message || '新增失敗')
      }
    }
  } catch {
    ElMessage.error('操作失敗')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row: ExpenseItem) => {
  try {
    await ElMessageBox.confirm(
      `確定刪除「${row.categoryLabel || row.category} - ${row.description}」？`,
      '刪除確認',
      { type: 'warning', confirmButtonText: '刪除', confirmButtonClass: 'el-button--danger' }
    )
    const res = await expenseApi.delete(row.id)
    if (res.code === 200) {
      ElMessage.success('刪除成功')
      tableData.value = tableData.value.filter(e => e.id !== row.id)
    } else {
      ElMessage.error(res.message || '刪除失敗')
    }
  } catch {
    // 使用者取消
  }
}

onMounted(loadData)
</script>

<style scoped>
.expenses-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.table-container {
  margin-top: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  flex-wrap: wrap;
  gap: 8px;
}

.total-hint {
  font-size: 14px;
  color: #606266;
}

.amount-negative {
  color: #F56C6C;
  font-weight: 600;
}

@media (max-width: 768px) {
  .expenses-page {
    padding: 10px;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .pagination-wrapper {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
