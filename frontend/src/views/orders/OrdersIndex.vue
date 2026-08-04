<template>
  <div class="orders-page">
    <el-card>
      <!-- 操作列 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增訂單
        </el-button>
        <el-select
          v-model="filterStatus"
          placeholder="篩選訂單狀態"
          clearable
          class="filter-select"
        >
          <el-option label="待確認" value="PENDING" />
          <el-option label="已確認" value="CONFIRMED" />
          <el-option label="已出貨" value="SHIPPED" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <el-select
          v-model="filterCustomerId"
          placeholder="搜尋客戶"
          clearable
          filterable
          class="filter-select"
        >
          <el-option
            v-for="c in customers"
            :key="c.id"
            :label="c.name"
            :value="c.id"
          />
        </el-select>
      </div>

      <!-- 表格 -->
      <div class="table-container">
        <el-table
          :data="filteredTableData"
          stripe
          class="order-table"
          v-loading="loading"
        >
          <el-table-column type="index" label="序號" width="70" :index="indexMethod" />
          <el-table-column prop="id" label="訂單編號" width="120">
            <template #default="{ row }">
              <el-link type="primary" @click="router.push(`/orders/${row.id}`)">{{ row.id }}</el-link>
              <el-tooltip
                v-if="row.depositAmount != null && row.totalAmount != null && row.depositAmount > row.totalAmount"
                content="訂金金額超過總金額，請確認退款是否需要調整"
                placement="top"
              >
                <el-icon style="color: #e6a23c; margin-left: 4px; vertical-align: middle;"><WarnTriangleFilled /></el-icon>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column prop="orderDate" label="訂單日期" width="120" />
          <el-table-column prop="customerId" label="客戶編號" width="100" align="center" />
          <el-table-column prop="customerName" label="客戶" width="130">
            <template #default="{ row }">
              <el-link type="primary" @click="router.push(`/customers/${row.customerId}`)">{{ row.customerName }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="配送方式" width="120">
            <template #default="{ row }">
              {{ row.deliveryMethodLabel || row.deliveryMethod }}
            </template>
          </el-table-column>
          <el-table-column label="付款方式" width="110">
            <template #default="{ row }">
              {{ row.paymentMethodLabel || row.paymentMethod || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="訂單狀態" width="100">
            <template #default="{ row }">
              <el-tag :type="getOrderStatusType(row.orderStatus)" size="small">
                {{ row.orderStatusLabel || row.orderStatus }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="付款狀態" width="110">
            <template #default="{ row }">
              <el-tag :type="getPaymentStatusType(row.paymentStatus)" size="small">
                {{ row.paymentStatusLabel || row.paymentStatus }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="原價合計" width="110" align="right">
            <template #default="{ row }">
              {{ row.subtotal != null ? `$${row.subtotal}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="整筆折扣" width="110" align="right">
            <template #default="{ row }">
              {{ row.discountAmount != null ? `$${row.discountAmount}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="總金額" width="110" align="right">
            <template #default="{ row }">
              {{ row.totalAmount != null ? `$${row.totalAmount}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="訂金金額" width="110" align="right">
            <template #default="{ row }">
              {{ row.depositAmount != null ? `$${row.depositAmount}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="訂金付款日期" width="120">
            <template #default="{ row }">
              {{ row.depositPaidDate || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEditOrder(row)">編輯</el-button>
              <el-tooltip v-if="row.orderStatus !== 'CANCELLED'" content="請先取消訂單再刪除" placement="top">
                <el-button size="small" type="danger" disabled>刪除</el-button>
              </el-tooltip>
              <el-button v-else size="small" type="danger" @click="handleDelete(row)">刪除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分頁 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @current-change="() => loadOrders(true)"
        @size-change="() => { currentPage = 1; loadOrders(true) }"
      />
    </el-card>

    <!-- 編輯訂單對話框 -->
    <el-dialog v-model="editDialogVisible" title="編輯訂單" width="600px" top="5vh">
      <el-form ref="editFormRef" :model="editFormData" :rules="editFormRules" label-width="110px">
        <el-form-item label="客戶" prop="customerId">
          <el-select
            v-model="editFormData.customerId"
            placeholder="請選擇客戶"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="c in customers"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="訂單日期" prop="orderDate">
          <el-date-picker
            v-model="editFormData.orderDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="配送方式" prop="deliveryMethod">
          <el-select v-model="editFormData.deliveryMethod" style="width: 100%">
            <el-option label="宅配(黑貓)" value="KURONEKO" />
            <el-option label="宅配(空軍)" value="AIR" />
            <el-option label="自取" value="PICKUP" />
            <el-option label="親送" value="PERSONAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="付款方式" prop="paymentMethod">
          <el-select v-model="editFormData.paymentMethod" style="width: 100%">
            <el-option label="銀行轉帳" value="BANK_TRANSFER" />
            <el-option label="現金" value="CASH" />
            <el-option label="信用卡" value="CREDIT_CARD" />
            <el-option label="行動支付" value="MOBILE_PAYMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="訂單狀態" prop="orderStatus">
          <el-select v-model="editFormData.orderStatus" style="width: 100%">
            <el-option label="待確認" value="PENDING" />
            <el-option label="已確認" value="CONFIRMED" />
            <el-option v-if="editFormData.deliveryMethod !== 'PERSONAL' && editFormData.deliveryMethod !== 'PICKUP'" label="已出貨" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="付款狀態" prop="paymentStatus">
          <el-select v-model="editFormData.paymentStatus" style="width: 100%">
            <el-option label="未付款" value="UNPAID" />
            <el-option label="訂金已付" value="DEPOSIT_PAID" />
            <el-option label="全額已付" value="FULLY_PAID" />
            <el-option label="已退款" value="REFUNDED" />
          </el-select>
        </el-form-item>
        <el-form-item label="原價合計" prop="subtotal">
          <el-input-number v-model="editFormData.subtotal" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="整筆折扣" prop="discountAmount">
          <el-input-number v-model="editFormData.discountAmount" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="總金額" prop="totalAmount">
          <el-input-number v-model="editFormData.totalAmount" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="訂金金額" prop="depositAmount">
          <el-input-number v-model="editFormData.depositAmount" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="訂金付款日期">
          <el-date-picker
            v-model="editFormData.depositPaidDate"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit" :loading="saving">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 新增訂單對話框 -->
    <el-dialog v-model="dialogVisible" title="新增訂單" width="600px" top="5vh">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-form-item label="客戶" prop="customerId">
          <el-select
            v-model="formData.customerId"
            placeholder="請選擇客戶"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="c in customers"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="訂單日期" prop="orderDate">
          <el-date-picker
            v-model="formData.orderDate"
            type="date"
            placeholder="選擇日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="配送方式" prop="deliveryMethod">
          <el-select v-model="formData.deliveryMethod" placeholder="請選擇" style="width: 100%">
            <el-option label="宅配(黑貓)" value="KURONEKO" />
            <el-option label="宅配(空軍)" value="AIR" />
            <el-option label="自取" value="PICKUP" />
            <el-option label="親送" value="PERSONAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="付款方式" prop="paymentMethod">
          <el-select v-model="formData.paymentMethod" placeholder="請選擇" style="width: 100%">
            <el-option label="銀行轉帳" value="BANK_TRANSFER" />
            <el-option label="現金" value="CASH" />
            <el-option label="信用卡" value="CREDIT_CARD" />
            <el-option label="行動支付" value="MOBILE_PAYMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">建立訂單</el-button>
      </template>
    </el-dialog>
  <!-- 刪除訂單前清理殘留品項 -->
  <el-dialog v-model="deleteCleanupVisible" title="刪除前請確認蛇隻狀態" width="520px" :close-on-click-modal="false">
    <p style="margin-bottom: 16px; color: #E6A23C;">此訂單仍有有效品項，請為每條蛇選擇刪除後的狀態：</p>
    <el-table :data="deleteActiveItems" stripe>
      <el-table-column prop="snakeCode" label="蛇代號" width="130" />
      <el-table-column prop="snakeMorph" label="品系" min-width="120">
        <template #default="{ row }">{{ row.snakeMorph || '-' }}</template>
      </el-table-column>
      <el-table-column label="刪除後狀態" width="160">
        <template #default="{ row }">
          <el-select v-model="deleteSnakeStatuses[row.snakeId]" style="width: 100%">
            <el-option label="回到在庫" value="IN_STOCK" />
            <el-option label="生病" value="SICK" />
            <el-option label="死亡" value="DEAD" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="deleteCleanupVisible = false">返回</el-button>
      <el-button type="danger" :loading="loading" @click="handleConfirmDeleteWithCleanup">確認刪除</el-button>
    </template>
  </el-dialog>

  <!-- 取消訂單 - 蛇隻狀態選擇 -->
  <el-dialog v-model="cancelOrderVisible" title="取消訂單" width="520px" :close-on-click-modal="false">
    <p style="margin-bottom: 16px; color: #606266;">請為每條有效蛇隻選擇取消後的狀態：</p>
    <el-table :data="cancelActiveItems" stripe>
      <el-table-column prop="snakeCode" label="蛇代號" width="130" />
      <el-table-column prop="snakeMorph" label="品系" min-width="120">
        <template #default="{ row }">{{ row.snakeMorph || '-' }}</template>
      </el-table-column>
      <el-table-column label="取消後狀態" width="160">
        <template #default="{ row }">
          <el-select v-model="cancelSnakeStatuses[row.snakeId]" style="width: 100%">
            <el-option label="回到在庫" value="IN_STOCK" />
            <el-option label="生病" value="SICK" />
            <el-option label="死亡" value="DEAD" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="cancelOrderVisible = false">返回</el-button>
      <el-button type="danger" :loading="loading" @click="handleConfirmCancel">確認取消訂單</el-button>
    </template>
  </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { orderApi, type OrderData, type OrderItemData } from '@/api/orderApi'
import { useCustomerStore } from '@/stores/customerStore'
import { WarnTriangleFilled } from '@element-plus/icons-vue'
import { createOrderEditFormRules } from '@/validators/orderEditRules'

const router = useRouter()
const route = useRoute()
const customerStore = useCustomerStore()
const pendingSnakeId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const saving = ref(false)
const editDialogVisible = ref(false)
const editFormRef = ref<FormInstance>()
const editFormData = ref<OrderData>({} as OrderData)
const editFormRules: FormRules = createOrderEditFormRules({ formData: editFormData })

const formRules: FormRules = {
  customerId:     [{ required: true, message: '請選擇客戶', trigger: 'change' }],
  orderDate:      [{ required: true, message: '請選擇訂單日期', trigger: 'change' }],
  deliveryMethod:  [{ required: true, message: '請選擇配送方式', trigger: 'change' }],
  paymentMethod:   [{ required: true, message: '請選擇付款方式', trigger: 'change' }]
}

const tableData = ref<OrderData[]>([])
const total = ref(0)
const customers = computed(() => customerStore.customers)
const loading = ref(false)
const filterStatus = ref('')
const filterCustomerId = ref<number | null>(null)
const currentPage = ref(1)
const pageSize = ref(10)

// 並發保護：只採用最新一次請求的結果
let loadOrdersSeq = 0

const loadOrders = async (silent = false) => {
  const seq = ++loadOrdersSeq
  loading.value = true
  try {
    const res = await orderApi.getAllOrders(
      currentPage.value - 1,
      pageSize.value,
      filterStatus.value || undefined,
      filterCustomerId.value || undefined
    )
    if (seq !== loadOrdersSeq) return
    if (res.code === 200) {
      tableData.value = res.data.content
      total.value = res.data.total
    } else {
      ElMessage.error(res.message || '載入失敗')
    }
  } catch (error: any) {
    if (seq !== loadOrdersSeq) return
    if (!silent) {
      ElMessage.error('無法連接到後端服務，請確認後端是否已啟動')
    }
  } finally {
    if (seq === loadOrdersSeq) {
      loading.value = false
    }
  }
}

onMounted(() => {
  loadOrders()
  customerStore.loadAll()
  const snakeIdParam = route.query.createWithSnake
  if (snakeIdParam) {
    pendingSnakeId.value = Number(snakeIdParam)
    handleAdd()
    router.replace({ path: route.path, query: { ...route.query, createWithSnake: undefined } })
  }
})

const filteredTableData = computed(() =>
  tableData.value.slice().sort((a, b) => (a.id || 0) - (b.id || 0))
)

watch([filterStatus, filterCustomerId], () => {
  currentPage.value = 1
  loadOrders()
})

const indexMethod = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// Tag 顏色類型映射（只負責顯示顏色，Label 由後端提供）
const getOrderStatusType = (v: string) => {
  const map: Record<string, string> = {
    PENDING: 'warning', CONFIRMED: 'primary', SHIPPED: 'info',
    COMPLETED: 'success', CANCELLED: 'danger'
  }
  return map[v] || ''
}


const getPaymentStatusType = (v: string) => {
  const map: Record<string, string> = {
    UNPAID: 'danger', DEPOSIT_PAID: 'warning',
    FULLY_PAID: 'success', REFUNDED: 'info'
  }
  return map[v] || ''
}

// 對話框
const dialogVisible = ref(false)

const defaultForm = (): OrderData => ({
  customerId: null,
  orderDate: new Date().toISOString().slice(0, 10),
  deliveryMethod: '',
  paymentMethod: '',
  notes: ''
})

const formData = ref<OrderData>(defaultForm())

const handleAdd = () => {
  formData.value = defaultForm()
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

const handleEditOrder = (row: OrderData) => {
  editFormData.value = { ...row }
  editFormRef.value?.clearValidate()
  editDialogVisible.value = true
}

watch(() => editFormData.value.deliveryMethod, (method) => {
  if ((method === 'PERSONAL' || method === 'PICKUP') && editFormData.value.orderStatus === 'SHIPPED') {
    editFormData.value.orderStatus = 'CONFIRMED'
  }
})

const cancelOrderVisible = ref(false)
const cancelSnakeStatuses = ref<Record<number, string>>({})
const cancelActiveItems = ref<OrderItemData[]>([])

const handleSaveEdit = async () => {
  if (saving.value) return
  try {
    await editFormRef.value?.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }
  const originalStatus = tableData.value.find(o => o.id === editFormData.value.id)?.orderStatus
  const isChangingToCancel = editFormData.value.orderStatus === 'CANCELLED' && originalStatus !== 'CANCELLED'

  if (isChangingToCancel) {
    loading.value = true
    try {
      const res = await orderApi.getOrderById(editFormData.value.id!)
      if (res.code === 200) {
        const activeItems = (res.data.items ?? []).filter(item => item.status === 'ACTIVE')
        if (activeItems.length > 0) {
          cancelActiveItems.value = activeItems
          const statuses: Record<number, string> = {}
          activeItems.forEach(item => { if (item.snakeId) statuses[item.snakeId] = 'IN_STOCK' })
          cancelSnakeStatuses.value = statuses
          editDialogVisible.value = false
          cancelOrderVisible.value = true
          return
        }
      }
    } finally {
      loading.value = false
    }
  }

  saving.value = true
  try {
    const res = await orderApi.updateOrder(editFormData.value.id!, editFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editDialogVisible.value = false
      const idx = tableData.value.findIndex(o => o.id === editFormData.value.id)
      if (idx !== -1) tableData.value[idx] = res.data
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    console.error('更新訂單失敗:', error)
    ElMessage.error(error.response?.data?.message || '更新失敗')
  } finally {
    saving.value = false
  }
}

const handleConfirmCancel = async () => {
  loading.value = true
  try {
    const res = await orderApi.cancelOrder(editFormData.value.id!, cancelSnakeStatuses.value)
    if (res.code === 200) {
      ElMessage.success('訂單已取消，蛇隻狀態已更新')
      cancelOrderVisible.value = false
      const idx = tableData.value.findIndex(o => o.id === editFormData.value.id)
      if (idx !== -1) {
        tableData.value[idx]!.orderStatus = 'CANCELLED'
        tableData.value[idx]!.orderStatusLabel = '已取消'
      }
    } else {
      ElMessage.error(res.message || '取消失敗')
    }
  } catch (error: any) {
    console.error('取消訂單失敗:', error)
    ElMessage.error('取消失敗')
  } finally {
    loading.value = false
  }
}

const deleteTargetId = ref<number | null>(null)
const deleteActiveItems = ref<OrderItemData[]>([])
const deleteSnakeStatuses = ref<Record<number, string>>({})
const deleteCleanupVisible = ref(false)

const handleDelete = async (row: OrderData) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆訂單嗎？', '警告', { type: 'warning' })
    loading.value = true
    const res = await orderApi.getOrderById(row.id!)
    if (res.code === 200) {
      const activeItems = (res.data.items ?? []).filter(item => item.status === 'ACTIVE')
      if (activeItems.length > 0) {
        deleteTargetId.value = row.id!
        deleteActiveItems.value = activeItems
        const statuses: Record<number, string> = {}
        activeItems.forEach(item => { if (item.snakeId) statuses[item.snakeId] = 'IN_STOCK' })
        deleteSnakeStatuses.value = statuses
        deleteCleanupVisible.value = true
        return
      }
    }
    await doDeleteOrder(row.id!)
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('刪除失敗:', error)
      ElMessage.error('刪除失敗')
    }
  } finally {
    loading.value = false
  }
}

const handleConfirmDeleteWithCleanup = async () => {
  if (!deleteTargetId.value) return
  loading.value = true
  try {
    await doDeleteOrder(deleteTargetId.value, deleteSnakeStatuses.value)
    deleteCleanupVisible.value = false
  } catch (error: any) {
    console.error('刪除失敗:', error)
    ElMessage.error('刪除失敗')
  } finally {
    loading.value = false
  }
}

const doDeleteOrder = async (id: number, snakeStatuses?: Record<number, string>) => {
  const res = await orderApi.deleteOrder(id, snakeStatuses)
  if (res.code === 200) {
    ElMessage.success('刪除成功')
    tableData.value = tableData.value.filter(o => o.id !== id)
    total.value--
  } else {
    ElMessage.error(res.message || '刪除失敗')
  }
}

const handleSave = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('請填寫必填欄位')
    return
  }
  loading.value = true
  try {
    const res = await orderApi.createOrder(formData.value)
    if (res.code === 200) {
      const newOrderId = res.data.id!
      dialogVisible.value = false
      if (pendingSnakeId.value) {
        await orderApi.addOrderItem(newOrderId, {
          snakeId: pendingSnakeId.value,
          originalPrice: 0,
          discountAmount: 0,
          discountNotes: '',
          actualPrice: 0,
        })
        pendingSnakeId.value = null
      }
      router.push(`/orders/${newOrderId}`)
    } else {
      ElMessage.error(res.message || '建立失敗')
    }
  } catch (error: any) {
    console.error('建立訂單失敗:', error)
    ElMessage.error(error.response?.data?.message || '建立失敗')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.orders-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-select {
  width: 200px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}


@media screen and (max-width: 768px) {
  .orders-page {
    padding: 10px;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-select {
    width: 100%;
  }

  .pagination {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>
