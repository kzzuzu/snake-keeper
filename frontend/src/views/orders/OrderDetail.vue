<template>
  <div class="order-detail-page" v-loading="loading">
    <!-- 頁首 -->
    <div class="page-header">
      <el-button @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <template v-if="order">
      <!-- 基本資訊 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>基本資訊</span>
            <el-button size="small" type="primary" @click="handleEditBasic">編輯</el-button>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="訂單編號">{{ order.id }}</el-descriptions-item>
          <el-descriptions-item label="客戶">
            <el-link type="primary" @click="router.push(`/customers/${order.customerId}`)">
              {{ order.customerName }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="訂單日期">{{ order.orderDate }}</el-descriptions-item>
          <el-descriptions-item label="配送方式">{{ order.deliveryMethodLabel || order.deliveryMethod }}</el-descriptions-item>
          <el-descriptions-item label="訂單狀態">
            <el-tag :type="orderStatusType(order.orderStatus)" size="small">
              {{ orderStatusLabel(order.orderStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="備註">{{ order.notes || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 訂單品項 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>訂單品項</span>
            <el-button type="primary" size="small" @click="handleAddItem">
              <el-icon><Plus /></el-icon>
              新增品項
            </el-button>
          </div>
        </template>
        <el-table :data="order.items || []" stripe>
          <el-table-column type="index" label="序號" width="60" />
          <el-table-column prop="snakeCode" label="蛇代號" width="130">
            <template #default="{ row }">
              <el-link type="primary" @click="router.push(`/snakes/detail/${row.snakeCode}`)">
                {{ row.snakeCode }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column prop="snakeMorph" label="品系" min-width="120">
            <template #default="{ row }">{{ row.snakeMorph || '-' }}</template>
          </el-table-column>
          <el-table-column label="原價" width="110">
            <template #default="{ row }">${{ row.originalPrice }}</template>
          </el-table-column>
          <el-table-column label="品項折扣" width="110">
            <template #default="{ row }">
              {{ row.discountAmount && Number(row.discountAmount) > 0 ? `$${row.discountAmount}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="實際售價" width="120">
            <template #default="{ row }"><strong>${{ row.actualPrice }}</strong></template>
          </el-table-column>
          <el-table-column label="狀態" width="110">
            <template #default="{ row }">
              <el-tooltip
                v-if="row.status === 'RETURNED'"
                placement="top"
                :content="`退貨原因：${row.returnReasonLabel || '-'}${row.returnNotes ? '\n備註：' + row.returnNotes : ''}`"
              >
                <el-tag :type="itemStatusType(row.status)" size="small" style="cursor: default;">
                  {{ row.statusLabel || itemStatusLabel(row.status) }}
                </el-tag>
              </el-tooltip>
              <el-tag v-else :type="itemStatusType(row.status)" size="small">
                {{ row.statusLabel || itemStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="190" fixed="right">
            <template #default="{ row }">
              <el-button
                  v-if="row.status === 'ACTIVE'"
                  size="small"
                  type="warning"
                  @click="handleReturnItem(row)"
              >退貨</el-button>
              <el-button
                  v-if="row.status === 'ACTIVE'"
                  size="small"
                  type="info"
                  @click="handleExchangeItem(row)"
              >換貨</el-button>
              <el-button size="small" type="danger" @click="handleDeleteItem(row)">刪除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="items-total" v-if="order.items && order.items.length > 0">
          共 {{ order.items.length }} 項，品項總金額(還未計算整筆折扣)：<strong>${{ computedItemsTotal }}</strong>
        </div>
      </el-card>

      <!-- 付款資訊 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>付款資訊</span>
            <el-button size="small" type="primary" @click="handleEditPayment">編輯</el-button>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="付款狀態">
            <el-tag :type="paymentStatusType(order.paymentStatus)" size="small">
              {{ paymentStatusLabel(order.paymentStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="付款方式">{{ order.paymentMethodLabel || order.paymentMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="品項折扣合計">
            <span v-if="computedItemsDiscount > 0">${{ computedItemsDiscount }}</span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="整筆折扣">
            <span v-if="order.discountAmount && Number(order.discountAmount) > 0">
              ${{ order.discountAmount }}
              <span v-if="order.discountNotes" class="muted">（{{ order.discountNotes }}）</span>
            </span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="原價合計">${{ computedSubtotal }}</el-descriptions-item>
          <el-descriptions-item label="總金額" :span="2">
            <strong>${{ order.totalAmount ?? 0 }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="訂金金額">
            {{ order.depositAmount ? `$${order.depositAmount}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="訂金付款日期">{{ order.depositPaidDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="尾款金額">
            {{ order.balanceAmount ? `$${order.balanceAmount}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="尾款付款日期">{{ order.balancePaidDate || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="order.paymentNotes" class="notes-block">
          <strong>付款備註：</strong>{{ order.paymentNotes }}
        </div>
      </el-card>

      <!-- 物流資訊 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>物流資訊</span>
            <el-button size="small" type="primary" @click="handleEditLogistics">編輯</el-button>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="物流種類">
            {{ { KURONEKO: '黑貓', AIR: '空軍' }[order.deliveryMethod ?? ''] || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="物流單號" :span="2">{{ order.trackingNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="出貨日期">{{ order.shippedDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="送達日期">{{ order.deliveredDate || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 退款資訊 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>退款資訊</span>
            <el-button size="small" type="primary" @click="handleEditRefund">編輯</el-button>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="退款金額">
            {{ order.refundAmount && Number(order.refundAmount) > 0 ? `$${order.refundAmount}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="退款日期">{{ order.refundDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款備註">{{ order.refundNotes || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </template>

    <!-- 編輯基本資訊 -->
    <el-dialog v-model="editBasicVisible" title="編輯基本資訊" width="500px">
      <el-form :model="editFormData" label-width="100px">
        <el-form-item label="訂單日期">
          <el-date-picker
            v-model="editFormData.orderDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="配送方式">
          <el-select v-model="editFormData.deliveryMethod" style="width: 100%">
            <el-option label="宅配(黑貓)" value="KURONEKO" />
            <el-option label="宅配(空軍)" value="AIR" />
            <el-option label="自取" value="PICKUP" />
            <el-option label="親送" value="PERSONAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="訂單狀態">
          <el-select v-model="editFormData.orderStatus" style="width: 100%">
            <el-option label="待確認" value="PENDING" />
            <el-option label="已確認" value="CONFIRMED" />
            <el-option v-if="editFormData.deliveryMethod !== 'PERSONAL' && editFormData.deliveryMethod !== 'PICKUP'" label="已出貨" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="editFormData.notes" type="textarea" :rows="3" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editBasicVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit()">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯付款資訊 -->
    <el-dialog v-model="editPaymentVisible" title="編輯付款資訊" width="500px">
      <el-form :model="editFormData" label-width="120px">
        <el-form-item label="付款狀態">
          <el-select v-model="editFormData.paymentStatus" style="width: 100%">
            <el-option label="未付款" value="UNPAID" />
            <el-option label="訂金已付" value="DEPOSIT_PAID" />
            <el-option label="全額已付" value="FULLY_PAID" />
            <el-option label="已退款" value="REFUNDED" />
          </el-select>
        </el-form-item>
        <el-form-item label="付款方式">
          <el-select v-model="editFormData.paymentMethod" clearable style="width: 100%">
            <el-option label="銀行轉帳" value="BANK_TRANSFER" />
            <el-option label="現金" value="CASH" />
            <el-option label="信用卡" value="CREDIT_CARD" />
            <el-option label="行動支付" value="MOBILE_PAYMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="整筆折扣金額">
          <el-input-number v-model="editFormData.discountAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="折扣備註">
          <el-input v-model="editFormData.discountNotes" placeholder="選填" />
        </el-form-item>
        <el-form-item label="訂金金額">
          <el-input-number v-model="editFormData.depositAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="訂金付款日期">
          <el-date-picker
            v-model="editFormData.depositPaidDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="尾款金額">
          <el-input-number v-model="editFormData.balanceAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="尾款付款日期">
          <el-date-picker
            v-model="editFormData.balancePaidDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="付款備註">
          <el-input v-model="editFormData.paymentNotes" type="textarea" :rows="2" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editPaymentVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit()">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯物流資訊 -->
    <el-dialog v-model="editLogisticsVisible" title="編輯物流資訊" width="500px">
      <el-form :model="editFormData" label-width="100px">
        <el-form-item label="物流單號">
          <el-input v-model="editFormData.trackingNumber" placeholder="選填" />
        </el-form-item>
        <el-form-item label="出貨日期">
          <el-date-picker
            v-model="editFormData.shippedDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="送達日期">
          <el-date-picker
            v-model="editFormData.deliveredDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editLogisticsVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit()">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯退款資訊 -->
    <el-dialog v-model="editRefundVisible" title="編輯退款資訊" width="500px">
      <el-form :model="editFormData" label-width="100px">
        <el-form-item label="退款金額">
          <el-input-number v-model="editFormData.refundAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="退款日期">
          <el-date-picker
            v-model="editFormData.refundDate"
            type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="退款備註">
          <el-input v-model="editFormData.refundNotes" placeholder="選填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editRefundVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit()">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 新增品項對話框 -->
    <el-dialog v-model="itemDialogVisible" title="新增訂單品項" width="500px">
      <el-form ref="itemFormRef" :model="itemFormData" :rules="itemFormRules" label-width="120px">
        <el-form-item label="蛇隻" prop="snakeId">
          <el-select
            v-model="itemFormData.snakeId"
            placeholder="請選擇蛇隻"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="s in availableSnakes"
              :key="s.id"
              :label="`${s.code}${s.morphZh ? ' - ' + s.morphZh : ''}`"
              :value="s.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原價" prop="originalPrice">
          <el-input-number v-model="itemFormData.originalPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="品項折扣">
          <el-input-number v-model="itemFormData.discountAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="折扣備註">
          <el-input v-model="itemFormData.discountNotes" placeholder="選填" />
        </el-form-item>
        <el-form-item label="實際售價" prop="actualPrice">
          <el-input-number v-model="itemFormData.actualPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveItem">新增</el-button>
      </template>
    </el-dialog>
  <!-- 換貨對話框 -->
  <el-dialog v-model="exchangeDialogVisible" title="換貨" width="420px">
    <p style="margin-bottom: 16px; color: #606266;">
      選擇要換入的新蛇隻。舊蛇將自動改回「庫存中」，新蛇改為「已售出」。
    </p>
    <el-form label-width="80px">
      <el-form-item label="新蛇隻">
        <el-select
          v-model="exchangeNewSnakeId"
          placeholder="請選擇蛇隻"
          style="width: 100%"
          filterable
        >
          <el-option
            v-for="s in availableSnakes"
            :key="s.id"
            :label="`${s.code}${s.morphZh ? ' - ' + s.morphZh : ''}`"
            :value="s.id"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="exchangeDialogVisible = false">取消</el-button>
      <el-button type="primary" :disabled="!exchangeNewSnakeId" @click="handleSaveExchange">確認換貨</el-button>
    </template>
  </el-dialog>
  <!-- 退貨對話框 -->
  <el-dialog v-model="returnDialogVisible" :title="`退貨 - ${returnTargetItem?.snakeCode}`" width="420px">
    <el-form :model="returnFormData" label-width="100px">
      <el-form-item label="退貨原因" required>
        <el-radio-group v-model="returnFormData.returnReason">
          <el-radio value="DEATH">死亡</el-radio>
          <el-radio value="ILLNESS">生病</el-radio>
          <el-radio value="OTHER">其他</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="備註">
        <el-input
          v-model="returnFormData.returnNotes"
          type="textarea"
          :rows="3"
          placeholder="選填"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="returnDialogVisible = false">取消</el-button>
      <el-button type="danger" @click="handleSaveReturn">確認退貨</el-button>
    </template>
  </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { orderApi, type OrderData, type OrderItemData } from '@/api/orderApi'
import { snakeApi, type SnakeData } from '@/api/snakeApi'

const route = useRoute()
const router = useRouter()

const orderId = Number(route.params.id)
const order = ref<OrderData | null>(null)
const loading = ref(false)
const availableSnakes = ref<SnakeData[]>([])

// --- 載入資料 ---

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await orderApi.getOrderById(orderId)
    if (res.code === 200) {
      order.value = res.data
    } else {
      ElMessage.error(res.message || '載入失敗')
    }
  } catch (error) {
    console.error('載入訂單失敗:', error)
    ElMessage.error('無法載入訂單資料')
  } finally {
    loading.value = false
  }
}

const loadSnakes = async () => {
  try {
    const res = await snakeApi.getAllSnakes()
    if (res.code === 200) {
      availableSnakes.value = res.data.filter(s => s.status === 'IN_STOCK')
    }
  } catch (error) {
    console.error('載入蛇隻資料失敗:', error)
  }
}

onMounted(() => {
  loadOrder()
  loadSnakes()
})

const computedSubtotal = computed(() =>
  (order.value?.items ?? []).reduce((sum, item) => sum + Number(item.originalPrice ?? 0), 0)
)

const computedItemsDiscount = computed(() =>
  (order.value?.items ?? []).reduce((sum, item) => sum + Number(item.discountAmount ?? 0), 0)
)

const computedItemsTotal = computed(() =>
  (order.value?.items ?? [])
    .filter(item => item.status === 'ACTIVE')
    .reduce((sum, item) => sum + Number(item.actualPrice ?? 0), 0)
)



const orderStatusLabel = (v?: string) => {
  const map: Record<string, string> = {
    PENDING: '待確認', CONFIRMED: '已確認', SHIPPED: '已出貨',
    COMPLETED: '已完成', CANCELLED: '已取消'
  }
  return v ? (map[v] || v) : '-'
}

const orderStatusType = (v?: string): any => {
  const map: Record<string, string> = {
    PENDING: 'warning', CONFIRMED: 'primary', SHIPPED: 'info',
    COMPLETED: 'success', CANCELLED: 'danger'
  }
  return v ? (map[v] || '') : ''
}

const paymentStatusLabel = (v?: string) => {
  const map: Record<string, string> = {
    UNPAID: '未付款', DEPOSIT_PAID: '訂金已付',
    FULLY_PAID: '全額已付', REFUNDED: '已退款'
  }
  return v ? (map[v] || v) : '-'
}

const paymentStatusType = (v?: string): any => {
  const map: Record<string, string> = {
    UNPAID: 'danger', DEPOSIT_PAID: 'warning',
    FULLY_PAID: 'success', REFUNDED: 'info'
  }
  return v ? (map[v] || '') : ''
}


const itemStatusLabel = (v?: string) => {
  const map: Record<string, string> = { ACTIVE: '正常', RETURNED: '已退貨', EXCHANGED: '已換貨' }
  return v ? (map[v] || v) : 'ACTIVE'
}

const itemStatusType = (v?: string): any => {
  const map: Record<string, string> = { ACTIVE: 'success', RETURNED: 'danger', EXCHANGED: 'warning' }
  return v ? (map[v] || '') : 'success'
}

// --- 編輯對話框 ---

const editBasicVisible = ref(false)
const editPaymentVisible = ref(false)
const editLogisticsVisible = ref(false)
const editRefundVisible = ref(false)
const editFormData = ref<OrderData>({} as OrderData)

const handleEditBasic = () => {
  editFormData.value = { ...order.value! }
  editBasicVisible.value = true
}

const handleEditPayment = () => {
  editFormData.value = { ...order.value! }
  editPaymentVisible.value = true
}

const handleEditLogistics = () => {
  editFormData.value = { ...order.value! }
  editLogisticsVisible.value = true
}

const handleEditRefund = () => {
  editFormData.value = { ...order.value! }
  editRefundVisible.value = true
}

watch(() => editFormData.value.deliveryMethod, (method) => {
  if ((method === 'PERSONAL' || method === 'PICKUP') && editFormData.value.orderStatus === 'SHIPPED') {
    editFormData.value.orderStatus = 'CONFIRMED'
  }
})

const closeAllEditDialogs = () => {
  editBasicVisible.value = false
  editPaymentVisible.value = false
  editLogisticsVisible.value = false
  editRefundVisible.value = false
}

const handleSaveEdit = async () => {
  loading.value = true
  try {
    const res = await orderApi.updateOrder(orderId, editFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      closeAllEditDialogs()
      await loadOrder()
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    console.error('更新訂單失敗:', error)
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

// --- 訂單品項 ---

const itemDialogVisible = ref(false)
const itemFormRef = ref<FormInstance>()

const itemFormRules: FormRules = {
  snakeId:       [{ required: true, message: '請選擇蛇隻', trigger: 'change' }],
  originalPrice: [{ required: true, message: '請輸入原價', trigger: 'blur' }],
  actualPrice:   [{ required: true, message: '請輸入實際售價', trigger: 'blur' }]
}

const defaultItemForm = (): OrderItemData => ({
  snakeId: 0,
  originalPrice: 0,
  discountAmount: 0,
  discountNotes: '',
  actualPrice: 0
})

const itemFormData = ref<OrderItemData>(defaultItemForm())

const handleAddItem = () => {
  itemFormData.value = defaultItemForm()
  itemDialogVisible.value = true
  setTimeout(() => itemFormRef.value?.clearValidate(), 0)
}

const handleSaveItem = async () => {
  if (!itemFormRef.value) return
  try {
    await itemFormRef.value.validate()
  } catch {
    ElMessage.warning('請填寫必填欄位')
    return
  }
  loading.value = true
  try {
    const res = await orderApi.addOrderItem(orderId, itemFormData.value)
    if (res.code === 200) {
      ElMessage.success('品項新增成功')
      itemDialogVisible.value = false
      await loadOrder()
    } else {
      ElMessage.error(res.message || '新增失敗')
    }
  } catch (error: any) {
    console.error('新增品項失敗:', error)
    ElMessage.error('新增失敗')
  } finally {
    loading.value = false
  }
}

const returnDialogVisible = ref(false)
const returnTargetItem = ref<OrderItemData | null>(null)
const returnFormData = ref({ returnReason: '', returnNotes: '' })

const handleReturnItem = (row: OrderItemData) => {
  returnTargetItem.value = row
  returnFormData.value = { returnReason: '', returnNotes: '' }
  returnDialogVisible.value = true
}

const handleSaveReturn = async () => {
  if (!returnFormData.value.returnReason) {
    ElMessage.warning('請選擇退貨原因')
    return
  }
  loading.value = true
  try {
    const res = await orderApi.returnOrderItem(
      orderId,
      returnTargetItem.value!.id!,
      returnFormData.value.returnReason,
      returnFormData.value.returnNotes || undefined
    )
    if (res.code === 200) {
      ElMessage.success('已標記退貨，訂單金額已更新')
      returnDialogVisible.value = false
      await loadOrder()
    } else {
      ElMessage.error(res.message || '退貨失敗')
    }
  } catch (error: any) {
    console.error('標記退貨失敗:', error)
    ElMessage.error('退貨失敗')
  } finally {
    loading.value = false
  }
}

const exchangeDialogVisible = ref(false)
const exchangeNewSnakeId = ref<number | null>(null)
const exchangeTargetItem = ref<OrderItemData | null>(null)

const handleExchangeItem = (row: OrderItemData) => {
  exchangeTargetItem.value = row
  exchangeNewSnakeId.value = null
  exchangeDialogVisible.value = true
}

const handleSaveExchange = async () => {
  if (!exchangeNewSnakeId.value || !exchangeTargetItem.value) return
  loading.value = true
  try {
    const res = await orderApi.exchangeOrderItem(orderId, exchangeTargetItem.value.id!, exchangeNewSnakeId.value)
    if (res.code === 200) {
      ElMessage.success('換貨成功，蛇隻狀態已更新')
      exchangeDialogVisible.value = false
      await loadOrder()
    } else {
      ElMessage.error(res.message || '換貨失敗')
    }
  } catch (error: any) {
    console.error('換貨失敗:', error)
    ElMessage.error('換貨失敗')
  } finally {
    loading.value = false
  }
}

const handleDeleteItem = async (row: OrderItemData) => {
  try {
    await ElMessageBox.confirm('確定要刪除此品項嗎？刪除後訂單金額將自動重新計算。', '警告', { type: 'warning' })
    loading.value = true
    const res = await orderApi.deleteOrderItem(orderId, row.id!)
    if (res.code === 200) {
      ElMessage.success('刪除成功')
      await loadOrder()
    } else {
      ElMessage.error(res.message || '刪除失敗')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('刪除品項失敗:', error)
      ElMessage.error('刪除失敗')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.order-detail-page {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.notes-block {
  margin-top: 12px;
  padding: 10px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.muted {
  color: #909399;
  font-size: 12px;
}

.items-total {
  margin-top: 12px;
  text-align: right;
  font-size: 14px;
  color: #606266;
}

@media screen and (max-width: 768px) {
  .order-detail-page {
    padding: 10px;
  }

  .page-header {
    flex-wrap: wrap;
  }
}
</style>
