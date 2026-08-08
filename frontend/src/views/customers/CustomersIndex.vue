<template>
  <div class="customers-page">
    <el-card>
      <!-- 操作列 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon>
            <Plus />
          </el-icon>
          新增客戶
        </el-button>
        <el-input
          v-model="searchKeyword"
          placeholder="搜尋姓名 / 手機"
          class="search-input"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <!-- 表格 -->
      <div class="table-container">
        <el-table
          :data="filteredTableData"
          stripe
          class="customer-table"
          v-loading="loading"
        >
          <el-table-column type="index" label="序號" width="70" :index="indexMethod" />
          <el-table-column prop="name" label="姓名" width="130">
            <template #default="{ row }">
              <el-link type="primary" @click="router.push(`/customers/${row.id}`)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="性別" width="70" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.gender === 'MALE'" type="primary" size="small">男</el-tag>
              <el-tag v-else-if="row.gender === 'FEMALE'" type="danger" size="small">女</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手機" width="130" />
          <el-table-column prop="email" label="Email" min-width="160" />
          <el-table-column prop="customerType" label="類型" width="100">
            <template #default="{ row }">
              {{ row.customerType || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="customerLevel" label="等級" width="90">
            <template #default="{ row }">
              {{ row.customerLevel || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="黑名單" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.blacklisted ? 'danger' : 'success'" size="small">
                {{ row.blacklisted ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="備註" min-width="160">
            <template #default="{ row }">
              <el-tooltip v-if="row.notes" :content="row.notes" placement="top" :show-after="300">
                <span class="notes-cell">{{ row.notes }}</span>
              </el-tooltip>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEdit(row)">編輯</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">刪除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分頁 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @current-change="() => loadCustomers(true)"
        @size-change="() => { currentPage = 1; loadCustomers(true) }"
      />
    </el-card>

    <!-- 新增/編輯對話框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" top="5vh">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="請輸入姓名或公司名稱" maxlength="100" />
        </el-form-item>
        <el-form-item label="性別">
          <el-select v-model="formData.gender" placeholder="請選擇" clearable style="width: 100%">
            <el-option label="男" value="MALE" />
            <el-option label="女" value="FEMALE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="手機號碼" prop="phone">
          <el-input v-model="formData.phone" placeholder="選填" maxlength="20" />
        </el-form-item>
        <el-form-item label="Email" prop="email">
          <el-input v-model="formData.email" placeholder="選填" maxlength="100" />
        </el-form-item>
        <el-form-item label="客戶類型">
          <el-input v-model="formData.customerType" placeholder="如：一般客戶、企業客戶" maxlength="50" />
        </el-form-item>
        <el-form-item label="客戶等級">
          <el-input v-model="formData.customerLevel" placeholder="如：VIP、普通" maxlength="50" />
        </el-form-item>
        <el-form-item label="黑名單">
          <el-switch v-model="formData.blacklisted" active-text="是" inactive-text="否" />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">儲存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { customerApi, type CustomerData } from '@/api/customerApi'
import { useCustomerStore } from '@/stores/customerStore'
import { createCustomerFormRules } from '@/validators/customerRules'

const router = useRouter()
const customerStore = useCustomerStore()

const formRef = ref<FormInstance>()
const saving = ref(false)

const formRules: FormRules = createCustomerFormRules()

// 表格資料
const tableData = ref<CustomerData[]>([])
const total = ref(0)
const loading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 並發保護：只採用最新一次請求的結果
let loadCustomersSeq = 0

const loadCustomers = async (silent = false) => {
  const seq = ++loadCustomersSeq
  loading.value = true
  try {
    const response = await customerApi.getAllCustomers(currentPage.value - 1, pageSize.value, searchKeyword.value || undefined)
    if (seq !== loadCustomersSeq) {
      return
    }
    if (response.code === 200) {
      tableData.value = response.data.content
      total.value = response.data.total
    } else {
      ElMessage.error(response.message || '載入失敗')
    }
  } catch (error: any) {
    if (seq !== loadCustomersSeq) return
    if (!silent) {
      console.error('載入客戶資料失敗:', error)
      if (error.response) {
        ElMessage.error(`載入失敗：${error.response.data?.message || error.response.status}`)
      } else {
        ElMessage.error('無法連接到後端服務，請確認後端是否已啟動')
      }
    }
  } finally {
    if (seq === loadCustomersSeq) {
      loading.value = false
    }
  }
}

onMounted(() => {
  loadCustomers()
})

const filteredTableData = computed(() => tableData.value)

watch(searchKeyword, () => {
  currentPage.value = 1
  loadCustomers()
})

const indexMethod = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// 對話框
const dialogVisible = ref(false)
const dialogTitle = ref('新增客戶')

const defaultForm = (): CustomerData => ({
  name: '',
  gender: '',
  birthday: '',
  phone: '',
  email: '',
  country: '',
  address: '',
  postalCode: '',
  taxId: '',
  preferredDeliveryTime: '',
  customerType: '',
  customerLevel: '',
  blacklisted: false,
  bank: '',
  accountLastFive: '',
  notes: ''
})

const formData = ref<CustomerData>(defaultForm())

const handleAdd = () => {
  dialogTitle.value = '新增客戶'
  formData.value = defaultForm()
  dialogVisible.value = true
  setTimeout(() => {
    formRef.value?.clearValidate()
  }, 0)
}

const handleEdit = (row: CustomerData) => {
  dialogTitle.value = '編輯客戶基本資料'
  formData.value = { ...row }
  dialogVisible.value = true
  setTimeout(() => {
    formRef.value?.clearValidate()
  }, 0)
}

const handleDelete = async (row: CustomerData) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆客戶資料嗎？', '警告', { type: 'warning' })
    const response = await customerApi.deleteCustomer(row.id!)
    if (response.code === 200) {
      ElMessage.success('刪除成功')
      customerStore.invalidate()
      await loadCustomers()
    } else {
      ElMessage.error(response.message || '刪除失敗')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('刪除失敗:', error)
      ElMessage.error('刪除失敗')
    }
  }
}

const handleSave = async () => {
  if (!formRef.value || saving.value) return

  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('請填寫必填欄位')
    return
  }

  saving.value = true
  try {
    const response = formData.value.id
      ? await customerApi.updateCustomer(formData.value.id, formData.value)
      : await customerApi.createCustomer(formData.value)

    if (response.code === 200) {
      ElMessage.success(response.message || '儲存成功')
      if (formData.value.id) {
        const idx = tableData.value.findIndex(c => c.id === formData.value.id)
        if (idx !== -1) tableData.value[idx] = response.data
      } else {
        tableData.value.unshift(response.data)
        total.value++
      }
      customerStore.invalidate()
      dialogVisible.value = false
    } else {
      ElMessage.error(response.message || '儲存失敗')
    }
  } catch (error: any) {
    console.error('儲存失敗:', error)
    const msg = error.response?.data?.message || '儲存失敗'
    ElMessage.error(msg)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.customers-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
  margin-left: 10px;
}

.table-container {
  margin-top: 20px;
  width: 100%;
}

.notes-cell {
  display: block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: default;
}

.customer-table {
  width: 100%;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media screen and (max-width: 768px) {
  .customers-page {
    padding: 10px;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-input {
    width: 100%;
    margin-left: 0;
    margin-top: 10px;
  }

  .pagination {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>
