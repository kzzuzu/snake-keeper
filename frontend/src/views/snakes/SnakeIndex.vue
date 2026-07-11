<template>
  <div class="snakes-page">
    <el-card>
      <!-- 操作列 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon>
            <Plus/>
          </el-icon>
          新增蛇隻
        </el-button>
        <el-input
            v-model="searchKeyword"
            placeholder="搜尋蛇代號"
            class="search-input"
            clearable
            @blur="updateQuery"
            @clear="updateQuery"
        >
          <template #prefix>
            <el-icon>
              <Search/>
            </el-icon>
          </template>
        </el-input>
        <el-input
            v-model="searchMorph"
            placeholder="搜尋品系"
            class="search-input"
            clearable
            @blur="updateQuery"
            @clear="updateQuery"
        >
          <template #prefix>
            <el-icon>
              <Search/>
            </el-icon>
          </template>
        </el-input>
        <el-checkbox v-model="includeSick" @change="handleIncludeSickChange">顯示生病蛇隻</el-checkbox>
      </div>

      <!-- 表格 -->
      <div class="table-container">
        <el-table
            :data="filteredTableData"
            stripe
            class="snake-table"
            v-loading="loading"
        >
          <el-table-column type="index" label="序號" width="70" :index="indexMethod"/>
          <el-table-column prop="code" label="蛇代號" width="120" align="left" >
            <template #default="{ row }">
              <el-link type="primary" @click="handleViewDetail(row)" :underline="false">
                {{ row.code }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column prop="gender" label="性別" width="70">
            <template #default="{ row }">
              <el-tag :type="row.gender === 'M' ? 'primary' : 'danger'">
                {{ row.genderLabel || row.gender }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="speciesName" label="品種" width="90"/>
          <el-table-column label="品系" width="150">
            <template #default="{ row }">
              {{ row.morphEn || row.morphZh || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="birthYear" label="出生年" width="80"/>
          <el-table-column prop="growthStage" label="階段" width="90">
            <template #default="{ row }">
              <el-tag :type="getGrowthStageType(row.growthStage)" size="small">
                {{ row.growthStageLabel || row.growthStage }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="狀態" width="90">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ row.statusLabel || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="source" label="來源" width="80">
            <template #default="{ row }">
              <el-tag :type="getSourceType(row.source)" size="small">
                {{ row.sourceLabel || row.source }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="arrivalDate" label="到場日期" width="115"/>
          <el-table-column prop="lastSupplyDate" label="耗材更新日期" width="145">
            <template #default="{ row }">
              {{ row.lastSupplyDate || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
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
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
      />
    </el-card>

    <!-- 新增/編輯對話框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" top="5vh">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="蛇代號" prop="code">
          <el-input v-model="formData.code" :disabled="true" placeholder="系統自動生成"/>
        </el-form-item>
        <el-form-item label="品種" prop="speciesId" required>
          <el-select v-model="formData.speciesId" placeholder="請選擇品種" @change="generateSnakeCode">
            <el-option v-for="s in speciesOptions" :key="s.id" :label="s.nameZh" :value="s.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="品系(英文)">
          <el-input v-model="formData.morphEn" placeholder="選填"/>
        </el-form-item>
        <el-form-item label="品系(中文)">
          <el-input v-model="formData.morphZh" placeholder="選填"/>
        </el-form-item>
        <el-form-item label="性別" prop="gender" required>
          <el-radio-group v-model="formData.gender" @change="generateSnakeCode">
            <el-radio value="M">公</el-radio>
            <el-radio value="F">母</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker
              v-model="formData.birthDate"
              type="date"
              placeholder="選填"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="handleBirthDateChange"
          />
        </el-form-item>
        <el-form-item label="出生年" prop="birthYear" required>
          <el-input v-model="formData.birthYear" placeholder="兩位數字，如 26" maxlength="2" style="width: 125px" @input="generateSnakeCode"/>
        </el-form-item>
        <el-form-item label="階段" prop="growthStage" required>
          <el-select v-model="formData.growthStage" placeholder="請選擇">
            <el-option label="幼體" value="JUVENILE"/>
            <el-option label="亞成" value="SUB_ADULT"/>
            <el-option label="成體" value="ADULT"/>
            <el-option label="繁殖" value="BREEDER"/>
          </el-select>
        </el-form-item>
        <el-form-item label="狀態" prop="status" required>
          <el-select v-model="formData.status" placeholder="請選擇">
            <el-option label="在庫" value="IN_STOCK"/>
            <el-option label="死亡" value="DEAD"/>
            <el-option label="生病" value="SICK"/>
            <el-option v-if="formData.status === 'SOLD'" label="售出" value="SOLD" style="display:none"/>
          </el-select>
        </el-form-item>
        <el-form-item label="來源" prop="source" required>
          <el-select v-model="formData.source" placeholder="請選擇">
            <el-option label="自繁" value="SELF_BRED"/>
            <el-option label="廠商" value="VENDOR"/>
            <el-option label="交換" value="EXCHANGE"/>
          </el-select>
        </el-form-item>
        <el-form-item label="到場日期" prop="arrivalDate" required>
          <el-date-picker
              v-model="formData.arrivalDate"
              type="date"
              placeholder="選擇日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              @change="handleArrivalDateChange"
          />
        </el-form-item>
        <el-form-item label="離場日期" prop="departureDate">
          <el-date-picker
              v-model="formData.departureDate"
              type="date"
              placeholder="選填"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="耗材更新日期">
          <el-date-picker
              v-model="formData.lastSupplyDate"
              type="date"
              placeholder="選填"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="入手成本">
          <el-input v-model="formData.acquisitionCost" type="number"/>
        </el-form-item>
        <el-form-item label="售出價格">
          <el-input v-model="formData.salePrice" type="number"/>
        </el-form-item>
        <el-form-item label="預計用途">
          <el-input v-model="formData.intendedUse" placeholder="如：繁殖、寵物、展示等"/>
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3"/>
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
import {ref, computed, onMounted} from 'vue'
import {useRouter, useRoute} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import type {FormInstance, FormRules} from 'element-plus'
import {snakeApi, type SnakeData} from '@/api/snakeApi'
import {speciesApi, type SpeciesData} from '@/api/speciesApi'
import {useSnakeStore} from '@/stores/snakeStore'

const router = useRouter()
const route = useRoute()
const snakeStore = useSnakeStore()

// 本頁預設只顯示在庫的蛇隻，勾選「顯示生病蛇隻」後才一併顯示生病的
const includeSick = ref(false)
const pageStatuses = computed(() => includeSick.value ? ['IN_STOCK', 'SICK'] : ['IN_STOCK'])

// 表單 ref
const formRef = ref<FormInstance>()

// 表單驗證規則
const formRules: FormRules = {
  speciesId: [
    {required: true, message: '請選擇品種', trigger: 'change'}
  ],
  gender: [
    {required: true, message: '請選擇性別', trigger: 'change'}
  ],
  birthYear: [
    {required: true, message: '請輸入出生年', trigger: 'blur'},
    {pattern: /^\d{2}$/, message: '請輸入兩位數字', trigger: 'blur'}
  ],
  growthStage: [
    {required: true, message: '請選擇階段', trigger: 'change'}
  ],
  source: [
    {required: true, message: '請選擇來源', trigger: 'change'}
  ],
  arrivalDate: [
    {required: true, message: '請選擇到場日期', trigger: 'change'}
  ],
  status: [
    {required: true, message: '請選擇目前狀態', trigger: 'change'}
  ],
  departureDate: [
    {
      validator: (rule, value, callback) => {
        if (value && formData.value.arrivalDate) {
          const arrival = new Date(formData.value.arrivalDate)
          const departure = new Date(value)
          if (departure < arrival) {
            callback(new Error('離場日期不能早於到場日期'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}


// 品種選項（從後端動態載入）
const speciesOptions = ref<SpeciesData[]>([])

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    IN_STOCK: 'success',
    DEAD: 'danger',
    SICK: 'warning',
    SOLD: 'info'
  }
  return map[status] || ''
}

const getGrowthStageType = (stage: string) => {
  const map: Record<string, string> = {
    JUVENILE: 'info',
    SUB_ADULT: '',
    ADULT: 'warning',
    BREEDER: 'danger'
  }
  return map[stage] || ''
}

const getSourceType = (source: string) => {
  const map: Record<string, string> = {
    SELF_BRED: 'success',
    VENDOR: '',
    EXCHANGE: 'warning'
  }
  return map[source] || ''
}

// 表格資料
const tableData = ref<SnakeData[]>([])
const total = ref(0)
const loading = ref(false)
const searchKeyword = ref('')
const searchMorph = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 並發保護：只採用最新一次請求的結果
let loadSnakesSeq = 0

// 載入資料
const loadSnakes = async (silent = false) => {
  const seq = ++loadSnakesSeq
  loading.value = true
  try {
    const response = await snakeApi.getAllSnakes(currentPage.value - 1, pageSize.value, pageStatuses.value)
    if (seq !== loadSnakesSeq) return
    if (response.code === 200) {
      tableData.value = response.data.content
      total.value = response.data.total
    } else {
      ElMessage.error(response.message || '載入失敗')
    }
  } catch (error: any) {
    if (seq !== loadSnakesSeq) return
    if (!silent) {
      if (error.response) {
        ElMessage.error(`載入失敗：${error.response.data?.message || error.response.status}`)
      } else {
        ElMessage.error('無法連接到後端服務，請確認後端是否已啟動')
      }
    }
  } finally {
    if (seq === loadSnakesSeq) {
      loading.value = false
    }
  }
}

// 載入品種資料
const loadSpecies = async () => {
  try {
    const response = await speciesApi.getAllSpecies()
    if (response.code === 200) {
      speciesOptions.value = response.data
      console.log('品種資料載入成功:', speciesOptions.value)
    } else {
      ElMessage.error('載入品種資料失敗')
    }
  } catch (error) {
    console.error('載入品種資料失敗:', error)
    ElMessage.error('無法載入品種資料')
  }
}

// 將目前頁碼、每頁筆數與搜尋條件同步進網址，返回列表頁時才不用重打
const updateQuery = () => {
  router.replace({
    query: {
      page: currentPage.value,
      pageSize: pageSize.value,
      ...(searchKeyword.value ? { searchKeyword: searchKeyword.value } : {}),
      ...(searchMorph.value ? { searchMorph: searchMorph.value } : {})
    }
  })
}

const handlePageChange = () => {
  updateQuery()
  loadSnakes(true)
}

const handleSizeChange = () => {
  currentPage.value = 1
  updateQuery()
  loadSnakes(true)
}

const handleIncludeSickChange = () => {
  currentPage.value = 1
  updateQuery()
  loadSnakes(true)
}

onMounted(() => {
  if (route.query.page) currentPage.value = Number(route.query.page)
  if (route.query.pageSize) pageSize.value = Number(route.query.pageSize)
  if (route.query.searchKeyword) searchKeyword.value = String(route.query.searchKeyword)
  if (route.query.searchMorph) searchMorph.value = String(route.query.searchMorph)
  loadSnakes()
  loadSpecies()
})

// 篩選後的資料（僅篩選目前頁面資料）
const filteredTableData = computed(() => {
  let data = tableData.value

  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    data = data.filter(item => item.code.toLowerCase().includes(kw))
  }

  if (searchMorph.value) {
    const morph = searchMorph.value.toLowerCase()
    data = data.filter(item =>
        (item.morphZh && item.morphZh.includes(searchMorph.value)) ||
        (item.morphEn && item.morphEn.toLowerCase().includes(morph))
    )
  }

  return data
})

// 索引方法（考慮分頁）
const indexMethod = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// 對話框
const dialogVisible = ref(false)
const dialogTitle = ref('新增蛇隻')
const defaultForm = (): SnakeData => ({
  code: '',
  speciesId: undefined,
  morphZh: '',
  morphEn: '',
  gender: '',
  birthDate: '',
  birthYear: '',
  growthStage: '',
  source: '',
  arrivalDate: '',
  departureDate: '',
  status: '',
  acquisitionCost: undefined,
  salePrice: undefined,
  intendedUse: '',
  notes: ''
})
const formData = ref<SnakeData>(defaultForm())

const handleViewDetail = (row: SnakeData) => {
  router.push(`/snakes/detail/${row.code}`)
}

// 自動生成蛇代號（查詢所有代號包含軟刪除的）
const generateSnakeCode = async () => {
  // 必須有性別、品種、出生年才能生成
  if (!formData.value.gender || !formData.value.speciesId || !formData.value.birthYear) {
    formData.value.code = ''
    return
  }

  const gender = formData.value.gender === 'M' ? 'M' : 'F'
  const year = formData.value.birthYear

  // 從品種選項中找到對應的品種代碼
  const selectedSpecies = speciesOptions.value.find(s => s.id === formData.value.speciesId)
  if (!selectedSpecies) {
    formData.value.code = ''
    return
  }

  const speciesCode = selectedSpecies.code
  const prefix = `${gender}${speciesCode}${year}`
  const searchPrefix = `${speciesCode}${year}`

  // 記錄原始蛇代號（編輯模式下需要排除）
  const originalCode = formData.value.id
    ? tableData.value.find(item => item.id === formData.value.id)?.code
    : null

  console.log('生成蛇代號 - 編輯ID:', formData.value.id, '原始代號:', originalCode)

  // 從後端查詢所有代號（包含軟刪除的），確保流水號不重複
  try {
    // 查詢所有代號（包含已刪除的）
    const allCodesResponse = await snakeApi.getAllCodes()
    let allCodes: string[] = []

    if (allCodesResponse.code === 200) {
      allCodes = allCodesResponse.data
    }

    console.log('所有蛇代號（含軟刪除）:', allCodes.length, '筆')

    // 過濾出符合條件的代號（排除自己）
    const existingCodes = allCodes
        .filter(code => {
          const matchesPrefix = code.slice(1).startsWith(searchPrefix)
          const isNotSelf = originalCode ? code !== originalCode : true
          return matchesPrefix && isNotSelf
        })
        .map(code => {
          const numPart = code.slice(prefix.length)
          return parseInt(numPart) || 0
        })

    console.log('現有代號（不含自己）:', existingCodes)
    console.log('所有匹配的完整代號:', allCodes
        .filter(code => code.slice(1).startsWith(searchPrefix) && code !== originalCode)
    )

    const maxNum = existingCodes.length > 0 ? Math.max(...existingCodes) : 0
    const nextNum = (maxNum + 1).toString().padStart(4, '0')

    const newCode = `${prefix}${nextNum}`
    console.log('生成新代號:', newCode, '（最大流水號:', maxNum, '）')

    formData.value.code = newCode
  } catch (error) {
    console.error('查詢代號失敗，使用本地資料:', error)

    // 降級方案：使用本地 tableData（但這樣無法包含軟刪除的）
    const existingCodes = tableData.value
        .filter(item => {
          const matchesPrefix = item.code.slice(1).startsWith(searchPrefix)
          const isNotSelf = originalCode ? item.code !== originalCode : item.id !== formData.value.id
          return matchesPrefix && isNotSelf
        })
        .map(item => {
          const numPart = item.code.slice(prefix.length)
          return parseInt(numPart) || 0
        })

    const maxNum = existingCodes.length > 0 ? Math.max(...existingCodes) : 0
    const nextNum = (maxNum + 1).toString().padStart(4, '0')
    formData.value.code = `${prefix}${nextNum}`
  }
}

// 處理出生日期變更 → 自動帶入出生年（後兩位）
const handleBirthDateChange = () => {
  if (formData.value.birthDate) {
    const yearFull = formData.value.birthDate.substring(0, 4) // "2026"
    const yearShort = yearFull.slice(-2)                       // "26"
    formData.value.birthYear = yearShort
    // 出生年已由日期自動帶入，清除紅色提示
    formRef.value?.clearValidate('birthYear')
    generateSnakeCode()
  }
}

// 處理到場日期變更
const handleArrivalDateChange = () => {
  // 如果已經填寫了離場日期，重新驗證離場日期欄位
  if (formData.value.departureDate) {
    formRef.value?.validateField('departureDate')
  }
}

const handleAdd = async () => {
  dialogTitle.value = '新增蛇隻'

  // 先重新載入最新資料，確保流水號計算正確（靜默載入）
  await loadSnakes(true)

  // 重置為空白表單
  formData.value = defaultForm()
  dialogVisible.value = true

  // 清除表單驗證狀態（不使用 resetFields，避免重置為舊值）
  setTimeout(() => {
    formRef.value?.clearValidate()
  }, 0)
}

const handleEdit = async (row: SnakeData) => {
  dialogTitle.value = '編輯蛇隻'

  // 先重新載入最新資料，確保 tableData 是最新的（靜默載入）
  await loadSnakes(true)

  // 從最新的 tableData 中找到對應的資料
  const latestRow = tableData.value.find(item => item.id === row.id) || row
  formData.value = {...latestRow}

  dialogVisible.value = true
  // 清除表單驗證狀態
  formRef.value?.clearValidate()
}

const handleDelete = async (row: SnakeData) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆資料嗎？', '警告', {type: 'warning'})
    loading.value = true
    const response = await snakeApi.deleteSnake(row.id!)
    if (response.code === 200) {
      ElMessage.success('刪除成功')
      snakeStore.invalidate()
      await loadSnakes()
    } else {
      ElMessage.error(response.message || '刪除失敗')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('刪除失敗:', error)
      ElMessage.error('刪除失敗')
    }
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (error: any) {

    // 檢查是否有離場日期的錯誤
    if (error.departureDate) {
      ElMessage.warning('離場日期不能早於到場日期')
      return
    }

    // 檢查是否有出生年格式錯誤
    if (error.birthYear) {
      const birthYearError = error.birthYear[0]?.message
      if (birthYearError?.includes('兩位數字')) {
        ElMessage.warning('出生年必須是兩位數字（如 26）')
        return
      }
    }

    // 其他必填欄位錯誤
    const missingFields = []
    if (error.speciesId) missingFields.push('品種')
    if (error.gender) missingFields.push('性別')
    if (error.birthYear) missingFields.push('出生年')
    if (error.growthStage) missingFields.push('階段')
    if (error.source) missingFields.push('來源')
    if (error.arrivalDate) missingFields.push('到場日期')
    if (error.status) missingFields.push('目前狀態')

    if (missingFields.length > 0) {
      ElMessage.warning(`請填寫：${missingFields.join('、')}`)
      return
    }

    // 預設訊息
    ElMessage.warning('請檢查表單內容是否正確')
    return
  }

  // 檢查蛇代號是否生成
  if (!formData.value.code) {
    ElMessage.warning('請先選擇品種、性別和出生年以生成蛇代號')
    return
  }

  // 若同時填寫出生日期與出生年，驗證年份是否一致
  if (formData.value.birthDate && formData.value.birthYear) {
    const yearFromDate = formData.value.birthDate.substring(0, 4).slice(-2) // e.g. "26"
    if (yearFromDate !== formData.value.birthYear) {
      ElMessage.warning(
        `出生年（${formData.value.birthYear}）與出生日期中的年份（${yearFromDate}）不一致，請確認`
      )
      return
    }
  }

  // 如果是編輯模式，檢查蛇代號是否有變動
  if (formData.value.id) {
    const originalData = tableData.value.find(item => item.id === formData.value.id)
    if (originalData && originalData.code !== formData.value.code) {
      try {
        await ElMessageBox.confirm(
          `蛇代號將從 ${originalData.code} 更新為 ${formData.value.code}，確定要繼續嗎？`,
          '蛇代號變更確認',
          {
            type: 'warning',
            confirmButtonText: '確定更新',
            cancelButtonText: '取消'
          }
        )
      } catch {
        return // 使用者取消
      }
    }
  }

  loading.value = true
  try {
    const payload = {
      ...formData.value,
      morphEn: formData.value.morphEn || null,
      morphZh: formData.value.morphZh || null,
    }
    const response = formData.value.id
        ? await snakeApi.updateSnake(formData.value.id, payload)
        : await snakeApi.createSnake(payload)

    if (response.code === 200) {
      ElMessage.success(response.message || '儲存成功')
      if (formData.value.id) {
        const idx = tableData.value.findIndex(s => s.id === formData.value.id)
        if (idx !== -1) {
          if (pageStatuses.value.includes(response.data.status)) {
            tableData.value[idx] = response.data
          } else {
            tableData.value.splice(idx, 1)
            total.value--
          }
        }
      } else if (pageStatuses.value.includes(response.data.status)) {
        tableData.value.unshift(response.data)
        total.value++
      }
      snakeStore.invalidate()
      dialogVisible.value = false
    } else {
      ElMessage.error(response.message || '儲存失敗')
    }
  } catch (error: any) {
    console.error('儲存失敗:', error)
    ElMessage.error('儲存失敗')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.snakes-page {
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

.snake-table {
  width: 100%;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media screen and (max-width: 768px) {
  .snakes-page {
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
