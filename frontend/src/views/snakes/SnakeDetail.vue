<template>
  <div class="snake-detail-page">
    <!-- 基本資料卡片 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>基本資料</span>
          <div style="display:flex; gap:8px">
            <el-button
              v-if="snakeData.status === '在庫'"
              type="warning"
              size="small"
              @click="handleCreateOrder"
            >建立訂單</el-button>
            <el-button type="primary" size="small" @click="handleEditBasic">編輯</el-button>
          </div>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="蛇代號">{{ snakeData.code }}</el-descriptions-item>
        <el-descriptions-item label="性別">
          <el-tag :type="snakeData.gender === '公' ? 'primary' : 'danger'">
            {{ snakeData.gender }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="品種">{{ snakeData.species }}</el-descriptions-item>
        <el-descriptions-item label="品系">{{ displayLineage }}</el-descriptions-item>
        <el-descriptions-item label="父代號">{{ snakeData.fatherCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="母代號">{{ snakeData.motherCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ snakeData.birthDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出生年">{{ snakeData.birthYear }}</el-descriptions-item>
        <el-descriptions-item label="階段">
          <el-tag :type="getStageType(snakeData.stage)" size="small">{{ snakeData.stage }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="目前狀態">
          <el-tag :type="getStatusType(snakeData.status)">
            {{ snakeData.statusLabel || snakeData.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="來源">
          <el-tag :type="getSourceType(snakeData.source)" size="small">{{ snakeData.source }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="預計用途">{{ snakeData.intendedUse || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入手成本">NT$ {{ snakeData.cost?.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="售出價格">
          <span v-if="snakeData.salePrice">NT$ {{ snakeData.salePrice?.toLocaleString() }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="到場日期">{{ snakeData.arrivalDate }}</el-descriptions-item>
        <el-descriptions-item label="離場日期">{{ snakeData.departureDate || '未離場' }}</el-descriptions-item>
        <el-descriptions-item label="上次進食日期">{{ snakeData.lastFedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下次餵食日期">{{ snakeData.nextFeedDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="餵食週期">{{ snakeFeedInfo.feedIntervalDays ? snakeFeedInfo.feedIntervalDays + '天' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="耗材更新日期">{{ snakeData.lastSupplyDate || '-' }}</el-descriptions-item>
        <!-- 工作室佔整列，讓下方的「備註／獸醫備註」維持同一列 -->
        <el-descriptions-item label="工作室" :span="2">{{ snakeData.studioName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="備註">{{ snakeData.notes || '無' }}</el-descriptions-item>
        <el-descriptions-item label="獸醫備註">{{ snakeData.vetNotes || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 餵食記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>餵食記錄（最近10筆）</span>
          <div style="display:flex; gap:8px">
            <el-button type="primary" size="small" @click="goToFeeding">前往餵食紀錄</el-button>
            <el-button type="primary" size="small" @click="handleAddFeeding">新增記錄</el-button>
          </div>
        </div>
      </template>
      <el-table :data="feedingData" stripe v-loading="feedingLoading">
        <el-table-column prop="fedDate" label="餵食日期" width="120"/>
        <el-table-column label="食物類型" width="120">
          <template #default="{ row }">
            {{ row.foodType || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="數量" width="80" align="center">
          <template #default="{ row }">
            {{ row.quantity || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="result" label="結果" width="120">
          <template #default="{ row }">
            <el-tag :type="getResultType(row.result)">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 交配紀錄（僅母蛇顯示） -->
    <el-card v-if="snakeData.gender === '母'" class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>交配記錄</span>
          <el-button type="primary" size="small" @click="handleAddBreeding">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="breedingData" stripe v-loading="breedingLoading">
        <el-table-column prop="maleSnakeCode" label="公蛇" width="130">
          <template #default="{ row }">
            <el-link v-if="row.maleSnakeCode" type="primary" @click="router.push(`/snakes/detail/${row.maleSnakeCode}`)">
              {{ row.maleSnakeCode }}
            </el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="breedingStartDate" label="交配開始日期" width="130">
          <template #default="{ row }">{{ row.breedingStartDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="breedingEndDate" label="交配結束日期" width="130">
          <template #default="{ row }">{{ row.breedingEndDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="eggLayingDate" label="產卵日期" width="120">
          <template #default="{ row }">{{ row.eggLayingDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="hatchingDate" label="孵化日期" width="120">
          <template #default="{ row }">{{ row.hatchingDate || '-' }}</template>
        </el-table-column>
        <el-table-column prop="eggCount" label="生蛋數" width="80" align="center">
          <template #default="{ row }">{{ row.eggCount ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="survivalCount" label="成功存活數" width="100" align="center">
          <template #default="{ row }">{{ row.survivalCount ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="notes" label="備註" min-width="120">
          <template #default="{ row }">{{ row.notes || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditBreeding(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteBreeding(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!breedingLoading && breedingData.length === 0" description="尚無交配記錄" :image-size="60"/>
    </el-card>

    <!-- 體重記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>體重記錄</span>
          <el-button type="primary" size="small" @click="handleAddMeasurement">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="measurementData" stripe v-loading="measurementLoading">
        <el-table-column prop="weighedDate" label="記錄日期" width="120"/>
        <el-table-column prop="weightG" label="體重(g)" width="100">
          <template #default="{ row }">
            {{ row.weightG || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditMeasurement(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteMeasurement(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 蛻皮記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>蛻皮記錄</span>
          <el-button type="primary" size="small" @click="handleAddShedding">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="sheddingData" stripe v-loading="sheddingLoading">
        <el-table-column prop="shedDate" label="蛻皮日期" width="120"/>
        <el-table-column prop="bluePhaseStartDate" label="霧白開始日期" width="120">
          <template #default="{ row }">{{ row.bluePhaseStartDate || '-' }}</template>
        </el-table-column>
        <el-table-column label="蛻皮狀態" width="120">
          <template #default="{ row }">
            <el-tag :type="getSheddingStatusType(row.status)">
              {{ sheddingStatusLabel[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="備註">
          <template #default="{ row }">
            {{ row.notes || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditShedding(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteShedding(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 健康記錄 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>健康記錄</span>
          <el-button type="primary" size="small" @click="handleAddHealth">新增記錄</el-button>
        </div>
      </template>
      <el-table :data="healthData" stripe v-loading="healthLoading">
        <el-table-column prop="recordDate" label="記錄日期" width="120"/>
        <el-table-column label="類型" width="110">
          <template #default="{ row }">
            <el-tag :type="getHealthType(row.type)">
              {{ healthTypeLabel[row.type] || row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述">
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="treatment" label="處理方式">
          <template #default="{ row }">
            {{ row.treatment || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="有無就醫" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.hasVetVisit ? 'success' : 'info'" size="small">
              {{ row.hasVetVisit ? '有' : '無' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="vetNotes" label="獸醫建議">
          <template #default="{ row }">
            {{ row.vetNotes || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="狀態" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'RESOLVED' ? 'success' : 'warning'" size="small">
              {{ row.status === 'RESOLVED' ? '已解決' : '處理中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditHealth(row)">編輯</el-button>
            <el-button size="small" type="danger" @click="handleDeleteHealth(row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 體重記錄對話框 -->
    <el-dialog
        v-model="measurementDialogVisible"
        :title="measurementDialogTitle"
        width="500px"
    >
      <el-form ref="measurementFormRef" :model="measurementForm" :rules="measurementFormRules" label-width="100px">
        <el-form-item label="記錄日期" prop="weighedDate">
          <el-date-picker
              v-model="measurementForm.weighedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="體重(g)" prop="weightG" required>
          <el-input v-model="measurementForm.weightG" type="number"/>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="measurementForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="measurementDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMeasurement">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 蛻皮記錄對話框 -->
    <el-dialog
        v-model="sheddingDialogVisible"
        :title="sheddingDialogTitle"
        width="500px"
    >
      <el-form ref="sheddingFormRef" :model="sheddingForm" :rules="sheddingFormRules" label-width="100px">
        <el-form-item label="蛻皮日期" prop="shedDate">
          <el-date-picker
              v-model="sheddingForm.shedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="霧白開始日期" prop="bluePhaseStartDate">
          <el-date-picker
              v-model="sheddingForm.bluePhaseStartDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="蛻皮狀態">
          <el-select v-model="sheddingForm.status" placeholder="請選擇狀態" style="width: 100%">
            <el-option label="完整" value="COMPLETE"/>
            <el-option label="不完整" value="PARTIAL"/>
            <el-option label="人工輔助" value="ASSISTED"/>
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="sheddingForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sheddingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveShedding">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 健康記錄對話框 -->
    <el-dialog
        v-model="healthDialogVisible"
        :title="healthDialogTitle"
        width="600px"
    >
      <el-form ref="healthFormRef" :model="healthForm" :rules="healthFormRules" label-width="100px">
        <el-form-item label="記錄日期" prop="recordDate">
          <el-date-picker
              v-model="healthForm.recordDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="類型" prop="type">
          <el-select v-model="healthForm.type" placeholder="請選擇類型" style="width: 100%">
            <el-option label="健康檢查" value="CHECKUP"/>
            <el-option label="疾病" value="ILLNESS"/>
            <el-option label="受傷" value="INJURY"/>
            <el-option label="寄生蟲" value="PARASITE"/>
            <el-option label="其他" value="OTHER"/>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="healthForm.description" type="textarea" :rows="3"/>
        </el-form-item>
        <el-form-item label="處理方式">
          <el-input v-model="healthForm.treatment" type="textarea" :rows="3"/>
        </el-form-item>
        <el-form-item label="有無就醫">
          <el-radio-group v-model="healthForm.hasVetVisit">
            <el-radio :label="true">有</el-radio>
            <el-radio :label="false">無</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="healthForm.hasVetVisit">
          <el-form-item label="看診日期" prop="consultationDate" required>
            <el-date-picker
              v-model="healthForm.consultationDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="選擇看診日期"
              style="width: 100%;"
            />
          </el-form-item>
          <el-form-item label="看診金額" prop="consultationCost" required>
            <el-input-number
              v-model="healthForm.consultationCost"
              :step="100"
              placeholder="輸入看診費用"
              style="width: 100%;"
            />
          </el-form-item>
          <el-form-item label="費用說明">
            <el-input
              v-model="healthForm.consultationNotes"
              placeholder="例如：診察費、藥費、檢查費等"
              type="textarea"
              :rows="2"
            />
          </el-form-item>
          <el-form-item label="獸醫建議">
            <el-input v-model="healthForm.vetNotes" type="textarea" :rows="3" placeholder="請填寫獸醫建議"/>
          </el-form-item>
        </template>

        <el-form-item label="狀態">
          <el-select v-model="healthForm.status" style="width: 100%">
            <el-option label="處理中" value="ONGOING"/>
            <el-option label="已解決" value="RESOLVED"/>
          </el-select>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="healthForm.notes" type="textarea" :rows="2"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="healthDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveHealth">儲存</el-button>
      </template>
    </el-dialog>
    <!-- 餵食記錄對話框 -->
    <el-dialog v-model="feedDialogVisible" title="新增餵食記錄" width="580px" :close-on-click-modal="false">
      <el-form ref="feedFormRef" :model="feedForm" :rules="feedFormRules" label-width="100px">
        <el-form-item label="餵食日期" prop="fedDate">
          <el-date-picker
              v-model="feedForm.fedDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="autoFillNextFeedDate"
          />
        </el-form-item>
        <el-form-item label="結果">
          <el-radio-group v-model="feedForm.result">
            <el-radio value="ATE">接受</el-radio>
            <el-radio value="REFUSED">拒食</el-radio>
            <el-radio value="SKIPPED_SHEDDING">脫皮跳過</el-radio>
            <el-radio value="SKIPPED_BREEDING">繁殖跳過</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="飼料" v-if="feedForm.result === 'ATE'">
          <div style="width: 100%">
            <div v-for="(item, index) in feedForm.foodItems" :key="index" style="margin-bottom: 8px">
              <el-row :gutter="8" align="middle">
                <el-col :span="14">
                  <el-form-item :prop="`foodItems.${index}.feederProductId`" :rules="foodItemFeederProductIdRules" :show-message="false" label-width="0" style="margin-bottom: 0">
                    <el-select v-model="item.feederProductId" placeholder="選擇飼料" style="width: 100%">
                      <el-option
                          v-for="p in feederProducts"
                          :key="p.id"
                          :label="p.name"
                          :value="p.id"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item :prop="`foodItems.${index}.quantity`" :rules="foodItemQuantityRules" :show-message="false" label-width="0" style="margin-bottom: 0">
                    <el-input-number v-model="item.quantity" :precision="0" style="width: 100%"/>
                  </el-form-item>
                </el-col>
                <el-col :span="4">
                  <el-button class="default-cursor-when-disabled" type="danger" size="small" @click="removeFeedItem(index)" :disabled="feedForm.foodItems.length === 1">刪除</el-button>
                </el-col>
              </el-row>
            </div>
            <!-- 純粹用來顯示整體錯誤訊息，刻意不包住上面的欄位，避免 Element Plus 的
                 .el-form-item.is-error 樣式往下波及所有巢狀 input（不分是哪一列出錯都會標紅）。
                 margin-bottom 需明確指定，否則會被 .el-form-item .el-form-item{margin-bottom:0}
                 這條巢狀規則蓋掉，導致絕對定位的錯誤文字跟下方的「＋新增飼料」按鈕重疊 -->
            <el-form-item prop="foodItems" label-width="0" style="margin-bottom: 18px"/>
            <el-button type="primary" plain size="small" @click="addFeedItem" style="width: 100%">＋ 新增飼料</el-button>
          </div>
        </el-form-item>
        <el-form-item label="餵食週期" prop="feedIntervalDays">
          <div style="display:flex; gap:8px; width:100%; align-items:center">
            <el-input-number
                v-model="feedForm.feedIntervalDays"
                :precision="0"
                :value-on-clear="null"
                placeholder="尚未設定"
                style="flex:1"
                @change="handleFeedIntervalChange"
            />
            <span>天</span>
            <el-button
                class="default-cursor-when-disabled"
                type="primary"
                plain
                size="small"
                :disabled="feedForm.feedIntervalDays === feedForm.defaultFeedIntervalDays"
                @click="resetToDefaultInterval"
            >回到品種預設</el-button>
          </div>
        </el-form-item>
        <el-form-item label="下次餵食" prop="nextFeedDate">
          <el-date-picker
              v-model="feedForm.nextFeedDate"
              type="date"
              placeholder="選擇下次餵食日"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="feedForm.notes" type="textarea" :rows="2" placeholder="選填"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="feedSubmitting" @click="handleFeedSubmit">儲存</el-button>
      </template>
    </el-dialog>

    <!-- 交配記錄對話框 -->
    <el-dialog
        v-model="breedingDialogVisible"
        :title="breedingDialogTitle"
        width="500px"
    >
      <el-form ref="breedingFormRef" :model="breedingForm" :rules="breedingFormRules" label-width="110px">
        <el-form-item label="公蛇代號" prop="maleSnakeId">
          <el-select
              v-model="breedingForm.maleSnakeId"
              placeholder="請選擇公蛇"
              style="width: 100%"
              filterable
          >
            <el-option
                v-for="snake in maleSnakeOptions"
                :key="snake.id"
                :label="snake.label"
                :value="snake.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="交配開始日期" prop="breedingStartDate">
          <el-date-picker
              v-model="breedingForm.breedingStartDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="revalidateBreedingFields(['breedingEndDate', 'eggLayingDate', 'hatchingDate'])"
          />
        </el-form-item>
        <el-form-item label="交配結束日期" prop="breedingEndDate">
          <el-date-picker
              v-model="breedingForm.breedingEndDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
              @change="revalidateBreedingFields(['eggLayingDate'])"
          />
        </el-form-item>
        <el-form-item label="產卵日期" prop="eggLayingDate">
          <el-date-picker
              v-model="breedingForm.eggLayingDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
              @change="revalidateBreedingFields(['hatchingDate'])"
          />
        </el-form-item>
        <el-form-item label="孵化日期" prop="hatchingDate">
          <el-date-picker
              v-model="breedingForm.hatchingDate"
              type="date"
              placeholder="選擇日期（選填）"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              clearable
          />
        </el-form-item>
        <el-form-item label="生蛋數" prop="eggCount">
          <el-input v-model="breedingForm.eggCount" type="number" placeholder="選填" @change="revalidateBreedingFields(['survivalCount'])"/>
        </el-form-item>
        <el-form-item label="成功存活數" prop="survivalCount">
          <el-input v-model="breedingForm.survivalCount" type="number" placeholder="選填"/>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="breedingForm.notes" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="breedingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveBreeding">儲存</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { todayLocal, addDays } from '@/utils/dateUtils'
import {ref, onMounted, computed, watch, nextTick} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {feedingApi, type FeedingRecordItem, type FeederProduct} from '@/api/feedingApi'
import {snakeApi} from '@/api/snakeApi'
import {useSnakeStore} from '@/stores/snakeStore'
import {snakeOptionLabel} from '@/utils/snakeUtils'
import {breedingApi, type BreedingRecord} from '@/api/breedingApi'
import {
  weightRecordApi, sheddingRecordApi, healthRecordApi,
  type WeightRecordItem, type SheddingRecordItem, type HealthRecordItem
} from '@/api/recordApi'
import { expenseApi } from '@/api/expenseApi'
import { createHealthRecordFormRules } from '@/validators/healthRecordRules'
import { createWeightRecordFormRules } from '@/validators/weightRecordRules'
import { createSheddingRecordFormRules } from '@/validators/sheddingRecordRules'
import { createFeedingRecordFormRules, foodItemFeederProductIdRules, foodItemQuantityRules, isValidFeedInterval } from '@/validators/feedingRecordRules'
import { createBreedingRecordFormRules } from '@/validators/breedingRecordRules'

const route = useRoute()
const router = useRouter()
const snakeStore = useSnakeStore()

// 蛇隻基本資料
const snakeId = ref<number>(0)
const snakeData = ref({
  code: '',
  species: '',
  morphEn: '',
  morphZh: '',
  gender: '',
  birthDate: '',
  birthYear: '',
  stage: '',
  status: '',
  statusLabel: '',
  source: '',
  arrivalDate: '',
  departureDate: '',
  cost: 0,
  salePrice: 0,
  intendedUse: '',
  fatherCode: '',
  motherCode: '',
  studioName: '',
  lastFedDate: '',
  nextFeedDate: '',
  lastSupplyDate: '',
  vetNotes: '',
  notes: ''
})

// 計算顯示的品系：優先英文，沒有的話顯示中文
const displayLineage = computed(() => {
  return snakeData.value.morphEn || snakeData.value.morphZh || '-'
})

// 顯示標籤對應
const sheddingStatusLabel: Record<string, string> = {
  COMPLETE: '完整',
  PARTIAL: '不完整',
  ASSISTED: '人工輔助'
}
const healthTypeLabel: Record<string, string> = {
  CHECKUP: '健康檢查',
  ILLNESS: '疾病',
  INJURY: '受傷',
  PARASITE: '寄生蟲',
  OTHER: '其他'
}

// 各記錄資料
const breedingData = ref<BreedingRecord[]>([])
const breedingLoading = ref(false)
const measurementData = ref<WeightRecordItem[]>([])
const measurementLoading = ref(false)
const sheddingData = ref<SheddingRecordItem[]>([])
const sheddingLoading = ref(false)
const healthData = ref<HealthRecordItem[]>([])
const healthLoading = ref(false)
const feedingData = ref<FeedingRecordItem[]>([])
const feedingLoading = ref(false)
const feederProducts = ref<FeederProduct[]>([])
const feedDialogVisible = ref(false)
const feedSubmitting = ref(false)
const feedFormRef = ref<FormInstance>()
const feedForm = ref({
  fedDate: '',
  result: 'ATE',
  nextFeedDate: '',
  notes: '',
  feedIntervalDays: null as number | null,          // 視窗中目前的週期（可修改）
  originalFeedIntervalDays: null as number | null,  // 開啟視窗時的生效週期，清空欄位時還原用
  defaultFeedIntervalDays: null as number | null,   // 品種預設週期
  resetFeedInterval: false,                         // 是否按了「回到品種預設」
  foodItems: [{ feederProductId: 0, quantity: 1 }] as Array<{ feederProductId: number; quantity: number }>
})

// 這隻蛇的餵食週期與上次飼料（從 getSnakeByCode 取得，不依賴 snakeStore 是否已載入）
const snakeFeedInfo = ref({
  feedIntervalDays: null as number | null,
  defaultFeedIntervalDays: null as number | null,
  lastFedFeederProductId: null as number | null,
})
const feedFormRules: FormRules = createFeedingRecordFormRules({ formData: feedForm })

// 對話框相關
const measurementDialogVisible = ref(false)
const measurementDialogTitle = ref('新增體重記錄')
const measurementFormRef = ref<FormInstance>()
const measurementForm = ref({
  id: 0,
  weighedDate: '',
  weightG: 0,
  notes: ''
})
const measurementFormRules: FormRules = createWeightRecordFormRules()

const sheddingDialogVisible = ref(false)
const sheddingDialogTitle = ref('新增蛻皮記錄')
const sheddingFormRef = ref<FormInstance>()
const sheddingForm = ref({
  id: 0,
  shedDate: '',
  bluePhaseStartDate: '' as string | null,
  status: 'COMPLETE' as 'COMPLETE' | 'PARTIAL' | 'ASSISTED',
  notes: ''
})
const sheddingFormRules: FormRules = createSheddingRecordFormRules({ formData: sheddingForm })

const breedingDialogVisible = ref(false)
const breedingDialogTitle = ref('新增交配記錄')
const breedingFormRef = ref<FormInstance>()
const maleSnakeOptions = ref<{ id: number; code: string; label: string }[]>([])
const breedingForm = ref({
  id: 0,
  maleSnakeId: null as number | null,
  breedingStartDate: '' as string | null,
  breedingEndDate: '' as string | null,
  eggLayingDate: '' as string | null,
  hatchingDate: '' as string | null,
  eggCount: null as number | null,
  survivalCount: null as number | null,
  notes: ''
})
const breedingFormRules: FormRules = createBreedingRecordFormRules({ formData: breedingForm })
const revalidateBreedingFields = (fields: string[]) => {
  breedingFormRef.value?.validateField(fields, () => {})
}

const healthDialogVisible = ref(false)
const healthDialogTitle = ref('新增健康記錄')
const healthFormRef = ref<FormInstance>()
const healthForm = ref({
  id: 0,
  recordDate: '',
  type: 'CHECKUP' as 'ILLNESS' | 'INJURY' | 'PARASITE' | 'CHECKUP' | 'OTHER',
  description: '',
  treatment: '',
  hasVetVisit: false,
  consultationDate: '',
  consultationCost: 0,
  consultationNotes: '',
  vetNotes: '',
  status: 'ONGOING' as 'ONGOING' | 'RESOLVED',
  notes: ''
})
const healthFormRules: FormRules = createHealthRecordFormRules({ formData: healthForm })

// 載入蛇隻資料
const loadSnakeData = async () => {
  const snakeCode = route.params.code as string
  try {
    const response = await snakeApi.getSnakeByCode(snakeCode)
    if (response.code === 200) {
      const s = response.data
      snakeData.value = {
        code: s.code,
        species: s.speciesName || '',
        morphEn: s.morphEn || '',
        morphZh: s.morphZh || '',
        gender: s.gender === 'M' ? '公' : '母',
        birthDate: s.birthDate || '',
        birthYear: s.birthYear || '',
        stage: ({
          JUVENILE: '幼體',
          SUB_ADULT: '亞成',
          ADULT: '成體',
          BREEDER: '繁殖'
        })[s.growthStage || ''] || s.growthStage || '',
        status: ({IN_STOCK: '在庫', DEAD: '死亡', SICK: '生病', SOLD: '售出'})[s.status || ''] || s.status || '',
        statusLabel: s.statusLabel || '',
        source: ({SELF_BRED: '自繁', VENDOR: '廠商', EXCHANGE: '交換'})[s.source || ''] || s.source || '',
        arrivalDate: s.arrivalDate || '',
        departureDate: s.departureDate || '',
        cost: s.acquisitionCost || 0,
        salePrice: s.salePrice || 0,
        intendedUse: s.intendedUse || '',
        fatherCode: s.fatherCode || '',
        motherCode: s.motherCode || '',
        studioName: s.studioName || '',
        lastFedDate: s.lastFedDate || '',
        nextFeedDate: s.nextFeedDate || '',
        lastSupplyDate: s.lastSupplyDate || '',
        vetNotes: s.vetNotes || '',
        notes: s.notes || ''
      }
      snakeFeedInfo.value = {
        feedIntervalDays: s.feedIntervalDays ?? null,
        defaultFeedIntervalDays: s.defaultFeedIntervalDays ?? null,
        lastFedFeederProductId: s.lastFedFeederProductId ?? null,
      }
      if (s.id) {
        snakeId.value = s.id
        const tasks = [
          loadFeedingRecords(s.id),
          loadMeasurements(s.id),
          loadSheddingRecords(s.id),
          loadHealthRecords(s.id)
        ]
        if (s.gender === 'F') tasks.push(loadBreedingRecords(s.id))
        await Promise.all(tasks)
      }
    } else {
      ElMessage.error('載入蛇隻資料失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入蛇隻資料失敗', error)
    ElMessage.error('載入蛇隻資料失敗')
  }
}

// 載入交配記錄
const loadBreedingRecords = async (id: number) => {
  try {
    breedingLoading.value = true
    const response = await breedingApi.getByFemaleSnakeId(id)
    if (response.code === 200) {
      breedingData.value = response.data
    } else {
      ElMessage.error('載入交配記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入交配記錄失敗', error)
  } finally {
    breedingLoading.value = false
  }
}

// 載入餵食記錄
const loadFeedingRecords = async (id: number) => {
  try {
    feedingLoading.value = true
    const response = await feedingApi.getRecentFeedingRecords(id, 10)
    if (response.code === 200) {
      feedingData.value = response.data
    } else {
      ElMessage.error('載入餵食記錄失敗：' + response.message)
      feedingData.value = []
    }
  } catch (error) {
    console.error('載入餵食記錄失敗', error)
    feedingData.value = []
  } finally {
    feedingLoading.value = false
  }
}

// 載入體重記錄
const loadMeasurements = async (id: number) => {
  try {
    measurementLoading.value = true
    const response = await weightRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      measurementData.value = response.data
    } else {
      ElMessage.error('載入體重記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入體重記錄失敗', error)
  } finally {
    measurementLoading.value = false
  }
}

// 載入蛻皮記錄
const loadSheddingRecords = async (id: number) => {
  try {
    sheddingLoading.value = true
    const response = await sheddingRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      sheddingData.value = response.data
    } else {
      ElMessage.error('載入蛻皮記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入蛻皮記錄失敗', error)
  } finally {
    sheddingLoading.value = false
  }
}

// 載入健康記錄
const loadHealthRecords = async (id: number) => {
  try {
    healthLoading.value = true
    const response = await healthRecordApi.getBySnakeId(id)
    if (response.code === 200) {
      healthData.value = response.data
    } else {
      ElMessage.error('載入健康記錄失敗：' + response.message)
    }
  } catch (error) {
    console.error('載入健康記錄失敗', error)
  } finally {
    healthLoading.value = false
  }
}


// 餵食記錄操作
const computeNextFeedDate = (fromDate: string, intervalDays: number | null): string => {
  if (!intervalDays) return ''
  return addDays(fromDate, intervalDays)
}

const autoFillNextFeedDate = () => {
  // 拒食不自動預設下次餵食日期，next_feed_date 維持原值，讓蛇隻自然落回「餵食情況」區塊
  if (feedForm.value.result === 'REFUSED') return
  if (feedForm.value.fedDate && feedForm.value.feedIntervalDays) {
    feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
  }
}

// 週期修改後：取消「回到品種預設」狀態；數值正確才重算下次餵食日期（錯誤由表單驗證提示）
const handleFeedIntervalChange = () => {
  feedForm.value.resetFeedInterval = false
  if (isValidFeedInterval(feedForm.value.feedIntervalDays)) autoFillNextFeedDate()
}

// 週期值一變就重新驗證：數字輸入框清空時不會觸發 change 事件，離開欄位時的驗證又早於值更新，
// 只靠表單內建觸發會留下過時的錯誤訊息
watch(() => feedForm.value.feedIntervalDays, () => {
  if (feedDialogVisible.value) nextTick(() => feedFormRef.value?.validateField('feedIntervalDays'))
})

// 回到品種預設：欄位顯示品種預設週期並重算下次餵食日期，存檔時清除自訂週期
const resetToDefaultInterval = () => {
  feedForm.value.feedIntervalDays = feedForm.value.defaultFeedIntervalDays
  feedForm.value.resetFeedInterval = true
  autoFillNextFeedDate()
}

// 開啟視窗時的預設飼料（上次吃的品項），切回「接受」時沿用
const feedDefaultProductId = ref(0)

const handleAddFeeding = async () => {
  if (feederProducts.value.length === 0) {
    const res = await feedingApi.getFeederProducts()
    if (res.data) feederProducts.value = res.data
  }
  const today = todayLocal()
  const info = snakeFeedInfo.value
  const intervalDays = info.feedIntervalDays
  const defaultProductId = info.lastFedFeederProductId ?? feederProducts.value[0]?.id ?? 0
  feedDefaultProductId.value = defaultProductId
  feedForm.value = {
    fedDate: today,
    result: 'ATE',
    nextFeedDate: computeNextFeedDate(today, intervalDays),
    notes: '',
    feedIntervalDays: intervalDays,
    originalFeedIntervalDays: intervalDays,
    defaultFeedIntervalDays: info.defaultFeedIntervalDays,
    resetFeedInterval: false,
    foodItems: [{ feederProductId: defaultProductId, quantity: 1 }]
  }
  feedFormRef.value?.clearValidate()
  feedDialogVisible.value = true
}

watch(() => feedForm.value.result, (newResult) => {
  if (newResult !== 'ATE') {
    feedForm.value.foodItems = []
    if (newResult === 'REFUSED') {
      // 拒食：不自動預設下次餵食日期，next_feed_date 維持原值不送出更新
      feedForm.value.nextFeedDate = ''
    } else if (feedForm.value.feedIntervalDays && feedForm.value.fedDate) {
      // 脫皮跳過、繁殖跳過屬於計畫性跳過，自動設定下次餵食日期為餵食日期加上間隔天數
      feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
    }
  } else {
    if (feedForm.value.foodItems.length === 0) {
      feedForm.value.foodItems = [{ feederProductId: feedDefaultProductId.value, quantity: 1 }]
    }
    // 切回接受：下次餵食日期可能已在切到拒食時被清空，依餵食日期與週期重算
    if (feedForm.value.feedIntervalDays && feedForm.value.fedDate) {
      feedForm.value.nextFeedDate = computeNextFeedDate(feedForm.value.fedDate, feedForm.value.feedIntervalDays)
    }
  }
})

const addFeedItem = () => {
  feedForm.value.foodItems.push({ feederProductId: feederProducts.value[0]?.id ?? 0, quantity: 1 })
}

const removeFeedItem = (index: number) => {
  if (feedForm.value.foodItems.length > 1) {
    feedForm.value.foodItems.splice(index, 1)
    feedFormRef.value?.clearValidate()
  }
}

const handleFeedSubmit = async () => {
  try {
    await feedFormRef.value?.validate()
  } catch {
    return
  }
  feedSubmitting.value = true
  try {
    await feedingApi.createFeedingRecord({
      snakeId: snakeId.value,
      fedDate: feedForm.value.fedDate,
      result: feedForm.value.result,
      nextFeedDate: feedForm.value.nextFeedDate || undefined,
      notes: feedForm.value.notes || undefined,
      items: feedForm.value.result === 'ATE' ? feedForm.value.foodItems : undefined,
      feedIntervalDays: feedForm.value.feedIntervalDays ?? undefined,
      resetFeedInterval: feedForm.value.resetFeedInterval || undefined,
    })
    // 週期：與後端相同規則，回到品種預設或數值有變才更新
    const newInterval = feedForm.value.feedIntervalDays
    if (feedForm.value.resetFeedInterval) {
      snakeFeedInfo.value.feedIntervalDays = snakeFeedInfo.value.defaultFeedIntervalDays
    } else if (newInterval != null && newInterval !== feedForm.value.originalFeedIntervalDays) {
      snakeFeedInfo.value.feedIntervalDays = newInterval
    }
    // 補登（日期早於目前的上次進食日期）：後端不會動上次進食日期與下次餵食日期，本地也維持原值
    const prevLastFed = snakeData.value.lastFedDate
    const backfill = !!prevLastFed && feedForm.value.fedDate < prevLastFed
    if (feedForm.value.result === 'ATE' && !backfill) snakeData.value.lastFedDate = feedForm.value.fedDate
    if (feedForm.value.nextFeedDate && !backfill) snakeData.value.nextFeedDate = feedForm.value.nextFeedDate
    snakeStore.invalidate()
    await loadFeedingRecords(snakeId.value)
    ElMessage.success('餵食記錄儲存成功')
    feedDialogVisible.value = false
  } catch {
    ElMessage.error('儲存失敗，請稍後再試')
  } finally {
    feedSubmitting.value = false
  }
}

// 前往餵食記錄頁面
const goToFeeding = () => {
  router.push(`/feeding-records?snakeCode=${snakeData.value.code}`)
}

// 前往蛇隻詳細資料頁面
const goToSnakeDetail = (snakeCode: string) => {
  router.push(`/snakes/detail/${snakeCode}`)
}

// 編輯基本資料
const handleEditBasic = () => {
  router.push(`/snakes/edit/${snakeData.value.code}`)
}

// 交配記錄操作
const loadMaleSnakeOptions = async () => {
  try {
    await snakeStore.loadAll()
    const currentSpecies = snakeData.value.species
    maleSnakeOptions.value = snakeStore.snakes
      .filter(s => s.gender === 'M' && s.speciesName === currentSpecies && s.status === 'IN_STOCK')
      .map(s => ({
        id: s.id!,
        code: s.code,
        label: snakeOptionLabel(s)
      }))
  } catch (error) {
    console.error('載入公蛇列表失敗', error)
  }
}

const handleAddBreeding = async () => {
  breedingDialogTitle.value = '新增交配記錄'
  breedingForm.value = {
    id: 0,
    maleSnakeId: null,
    breedingStartDate: todayLocal(),
    breedingEndDate: null,
    eggLayingDate: null,
    hatchingDate: null,
    eggCount: null,
    survivalCount: null,
    notes: ''
  }
  await loadMaleSnakeOptions()
  breedingFormRef.value?.clearValidate()
  breedingDialogVisible.value = true
}

const handleEditBreeding = async (row: BreedingRecord) => {
  breedingDialogTitle.value = '編輯交配記錄'
  breedingForm.value = {
    id: row.id ?? 0,
    maleSnakeId: row.maleSnakeId ?? null,
    breedingStartDate: row.breedingStartDate || null,
    breedingEndDate: row.breedingEndDate || null,
    eggLayingDate: row.eggLayingDate || null,
    hatchingDate: row.hatchingDate || null,
    eggCount: row.eggCount ?? null,
    survivalCount: row.survivalCount ?? null,
    notes: row.notes || ''
  }
  await loadMaleSnakeOptions()
  breedingFormRef.value?.clearValidate()
  breedingDialogVisible.value = true
}

const handleDeleteBreeding = async (row: BreedingRecord) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆交配記錄嗎？', '警告', {type: 'warning'})
    const response = await breedingApi.delete(row.id!)
    if (response.code === 200) {
      breedingData.value = breedingData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveBreeding = async () => {
  try {
    await breedingFormRef.value?.validate()
  } catch {
    return
  }

  try {
    const form = breedingForm.value
    const payload = {
      femaleSnakeId: snakeId.value,
      maleSnakeId: form.maleSnakeId,
      breedingStartDate: form.breedingStartDate || null,
      breedingEndDate: form.breedingEndDate || null,
      eggLayingDate: form.eggLayingDate || null,
      hatchingDate: form.hatchingDate || null,
      eggCount: form.eggCount !== null ? Number(form.eggCount) : null,
      survivalCount: form.survivalCount !== null ? Number(form.survivalCount) : null,
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await breedingApi.create(payload as any)
      if (response.code === 200) {
        breedingData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await breedingApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = breedingData.value.findIndex(item => item.id === form.id)
        if (index !== -1) breedingData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    breedingDialogVisible.value = false
  } catch (error) {
    console.error('儲存交配記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 體重記錄操作
const handleAddMeasurement = () => {
  measurementDialogTitle.value = '新增體重記錄'
  const today = todayLocal()
  measurementForm.value = {
    id: 0,
    weighedDate: today || '',
    weightG: 0,
    notes: ''
  }
  measurementFormRef.value?.clearValidate()
  measurementDialogVisible.value = true
}

const handleEditMeasurement = (row: WeightRecordItem) => {
  measurementDialogTitle.value = '編輯體重記錄'
  measurementForm.value = {
    id: row.id,
    weighedDate: row.weighedDate,
    weightG: row.weightG,
    notes: row.notes || ''
  }
  measurementFormRef.value?.clearValidate()
  measurementDialogVisible.value = true
}

const handleDeleteMeasurement = async (row: WeightRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {type: 'warning'})
    const response = await weightRecordApi.delete(row.id)
    if (response.code === 200) {
      measurementData.value = measurementData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveMeasurement = async () => {
  try {
    await measurementFormRef.value?.validate()
  } catch {
    return
  }

  try {
    const form = measurementForm.value
    const payload = {
      snakeId: snakeId.value,
      weighedDate: form.weighedDate,
      weightG: Number(form.weightG),
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await weightRecordApi.create(payload as any)
      if (response.code === 200) {
        measurementData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await weightRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = measurementData.value.findIndex(item => item.id === form.id)
        if (index !== -1) measurementData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    measurementDialogVisible.value = false
  } catch (error) {
    console.error('儲存體重記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 蛻皮記錄操作
const handleAddShedding = () => {
  sheddingDialogTitle.value = '新增蛻皮記錄'
  const today = todayLocal()
  sheddingForm.value = {
    id: 0,
    shedDate: today || '',
    bluePhaseStartDate: null,
    status: 'COMPLETE',
    notes: ''
  }
  sheddingFormRef.value?.clearValidate()
  sheddingDialogVisible.value = true
}

const handleEditShedding = (row: SheddingRecordItem) => {
  sheddingDialogTitle.value = '編輯蛻皮記錄'
  sheddingForm.value = {
    id: row.id,
    shedDate: row.shedDate,
    bluePhaseStartDate: row.bluePhaseStartDate || null,
    status: row.status,
    notes: row.notes || ''
  }
  sheddingFormRef.value?.clearValidate()
  sheddingDialogVisible.value = true
}

const handleDeleteShedding = async (row: SheddingRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？', '警告', {type: 'warning'})
    const response = await sheddingRecordApi.delete(row.id)
    if (response.code === 200) {
      sheddingData.value = sheddingData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveShedding = async () => {
  try {
    await sheddingFormRef.value?.validate()
  } catch {
    return
  }

  try {
    const form = sheddingForm.value
    const payload = {
      snakeId: snakeId.value,
      shedDate: form.shedDate,
      bluePhaseStartDate: form.bluePhaseStartDate || null,
      status: form.status,
      notes: form.notes
    }
    if (form.id === 0) {
      const response = await sheddingRecordApi.create(payload as any)
      if (response.code === 200) {
        sheddingData.value.unshift(response.data)
        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      const response = await sheddingRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = sheddingData.value.findIndex(item => item.id === form.id)
        if (index !== -1) sheddingData.value[index] = response.data
        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    sheddingDialogVisible.value = false
  } catch (error) {
    console.error('儲存蛻皮記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 健康記錄操作
const handleAddHealth = () => {
  healthDialogTitle.value = '新增健康記錄'
  const today = todayLocal()
  healthForm.value = {
    id: 0,
    recordDate: today || '',
    type: 'CHECKUP',
    description: '',
    treatment: '',
    hasVetVisit: false,
    consultationDate: today || '',
    consultationCost: 0,
    consultationNotes: '',
    vetNotes: '',
    status: 'ONGOING',
    notes: ''
  }
  healthFormRef.value?.clearValidate()
  healthDialogVisible.value = true
}

const handleEditHealth = async (row: HealthRecordItem) => {
  healthDialogTitle.value = '編輯健康記錄'
  const today = todayLocal()

  // 基本信息
  healthForm.value = {
    id: row.id,
    recordDate: row.recordDate,
    type: row.type,
    description: row.description || '',
    treatment: row.treatment || '',
    hasVetVisit: row.hasVetVisit || false,
    consultationDate: today || '',
    consultationCost: 0,
    consultationNotes: '',
    vetNotes: row.vetNotes || '',
    status: row.status,
    notes: row.notes || ''
  }

  // 如果有就医记录，尝试加载关联的 expense 数据
  if (row.hasVetVisit) {
    try {
      const expenseResponse = await expenseApi.getByHealthRecordId(row.id)
      if (expenseResponse.code === 200 && expenseResponse.data) {
        healthForm.value.consultationDate = expenseResponse.data.expenseDate
        healthForm.value.consultationCost = expenseResponse.data.amount
        healthForm.value.consultationNotes = expenseResponse.data.notes || ''
      }
    } catch (error) {
      console.error('載入醫療費用記錄失敗', error)
      // 如果加载失败，使用默认值
    }
  }

  healthFormRef.value?.clearValidate()
  healthDialogVisible.value = true
}

const handleDeleteHealth = async (row: HealthRecordItem) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆記錄嗎？關聯的醫療費用記錄也會一併刪除。', '警告', {type: 'warning'})

    // 先尝试删除关联的expense记录
    try {
      const expenseResponse = await expenseApi.getByHealthRecordId(row.id)
      if (expenseResponse.code === 200 && expenseResponse.data) {
        await expenseApi.delete(expenseResponse.data.id)
      }
    } catch (error) {
      console.error('刪除關聯費用記錄失敗', error)
    }

    // 删除健康记录
    const response = await healthRecordApi.delete(row.id)
    if (response.code === 200) {
      healthData.value = healthData.value.filter(item => item.id !== row.id)
      ElMessage.success('刪除成功')
    } else {
      ElMessage.error('刪除失敗：' + response.message)
    }
  } catch {
    // 取消刪除
  }
}

const handleSaveHealth = async () => {
  try {
    await healthFormRef.value?.validate()
  } catch {
    ElMessage.warning('請檢查表單必填欄位')
    return
  }

  try {
    const form = healthForm.value

    const payload = {
      snakeId: snakeId.value,
      recordDate: form.recordDate,
      type: form.type,
      description: form.description,
      treatment: form.treatment,
      hasVetVisit: form.hasVetVisit,
      vetNotes: form.vetNotes,
      status: form.status,
      notes: form.notes
    }

    if (form.id === 0) {
      // 新增健康记录
      const response = await healthRecordApi.create(payload as any)
      if (response.code === 200) {
        healthData.value.unshift(response.data)

        // 如果有就医，创建expense记录
        if (form.hasVetVisit && form.consultationCost > 0) {
          const expensePayload = {
            expenseDate: form.consultationDate,
            category: 'MEDICAL' as const,
            amount: form.consultationCost,
            description: `${snakeData.value.code} 醫療費用`,
            healthRecordId: response.data.id,
            notes: form.consultationNotes || ''
          }

          const expenseResponse = await expenseApi.create(expensePayload)
          if (expenseResponse.code !== 200) {
            console.error('創建醫療費用記錄失敗', expenseResponse.message)
            ElMessage.warning('健康記錄已保存，但醫療費用記錄創建失敗')
          }
        }

        ElMessage.success('新增成功')
      } else {
        ElMessage.error('新增失敗：' + response.message)
        return
      }
    } else {
      // 更新健康记录
      const response = await healthRecordApi.update(form.id, payload as any)
      if (response.code === 200) {
        const index = healthData.value.findIndex(item => item.id === form.id)
        if (index !== -1) healthData.value[index] = response.data

        // 如果有就医，更新或创建expense记录
        if (form.hasVetVisit && form.consultationCost > 0) {
          try {
            // 先尝试获取已存在的expense记录
            const existingExpenseResponse = await expenseApi.getByHealthRecordId(form.id)

            if (existingExpenseResponse.code === 200 && existingExpenseResponse.data) {
              // 更新现有记录 - 需要传递完整的数据
              const expensePayload = {
                expenseDate: form.consultationDate,
                category: 'MEDICAL' as const,
                amount: form.consultationCost,
                description: `${snakeData.value.code} 醫療費用`,
                healthRecordId: form.id,
                notes: form.consultationNotes || ''
              }
              await expenseApi.update(existingExpenseResponse.data.id, expensePayload)
            } else {
              // 创建新记录
              const expensePayload = {
                expenseDate: form.consultationDate,
                category: 'MEDICAL' as const,
                amount: form.consultationCost,
                description: `${snakeData.value.code} 醫療費用`,
                healthRecordId: form.id,
                notes: form.consultationNotes || ''
              }
              await expenseApi.create(expensePayload)
            }
          } catch (error) {
            console.error('處理醫療費用記錄失敗', error)
            ElMessage.warning('健康記錄已更新，但醫療費用記錄處理失敗')
          }
        }

        ElMessage.success('更新成功')
      } else {
        ElMessage.error('更新失敗：' + response.message)
        return
      }
    }
    healthDialogVisible.value = false
  } catch (error) {
    console.error('儲存健康記錄失敗', error)
    ElMessage.error('操作失敗')
  }
}

// 取得階段標籤類型
const getStageType = (stage: string) => {
  const map: Record<string, string> = {
    '幼體': 'info', '亞成': '', '成體': 'warning', '繁殖': 'danger'
  }
  return map[stage] ?? ''
}

// 取得來源標籤類型
const getSourceType = (source: string) => {
  const map: Record<string, string> = {
    '自繁': 'success', '廠商': 'info', '交換': 'warning'
  }
  return map[source] ?? ''
}

// 取得狀態類型
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    '在庫': 'success',
    '死亡': 'danger',
    '生病': 'warning',
    '售出': 'info'
  }
  return statusMap[status] || ''
}

// 取得健康記錄類型
const getHealthType = (type: string) => {
  const typeMap: Record<string, string> = {
    CHECKUP: 'success',
    ILLNESS: 'danger',
    INJURY: 'warning',
    PARASITE: 'warning',
    OTHER: 'info'
  }
  return typeMap[type] || ''
}

// 取得蛻皮狀態類型
const getSheddingStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    COMPLETE: 'success',
    PARTIAL: 'warning',
    ASSISTED: 'info'
  }
  return statusMap[status] || ''
}


// 取得餵食記錄結果類型（根據中文值判斷顏色）
const getResultType = (result: string) => {
  const resultMap: Record<string, string> = {
    '接受': 'success',
    '拒食': 'danger',
    '脫皮跳過': 'warning',
    '繁殖跳過': 'info'
  }
  return resultMap[result] || ''
}

const handleCreateOrder = () => {
  router.push(`/orders?createWithSnake=${snakeId.value}`)
}

onMounted(() => {
  loadSnakeData()
})

// 監聽路由參數變化，當從一個蛇隻頁面跳轉到另一個蛇隻頁面時重新載入資料
watch(() => route.params.code, (newCode, oldCode) => {
  if (newCode && newCode !== oldCode) {
    loadSnakeData()
  }
})
</script>

<style scoped>
.snake-detail-page {
  padding: 0 20px 20px 20px;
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

/* 響應式設計 */
@media screen and (max-width: 768px) {
  .snake-detail-page {
    padding: 10px;
  }
}
</style>
