<template>
  <div class="customer-detail-page">
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button :icon="ArrowLeft" @click="router.back()">返回</el-button>
          </div>
          <el-button type="primary" size="small" @click="handleEdit">編輯</el-button>
        </div>
      </template>
      <div v-loading="loading">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ customer.name }}</el-descriptions-item>
          <el-descriptions-item label="性別">{{ customer.genderLabel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="生日">{{ customer.birthday || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手機">{{ customer.phone }}</el-descriptions-item>
          <el-descriptions-item label="Email">{{ customer.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="統一編號">{{ customer.taxId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="國家">{{ customer.country || '-' }}</el-descriptions-item>
          <el-descriptions-item label="郵遞區號">{{ customer.postalCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ customer.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="偏好配送時間">{{ customer.preferredDeliveryTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客戶類型">{{ customer.customerType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客戶等級">{{ customer.customerLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="黑名單">
            <el-tag :type="customer.blacklisted ? 'danger' : 'success'" size="small">
              {{ customer.blacklisted ? '是' : '否' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="銀行">{{ customer.bank || '-' }}</el-descriptions-item>
          <el-descriptions-item label="帳號末五碼">{{ customer.accountLastFive || '-' }}</el-descriptions-item>
          <el-descriptions-item label="備註" :span="2">{{ customer.notes || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>

    <!-- 歷史訂單 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <span>歷史訂單</span>
      </template>
      <el-table :data="orders" stripe v-loading="ordersLoading" empty-text="尚無訂單記錄">
        <el-table-column prop="id" label="訂單編號" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="router.push(`/orders/${row.id}`)">{{ row.id }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="orderDate" label="訂單日期" width="120" />
        <el-table-column label="配送方式" width="100">
          <template #default="{ row }">{{ deliveryMethodLabel(row.deliveryMethod) }}</template>
        </el-table-column>
        <el-table-column label="訂單狀態" width="100">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.orderStatus)" size="small">
              {{ orderStatusLabel(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="付款狀態" width="110">
          <template #default="{ row }">
            <el-tag :type="paymentStatusType(row.paymentStatus)" size="small">
              {{ paymentStatusLabel(row.paymentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="總金額" width="120">
          <template #default="{ row }">
            {{ row.totalAmount != null ? `$${row.totalAmount}` : '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 編輯對話框 -->
    <el-dialog v-model="dialogVisible" title="編輯客戶詳細資料" width="600px" top="5vh">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="請輸入姓名或公司名稱" />
        </el-form-item>
        <el-form-item label="性別">
          <el-select v-model="formData.gender" placeholder="請選擇" clearable style="width: 100%">
            <el-option label="男" value="MALE" />
            <el-option label="女" value="FEMALE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="formData.birthday"
            type="date"
            placeholder="選填"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="手機號碼" prop="phone">
          <el-input v-model="formData.phone" placeholder="請輸入手機號碼" />
        </el-form-item>
        <el-form-item label="Email">
          <el-input v-model="formData.email" placeholder="選填" />
        </el-form-item>
        <el-form-item label="國家">
          <el-input v-model="formData.country" placeholder="選填" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="formData.address" placeholder="選填" />
        </el-form-item>
        <el-form-item label="郵遞區號">
          <el-input v-model="formData.postalCode" placeholder="選填" style="width: 160px" />
        </el-form-item>
        <el-form-item label="統一編號">
          <el-input v-model="formData.taxId" placeholder="選填" style="width: 200px" />
        </el-form-item>
        <el-form-item label="偏好配送時間">
          <el-input v-model="formData.preferredDeliveryTime" placeholder="如：下午、週末" />
        </el-form-item>
        <el-form-item label="客戶類型">
          <el-input v-model="formData.customerType" placeholder="如：一般客戶、企業客戶" />
        </el-form-item>
        <el-form-item label="客戶等級">
          <el-input v-model="formData.customerLevel" placeholder="如：VIP、普通" />
        </el-form-item>
        <el-form-item label="黑名單">
          <el-switch v-model="formData.blacklisted" active-text="是" inactive-text="否" />
        </el-form-item>
        <el-form-item label="銀行">
          <el-input v-model="formData.bank" clearable placeholder="選填" />
        </el-form-item>
        <el-form-item label="帳號末五碼">
          <el-input v-model="formData.accountLastFive" clearable placeholder="選填" maxlength="5" />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3" placeholder="喜好品種、喜好品系、預算等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">儲存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { customerApi, type CustomerData } from '@/api/customerApi'
import { orderApi, type OrderData } from '@/api/orderApi'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)
const dialogVisible = ref(false)

const customer = ref<CustomerData>({
  name: '',
  phone: ''
})

const formData = ref<CustomerData>({ name: '', phone: '' })

const formRules: FormRules = {
  name: [{ required: true, message: '請輸入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '請輸入手機號碼', trigger: 'blur' }]
}

const orders = ref<OrderData[]>([])
const ordersLoading = ref(false)

const loadCustomer = async () => {
  const id = Number(route.params.id)
  loading.value = true
  try {
    const response = await customerApi.getCustomerById(id)
    if (response.code === 200) {
      customer.value = response.data
    } else {
      ElMessage.error(response.message || '載入失敗')
    }
  } catch (error) {
    console.error('載入客戶資料失敗:', error)
    ElMessage.error('載入客戶資料失敗')
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  const id = Number(route.params.id)
  ordersLoading.value = true
  try {
    const response = await orderApi.getOrdersByCustomerId(id)
    if (response.code === 200) {
      orders.value = response.data
    }
  } catch (error) {
    console.error('載入訂單失敗:', error)
  } finally {
    ordersLoading.value = false
  }
}

const deliveryMethodLabel = (v: string) => {
  const map: Record<string, string> = { DELIVERY: '宅配', MEET: '面交', PICKUP: '自取' }
  return map[v] || v || '-'
}

const orderStatusLabel = (v: string) => {
  const map: Record<string, string> = {
    PENDING: '待確認', CONFIRMED: '已確認', SHIPPED: '已出貨',
    COMPLETED: '已完成', CANCELLED: '已取消'
  }
  return map[v] || v || '-'
}

const orderStatusType = (v: string): any => {
  const map: Record<string, string> = {
    PENDING: 'warning', CONFIRMED: 'primary', SHIPPED: 'info',
    COMPLETED: 'success', CANCELLED: 'danger'
  }
  return map[v] || ''
}

const paymentStatusLabel = (v: string) => {
  const map: Record<string, string> = {
    UNPAID: '未付款', DEPOSIT_PAID: '訂金已付',
    FULLY_PAID: '全額已付', REFUNDED: '已退款'
  }
  return map[v] || v || '-'
}

const paymentStatusType = (v: string): any => {
  const map: Record<string, string> = {
    UNPAID: 'danger', DEPOSIT_PAID: 'warning',
    FULLY_PAID: 'success', REFUNDED: 'info'
  }
  return map[v] || ''
}

const handleEdit = () => {
  formData.value = { ...customer.value }
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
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
    const response = await customerApi.updateCustomer(customer.value.id!, formData.value)
    if (response.code === 200) {
      ElMessage.success('儲存成功')
      customer.value = response.data
      dialogVisible.value = false
    } else {
      ElMessage.error(response.message || '儲存失敗')
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '儲存失敗')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCustomer()
  loadOrders()
})
</script>

<style scoped>
.customer-detail-page {
  padding: 20px;
}


.info-card {
  margin-top: 20px;
}

.info-card:first-child {
  margin-top: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
}
</style>
