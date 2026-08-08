<template>
  <div class="order-detail-page" v-loading="loading">
    <!-- 頁首 -->
    <div class="page-header">
      <el-button @click="router.back()">
        <el-icon>
          <ArrowLeft/>
        </el-icon>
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
          <el-descriptions-item label="配送方式">{{ order.deliveryMethodLabel || order.deliveryMethod }}
          </el-descriptions-item>
          <el-descriptions-item label="訂單狀態">
            <el-tag :type="orderStatusType(order.orderStatus)" size="small">
              {{ order.orderStatusLabel || order.orderStatus }}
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
              <el-icon>
                <Plus/>
              </el-icon>
              新增品項
            </el-button>
          </div>
        </template>
        <el-table :data="order.items || []" stripe>
          <el-table-column type="index" label="序號" width="60"/>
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
              {{ row.discountAmount != null ? `$${row.discountAmount}` : '-' }}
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
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <div class="action-buttons">
                <template v-if="row.status === 'ACTIVE'">
                  <el-button size="small" @click="handleEditItem(row)">編輯</el-button>
                  <el-button size="small" type="warning" @click="handleReturnItem(row)">退貨</el-button>
                </template>
                <el-button v-if="order?.orderStatus === 'PENDING'" size="small" type="danger" @click="handleDeleteItem(row)">刪除</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 付款資訊 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>付款資訊</span>
            <el-button size="small" type="primary" @click="handleEditPayment">編輯</el-button>
          </div>
        </template>
        <el-alert
            v-if="order.depositAmount != null && order.depositAmount > computedTotalAmount"
            type="warning"
            :closable="false"
            style="margin-bottom: 12px;"
        >
          訂金金額（${{ order.depositAmount }}）已超過目前總金額（${{ computedTotalAmount }}），請確認退款金額是否需要調整。
        </el-alert>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="付款狀態">
            <el-tag :type="paymentStatusType(order.paymentStatus)" size="small">
              {{ order.paymentStatusLabel || order.paymentStatus }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="付款方式">{{ order.paymentMethodLabel || order.paymentMethod || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="銀行">{{ order.bank || '-' }}</el-descriptions-item>
          <el-descriptions-item label="帳號末五碼">{{ order.accountLastFive || '-' }}</el-descriptions-item>
          <el-descriptions-item label="原價合計">
            ${{ computedSubtotal }}
          </el-descriptions-item>
          <el-descriptions-item label="品項折扣合計">
            ${{ computedItemsDiscount }}
          </el-descriptions-item>
          <el-descriptions-item label="整筆折扣">
            {{ order.discountAmount != null ? `$${order.discountAmount}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="總金額">
            <strong>${{ computedTotalAmount }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="訂金金額">
            {{ order.depositAmount != null ? `$${order.depositAmount}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="訂金付款日期">{{ order.depositPaidDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="尾款金額">
            <strong>${{ computedBalanceAmount }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="尾款付款日期">{{ order.balancePaidDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="折扣備註" :span="4">
            {{ order.discountNotes || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="付款備註" :span="4">
            {{ order.paymentNotes || '-' }}
          </el-descriptions-item>
        </el-descriptions>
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
            {{ order.deliveryMethodLabel || order.deliveryMethod || '-' }}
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
          <el-descriptions-item label="款項類型">
            <el-tag v-if="order.refundDirection === 'TO_CUSTOMER'" type="success" size="small">{{ order.refundDirectionLabel }}</el-tag>
            <el-tag v-else-if="order.refundDirection === 'FROM_CUSTOMER'" type="warning" size="small">{{ order.refundDirectionLabel }}</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款金額">
            <template v-if="order.refundAmount != null">
              <span :style="order.refundDirection === 'FROM_CUSTOMER' ? 'color: #e6a23c; font-weight: bold' : 'color: #67c23a; font-weight: bold'">
                ${{ order.refundAmount }}
              </span>
            </template>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款日期">{{ order.refundDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退款備註">{{ order.refundNotes || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </template>

    <!-- 編輯基本資訊 -->
    <el-dialog v-model="editBasicVisible" title="編輯基本資訊" width="500px">
      <el-form ref="basicFormRef" :model="basicFormData" :rules="basicFormRules" label-width="100px">
        <el-form-item label="訂單日期" prop="orderDate">
          <el-date-picker
              v-model="basicFormData.orderDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="配送方式" prop="deliveryMethod">
          <el-select v-model="basicFormData.deliveryMethod" style="width: 100%">
            <el-option label="宅配(黑貓)" value="KURONEKO"/>
            <el-option label="宅配(空軍)" value="AIR"/>
            <el-option label="自取" value="PICKUP"/>
            <el-option label="親送" value="PERSONAL"/>
          </el-select>
        </el-form-item>
        <el-form-item label="訂單狀態" prop="orderStatus">
          <el-select v-model="basicFormData.orderStatus" style="width: 100%">
            <el-option label="待確認" value="PENDING"/>
            <el-option label="已確認" value="CONFIRMED"/>
            <el-option v-if="basicFormData.deliveryMethod !== 'PERSONAL' && basicFormData.deliveryMethod !== 'PICKUP'"
                label="已出貨" value="SHIPPED"/>
            <el-option label="已完成" value="COMPLETED"/>
            <el-option label="已取消" value="CANCELLED"/>
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="basicFormData.notes" type="textarea" :rows="3" placeholder="選填"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editBasicVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveBasic">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯付款資訊 -->
    <el-dialog v-model="editPaymentVisible" title="編輯付款資訊" width="500px">
      <el-form ref="paymentFormRef" :model="paymentFormData" :rules="paymentFormRules" label-width="120px">
        <el-form-item label="付款狀態" prop="paymentStatus">
          <el-select v-model="paymentFormData.paymentStatus" style="width: 100%">
            <el-option label="未付款" value="UNPAID"/>
            <el-option label="訂金已付" value="DEPOSIT_PAID"/>
            <el-option label="全額已付" value="FULLY_PAID"/>
            <el-option label="已退款" value="REFUNDED"/>
          </el-select>
        </el-form-item>
        <el-form-item label="付款方式">
          <el-select v-model="paymentFormData.paymentMethod" clearable style="width: 100%">
            <el-option label="銀行轉帳" value="BANK_TRANSFER"/>
            <el-option label="現金" value="CASH"/>
            <el-option label="信用卡" value="CREDIT_CARD"/>
            <el-option label="行動支付" value="MOBILE_PAYMENT"/>
          </el-select>
        </el-form-item>
        <el-form-item label="銀行">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-input v-model="paymentFormData.bank" clearable placeholder="選填" maxlength="100" style="flex: 1"/>
            <el-button @click="fillCustomerDefaultBank">帶入客戶預設</el-button>
          </div>
        </el-form-item>
        <el-form-item label="帳號末五碼" prop="accountLastFive">
          <el-input v-model="paymentFormData.accountLastFive" clearable placeholder="選填" maxlength="5"/>
        </el-form-item>
        <el-form-item label="原價合計">
          <el-input :value="`$${computedSubtotal}`" disabled style="width: 100%"/>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">由有效品項原價自動計算</div>
        </el-form-item>
        <el-form-item label="品項折扣合計">
          <el-input :value="`$${computedItemsDiscount}`" disabled style="width: 100%"/>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">由訂單品項自動計算</div>
        </el-form-item>
        <el-form-item label="整筆折扣" prop="discountAmount">
          <el-input-number v-model="paymentFormData.discountAmount" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="總金額">
          <el-input :value="`$${formTotalAmount}`" disabled style="width: 100%"/>
          <div style="width: 100%">
            <div style="font-size: 12px; color: #909399; margin-top: 4px;">原價合計 - 品項折扣合計 - 整筆折扣</div>
            <div v-if="paymentFormData.discountAmount > 0 && formTotalAmount === 0" style="font-size: 12px; color: #e6a23c; margin-top: 4px;">整筆折扣超過品項實際售價合計，總金額以 $0 計算</div>
          </div>
        </el-form-item>
        <el-form-item label="訂金金額" prop="depositAmount">
          <el-input-number v-model="paymentFormData.depositAmount" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="訂金付款日期" prop="depositPaidDate">
          <el-date-picker
              v-model="paymentFormData.depositPaidDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="尾款金額">
          <el-input :value="`$${formBalanceAmount}`" disabled style="width: 100%"/>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">總金額 - 訂金金額</div>
        </el-form-item>
        <el-form-item label="尾款付款日期" prop="balancePaidDate">
          <el-date-picker
              v-model="paymentFormData.balancePaidDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="折扣備註">
          <el-input v-model="paymentFormData.discountNotes" placeholder="選填" maxlength="200"/>
        </el-form-item>
        <el-form-item label="付款備註">
          <el-input v-model="paymentFormData.paymentNotes" type="textarea" :rows="2" placeholder="選填"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editPaymentVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePayment">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯物流資訊 -->
    <el-dialog v-model="editLogisticsVisible" title="編輯物流資訊" width="500px">
      <el-form ref="logisticsFormRef" :model="logisticsFormData" :rules="logisticsFormRules" label-width="100px">
        <el-form-item label="物流種類">
          <el-select
              v-model="logisticsFormData.deliveryMethod"
              style="width: 100%"
              @change="logisticsFormData.trackingNumber ? logisticsFormRef?.validateField('trackingNumber') : logisticsFormRef?.clearValidate('trackingNumber')"
          >
            <el-option label="宅配(黑貓)" value="KURONEKO"/>
            <el-option label="宅配(空軍)" value="AIR"/>
            <el-option label="自取" value="PICKUP"/>
            <el-option label="親送" value="PERSONAL"/>
          </el-select>
        </el-form-item>
        <el-form-item
            label="物流單號"
            prop="trackingNumber"
            :required="logisticsFormData.deliveryMethod === 'KURONEKO' || logisticsFormData.deliveryMethod === 'AIR'"
        >
          <el-input
              v-model="logisticsFormData.trackingNumber"
              :placeholder="logisticsFormData.deliveryMethod === 'PICKUP' || logisticsFormData.deliveryMethod === 'PERSONAL' ? '選填' : '請輸入物流單號'"
              maxlength="100"
          />
        </el-form-item>
        <el-form-item label="出貨日期">
          <el-date-picker
              v-model="logisticsFormData.shippedDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="送達日期" prop="deliveredDate">
          <el-date-picker
              v-model="logisticsFormData.deliveredDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editLogisticsVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveLogistics">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 編輯退款資訊 -->
    <el-dialog v-model="editRefundVisible" title="編輯退款資訊" width="500px">
      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 16px;"
      >
        此欄位為手動填寫，系統不會自動累加。若有多次退款或補款，請自行加總後填入最終金額。
      </el-alert>
      <el-form ref="refundFormRef" :model="refundFormData" :rules="refundFormRules" label-width="100px">
        <el-form-item label="款項類型">
          <el-radio-group v-model="refundFormData.refundDirection" style="width: 100%">
            <el-radio-button value="TO_CUSTOMER">退款給客戶</el-radio-button>
            <el-radio-button value="FROM_CUSTOMER">客戶需補款</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="退款金額" prop="refundAmount">
          <el-input-number v-model="refundFormData.refundAmount" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="退款日期" prop="refundDate">
          <el-date-picker
              v-model="refundFormData.refundDate"
              type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="退款備註">
          <el-input v-model="refundFormData.refundNotes" placeholder="選填" maxlength="200"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editRefundVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRefund">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 新增品項對話框 -->
    <el-dialog v-model="itemDialogVisible" title="新增訂單品項" width="500px">
      <el-form ref="itemFormRef" :model="itemFormData" :rules="itemFormRules" label-width="120px">
        <el-form-item label="蛇代號" prop="snakeId">
          <el-select
              v-model="itemFormData.snakeId"
              placeholder="請選擇蛇隻"
              style="width: 100%"
              filterable
          >
            <el-option
                v-for="s in availableSnakes"
                :key="s.id"
                :label="snakeOptionLabel(s)"
                :value="s.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原價" prop="originalPrice">
          <el-input-number v-model="itemFormData.originalPrice" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="品項折扣" prop="discountAmount">
          <el-input-number v-model="itemFormData.discountAmount" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="折扣備註">
          <el-input v-model="itemFormData.discountNotes" placeholder="選填" maxlength="200"/>
        </el-form-item>
        <el-form-item label="實際售價" prop="actualPrice">
          <el-input-number v-model="itemFormData.actualPrice" :min="0" :precision="0" style="width: 100%" disabled/>
          <div style="width: 100%">
            <div style="font-size: 12px; color: #909399; margin-top: 4px;">原價 - 品項折扣</div>
            <div v-if="(itemFormData.discountAmount ?? 0) > itemFormData.originalPrice" style="font-size: 12px; color: #e6a23c; margin-top: 4px;">品項折扣超過原價，實際售價將以 $0 計算</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveItem">新增</el-button>
      </template>
    </el-dialog>
    <!-- 編輯品項對話框 -->
    <el-dialog v-model="editItemDialogVisible" title="編輯品項" width="500px">
      <el-form ref="editItemFormRef" :model="editItemFormData" :rules="editItemFormRules" label-width="120px">
        <el-form-item label="原價" prop="originalPrice">
          <el-input-number v-model="editItemFormData.originalPrice" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="品項折扣" prop="discountAmount">
          <el-input-number v-model="editItemFormData.discountAmount" :precision="0" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="折扣備註">
          <el-input v-model="editItemFormData.discountNotes" placeholder="選填" maxlength="200"/>
        </el-form-item>
        <el-form-item label="實際售價" prop="actualPrice">
          <el-input-number v-model="editItemFormData.actualPrice" :min="0" :precision="0" style="width: 100%" disabled/>
          <div style="width: 100%">
            <div style="font-size: 12px; color: #909399; margin-top: 4px;">原價 - 品項折扣</div>
            <div v-if="(editItemFormData.discountAmount ?? 0) > editItemFormData.originalPrice" style="font-size: 12px; color: #e6a23c; margin-top: 4px;">品項折扣超過原價，實際售價將以 $0 計算</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editItemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEditItem">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 取消訂單 - 蛇隻狀態選擇 -->
    <el-dialog v-model="cancelOrderVisible" title="取消訂單" width="520px" :close-on-click-modal="false">
      <p style="margin-bottom: 16px; color: #606266;">請為每條有效蛇隻選擇取消後的狀態：</p>
      <el-table :data="activeItems" stripe>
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

    <!-- 退貨對話框 -->
    <el-dialog v-model="returnDialogVisible" :title="`退貨 - ${returnTargetItem?.snakeCode}`" width="420px">
      <el-alert
        v-if="activeItems.length === 1"
        type="warning"
        :closable="false"
        style="margin-bottom: 16px;"
      >
        此為訂單最後一筆有效品項，退貨後訂單狀態將自動變更為「已取消」。
      </el-alert>
      <el-form ref="returnFormRef" :model="returnFormData" :rules="returnFormRules" label-width="100px">
        <el-form-item label="退貨原因" prop="returnReason">
          <el-radio-group v-model="returnFormData.returnReason">
            <el-radio value="DEAD">死亡</el-radio>
            <el-radio value="SICK">生病</el-radio>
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
import {ref, computed, watch, onMounted} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {ArrowLeft, Plus} from '@element-plus/icons-vue'
import type {FormInstance, FormRules} from 'element-plus'
import {orderApi, type OrderData, type OrderItemData} from '@/api/orderApi'
import {useSnakeStore} from '@/stores/snakeStore'
import {useCustomerStore} from '@/stores/customerStore'
import {snakeOptionLabel} from '@/utils/snakeUtils'
import {createOrderBasicFormRules} from '@/validators/orderBasicRules'
import {createOrderPaymentFormRules} from '@/validators/orderPaymentRules'
import {createOrderLogisticsFormRules} from '@/validators/orderLogisticsRules'
import {createOrderRefundFormRules} from '@/validators/orderRefundRules'
import {createOrderEditItemFormRules, createOrderReturnFormRules} from '@/validators/orderItemRules'

const route = useRoute()
const router = useRouter()

const orderId = Number(route.params.id)
const order = ref<OrderData | null>(null)
const loading = ref(false)
const snakeStore = useSnakeStore()
const customerStore = useCustomerStore()
const availableSnakes = computed(() => snakeStore.inStockSnakes)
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
    ElMessage.error('無法載入訂單資料')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrder()
  snakeStore.loadAll()
})


const computedItemsDiscount = computed(() =>
    (order.value?.items ?? [])
        .filter(i => i.status === 'ACTIVE')
        .reduce((sum, item) => sum + Number(item.discountAmount ?? 0), 0)
)

const computedSubtotal = computed(() =>
    (order.value?.items ?? [])
        .filter(i => i.status === 'ACTIVE')
        .reduce((sum, i) => sum + Number(i.originalPrice ?? 0), 0)
)

const formTotalAmount = computed(() =>
    Math.max(0, computedSubtotal.value - computedItemsDiscount.value - Number(paymentFormData.value.discountAmount ?? 0))
)

const formBalanceAmount = computed(() =>
    Math.max(0, formTotalAmount.value - Number(paymentFormData.value.depositAmount ?? 0))
)

const computedTotalAmount = computed(() =>
    Math.max(0, computedSubtotal.value - computedItemsDiscount.value - Number(order.value?.discountAmount ?? 0))
)

const computedBalanceAmount = computed(() =>
    Math.max(0, computedTotalAmount.value - Number(order.value?.depositAmount ?? 0))
)

// Tag 顏色類型映射（只負責顯示顏色，Label 由後端提供）
const orderStatusType = (v?: string): any => {
  const map: Record<string, string> = {
    PENDING: 'warning', CONFIRMED: 'primary', SHIPPED: 'info',
    COMPLETED: 'success', CANCELLED: 'danger'
  }
  return v ? (map[v] || '') : ''
}

const paymentStatusType = (v?: string): any => {
  const map: Record<string, string> = {
    UNPAID: 'danger', DEPOSIT_PAID: 'warning',
    FULLY_PAID: 'success', REFUNDED: 'info'
  }
  return v ? (map[v] || '') : ''
}

const itemStatusType = (v?: string): any => {
  const map: Record<string, string> = {ACTIVE: 'success', RETURNED: 'danger', CANCELLED: 'info'}
  return v ? (map[v] || '') : 'success'
}

const itemStatusLabel = (v?: string) => {
  // 備用：如果後端沒有提供 statusLabel，前端提供預設值
  const map: Record<string, string> = {ACTIVE: '正常', RETURNED: '已退貨', CANCELLED: '已取消'}
  return v ? (map[v] || v) : ''
}


// --- 編輯對話框 ---

const editBasicVisible = ref(false)
const editPaymentVisible = ref(false)
const editLogisticsVisible = ref(false)
const editRefundVisible = ref(false)

// 各區塊獨立的表單數據
const basicFormData = ref({
  orderDate: '',
  deliveryMethod: '',
  orderStatus: '',
  notes: ''
})

const paymentFormData = ref({
  paymentStatus: '',
  paymentMethod: '',
  bank: '',
  accountLastFive: '',
  subtotal: 0,
  discountAmount: 0,
  discountNotes: '',
  totalAmount: 0,
  depositAmount: 0,
  depositPaidDate: '',
  balanceAmount: 0,
  balancePaidDate: '',
  paymentNotes: ''
})

const logisticsFormData = ref({
  deliveryMethod: '',
  trackingNumber: '',
  shippedDate: '',
  deliveredDate: ''
})

const refundFormData = ref({
  refundAmount: 0,
  refundDirection: 'TO_CUSTOMER',
  refundDate: '',
  refundNotes: ''
})

const basicFormRef = ref<FormInstance>()
const basicFormRules: FormRules = createOrderBasicFormRules()

const paymentFormRef = ref<FormInstance>()
const paymentOrderDate = computed(() => order.value?.orderDate)
const paymentFormRules: FormRules = createOrderPaymentFormRules({
  formData: paymentFormData,
  totalAmount: formTotalAmount,
  orderDate: paymentOrderDate
})

const logisticsFormRef = ref<FormInstance>()
const logisticsFormRules: FormRules = createOrderLogisticsFormRules({ formData: logisticsFormData })

const refundFormRef = ref<FormInstance>()
const refundFormRules: FormRules = createOrderRefundFormRules({ formData: refundFormData })

const handleEditBasic = () => {
  basicFormData.value = {
    orderDate: order.value?.orderDate || '',
    deliveryMethod: order.value?.deliveryMethod || '',
    orderStatus: order.value?.orderStatus || '',
    notes: order.value?.notes || ''
  }
  basicFormRef.value?.clearValidate()
  editBasicVisible.value = true
}

const fillCustomerDefaultBank = () => {
  const customer = customerStore.customers.find(c => c.id === order.value?.customerId)
  if (customer) {
    paymentFormData.value.bank = customer.bank || ''
    paymentFormData.value.accountLastFive = customer.accountLastFive || ''
  }
}

const handleEditPayment = () => {
  paymentFormData.value = {
    paymentStatus: order.value?.paymentStatus || '',
    paymentMethod: order.value?.paymentMethod || '',
    bank: order.value?.bank || '',
    accountLastFive: order.value?.accountLastFive || '',
    subtotal: order.value?.subtotal || 0,
    discountAmount: order.value?.discountAmount || 0,
    discountNotes: order.value?.discountNotes || '',
    totalAmount: order.value?.totalAmount || 0,
    depositAmount: order.value?.depositAmount || 0,
    depositPaidDate: order.value?.depositPaidDate || '',
    balanceAmount: order.value?.balanceAmount || 0,
    balancePaidDate: order.value?.balancePaidDate || '',
    paymentNotes: order.value?.paymentNotes || ''
  }
  paymentFormRef.value?.clearValidate()
  editPaymentVisible.value = true
}

const handleEditLogistics = () => {
  logisticsFormData.value = {
    deliveryMethod: order.value?.deliveryMethod || '',
    trackingNumber: order.value?.trackingNumber || '',
    shippedDate: order.value?.shippedDate || '',
    deliveredDate: order.value?.deliveredDate || ''
  }
  logisticsFormRef.value?.clearValidate()
  editLogisticsVisible.value = true
}

const handleEditRefund = () => {
  refundFormData.value = {
    refundAmount: order.value?.refundAmount || 0,
    refundDirection: order.value?.refundDirection || 'TO_CUSTOMER',
    refundDate: order.value?.refundDate || new Date().toISOString().split('T')[0]!,
    refundNotes: order.value?.refundNotes || ''
  }
  refundFormRef.value?.clearValidate()
  editRefundVisible.value = true
}

watch(() => basicFormData.value.deliveryMethod, (method) => {
  if ((method === 'PERSONAL' || method === 'PICKUP') && basicFormData.value.orderStatus === 'SHIPPED') {
    basicFormData.value.orderStatus = 'CONFIRMED'
  }
})


// 基本資訊保存
const handleSaveBasic = async () => {
  try {
    await basicFormRef.value?.validate()
  } catch {
    return
  }
  if (basicFormData.value.orderStatus === 'CANCELLED' && order.value?.orderStatus !== 'CANCELLED') {
    editBasicVisible.value = false
    const statuses: Record<number, string> = {}
    activeItems.value.forEach(item => { if (item.snakeId) statuses[item.snakeId] = 'IN_STOCK' })
    cancelSnakeStatuses.value = statuses
    cancelOrderVisible.value = true
    return
  }
  loading.value = true
  try {
    const res = await orderApi.updateBasicInfo(orderId, basicFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editBasicVisible.value = false
      order.value = res.data
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

const cancelOrderVisible = ref(false)
const cancelSnakeStatuses = ref<Record<number, string>>({})
const activeItems = computed(() => (order.value?.items ?? []).filter(item => item.status === 'ACTIVE'))

const handleConfirmCancel = async () => {
  loading.value = true
  try {
    const res = await orderApi.cancelOrder(orderId, cancelSnakeStatuses.value)
    if (res.code === 200) {
      ElMessage.success('訂單已取消，蛇隻狀態已更新')
      cancelOrderVisible.value = false
      if (order.value) {
        order.value.orderStatus = 'CANCELLED'
        order.value.orderStatusLabel = '已取消'
        order.value.items?.forEach(item => {
          if (item.status === 'ACTIVE') {
            item.status = 'CANCELLED'
            item.statusLabel = '已取消'
          }
        })
        order.value.discountAmount = 0
        order.value.depositAmount = 0
      }
    } else {
      ElMessage.error(res.message || '取消失敗')
    }
  } catch (error: any) {
    ElMessage.error('取消失敗')
  } finally {
    loading.value = false
  }
}

// 付款資訊保存
const handleSavePayment = async () => {
  try {
    await paymentFormRef.value?.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }
  loading.value = true
  try {
    const res = await orderApi.updatePaymentInfo(orderId, {
      ...paymentFormData.value,
      subtotal: computedSubtotal.value,
      totalAmount: formTotalAmount.value,
      balanceAmount: formBalanceAmount.value
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editPaymentVisible.value = false
      order.value = res.data
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

// 物流資訊保存
const handleSaveLogistics = async () => {
  try {
    await logisticsFormRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await orderApi.updateLogisticsInfo(orderId, logisticsFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editLogisticsVisible.value = false
      order.value = res.data
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

// 退款資訊保存
const handleSaveRefund = async () => {
  try {
    await refundFormRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await orderApi.updateRefundInfo(orderId, refundFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editRefundVisible.value = false
      order.value = res.data
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

// --- 訂單品項 ---

const itemDialogVisible = ref(false)
const itemFormRef = ref<FormInstance>()

const itemFormRules: FormRules = {
  ...createOrderEditItemFormRules(),
  snakeId: [{required: true, message: '請選擇代號', trigger: 'change'}]
}

const defaultItemForm = (): OrderItemData => ({
  snakeId: null,
  originalPrice: 0,
  discountAmount: 0,
  discountNotes: '',
  actualPrice: 0
})

const itemFormData = ref<OrderItemData>(defaultItemForm())

const handleAddItem = async () => {
  itemFormData.value = defaultItemForm()
  snakeStore.invalidate()
  await snakeStore.loadAll()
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
      snakeStore.invalidate()
      if (order.value && res.data) {
        order.value.items = [...(order.value.items ?? []), res.data]
      }
    } else {
      ElMessage.error(res.message || '新增失敗')
    }
  } catch (error: any) {
    ElMessage.error('新增失敗')
  } finally {
    loading.value = false
  }
}

const returnDialogVisible = ref(false)
const returnTargetItem = ref<OrderItemData | null>(null)
const returnFormData = ref({returnReason: '', returnNotes: ''})
const returnFormRef = ref<FormInstance>()
const returnFormRules: FormRules = createOrderReturnFormRules()

const handleReturnItem = (row: OrderItemData) => {
  returnTargetItem.value = row
  returnFormData.value = {returnReason: '', returnNotes: ''}
  returnFormRef.value?.clearValidate()
  returnDialogVisible.value = true
}

const RETURN_REASON_LABELS: Record<string, string> = {
  DEAD: '死亡', SICK: '生病', OTHER: '其他'
}

const handleSaveReturn = async () => {
  try {
    await returnFormRef.value?.validate()
  } catch {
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
      returnDialogVisible.value = false
      const refundPrice = returnTargetItem.value?.actualPrice
      snakeStore.invalidate()
      // Local mutation: update item status
      if (order.value) {
        const item = order.value.items?.find(i => i.id === returnTargetItem.value!.id)
        if (item) {
          item.status = 'RETURNED'
          item.statusLabel = '已退貨'
          item.returnReasonLabel = RETURN_REASON_LABELS[returnFormData.value.returnReason] || returnFormData.value.returnReason
          item.returnNotes = returnFormData.value.returnNotes || ''
        }
        // If this was the last active item, order becomes CANCELLED
        if (activeItems.value.length === 0) {
          order.value.orderStatus = 'CANCELLED'
          order.value.orderStatusLabel = '已取消'
        }
      }
      refundFormData.value = { refundAmount: refundPrice ?? 0, refundDirection: 'TO_CUSTOMER', refundDate: new Date().toISOString().split('T')[0]!, refundNotes: '' }
      editRefundVisible.value = true
    } else {
      ElMessage.error(res.message || '退貨失敗')
    }
  } catch (error: any) {
    ElMessage.error('退貨失敗')
  } finally {
    loading.value = false
  }
}

// --- 編輯品項 ---

const editItemDialogVisible = ref(false)
const editItemTargetId = ref<number | null>(null)
const editItemFormData = ref({originalPrice: 0, discountAmount: 0, discountNotes: '', actualPrice: 0})
const editItemFormRef = ref<FormInstance>()
const editItemFormRules: FormRules = createOrderEditItemFormRules()

watch(
    [() => itemFormData.value.originalPrice, () => itemFormData.value.discountAmount],
    () => {
      const orig = Number(itemFormData.value.originalPrice ?? 0)
      const disc = Number(itemFormData.value.discountAmount ?? 0)
      itemFormData.value.actualPrice = Math.max(0, orig - disc)
    }
)

watch(
    [() => editItemFormData.value.originalPrice, () => editItemFormData.value.discountAmount],
    () => {
      const orig = Number(editItemFormData.value.originalPrice ?? 0)
      const disc = Number(editItemFormData.value.discountAmount ?? 0)
      editItemFormData.value.actualPrice = Math.max(0, orig - disc)
    }
)

const handleEditItem = (row: OrderItemData) => {
  editItemTargetId.value = row.id!
  editItemFormData.value = {
    originalPrice: row.originalPrice,
    discountAmount: row.discountAmount ?? 0,
    discountNotes: row.discountNotes ?? '',
    actualPrice: row.actualPrice
  }
  editItemFormRef.value?.clearValidate()
  editItemDialogVisible.value = true
}

const handleSaveEditItem = async () => {
  if (!editItemTargetId.value) return
  try {
    await editItemFormRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await orderApi.updateOrderItem(orderId, editItemTargetId.value, editItemFormData.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editItemDialogVisible.value = false
      if (order.value?.items) {
        const item = order.value.items.find(i => i.id === editItemTargetId.value)
        if (item) {
          item.originalPrice = editItemFormData.value.originalPrice
          item.discountAmount = editItemFormData.value.discountAmount
          item.discountNotes = editItemFormData.value.discountNotes
          item.actualPrice = editItemFormData.value.actualPrice
        }
      }
    } else {
      ElMessage.error(res.message || '更新失敗')
    }
  } catch (error: any) {
    ElMessage.error('更新失敗')
  } finally {
    loading.value = false
  }
}

const handleDeleteItem = async (row: OrderItemData) => {
  try {
    await ElMessageBox.confirm('確定要刪除此品項嗎？刪除後訂單金額將自動重新計算。', '警告', {type: 'warning'})
    loading.value = true
    const res = await orderApi.deleteOrderItem(orderId, row.id!)
    if (res.code === 200) {
      ElMessage.success('刪除成功')
      snakeStore.invalidate()
      if (order.value?.items) {
        order.value.items = order.value.items.filter(i => i.id !== row.id)
      }
    } else {
      ElMessage.error(res.message || '刪除失敗')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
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

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-buttons .el-button {
  margin: 0;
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
