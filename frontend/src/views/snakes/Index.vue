<template>
  <div class="snakes-page">
    <el-card>
      <!-- 操作列 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增蛇隻
        </el-button>
        <el-input
          v-model="searchKeyword"
          placeholder="搜尋蛇代號、品種..."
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
          class="snake-table"
          v-loading="loading"
        >
        <el-table-column prop="code" label="蛇代號" width="120" />
        <el-table-column prop="species" label="品種" width="100" />
        <el-table-column prop="lineage" label="品系" width="150" />
        <el-table-column prop="gender" label="性別" width="80">
          <template #default="{ row }">
            <el-tag :type="row.gender === '公' ? 'primary' : 'danger'">
              {{ row.gender }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="birthYear" label="出生年" width="100" />
        <el-table-column prop="stage" label="階段" width="100" />
        <el-table-column prop="status" label="目前狀態" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="來源" width="100" />
        <el-table-column prop="arrivalDate" label="到場日期" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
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
        :total="tableData.length"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
      />
    </el-card>

    <!-- 新增/編輯對話框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="formData" label-width="120px">
        <el-form-item label="蛇代號">
          <el-input v-model="formData.code" />
        </el-form-item>
        <el-form-item label="品種">
          <el-select v-model="formData.species" placeholder="請選擇品種">
            <el-option label="球蟒" value="球蟒" />
            <el-option label="豬鼻" value="豬鼻" />
          </el-select>
        </el-form-item>
        <el-form-item label="品系">
          <el-input v-model="formData.lineage" />
        </el-form-item>
        <el-form-item label="性別">
          <el-radio-group v-model="formData.gender">
            <el-radio label="公" />
            <el-radio label="母" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生年">
          <el-input v-model="formData.birthYear" placeholder="兩位數字" />
        </el-form-item>
        <el-form-item label="階段">
          <el-select v-model="formData.stage" placeholder="請選擇階段">
            <el-option label="幼體" value="幼體" />
            <el-option label="亞成" value="亞成" />
            <el-option label="成體" value="成體" />
            <el-option label="繁殖" value="繁殖" />
          </el-select>
        </el-form-item>
        <el-form-item label="來源">
          <el-select v-model="formData.source" placeholder="請選擇來源">
            <el-option label="自繁" value="自繁" />
            <el-option label="廠商" value="廠商" />
            <el-option label="交換" value="交換" />
          </el-select>
        </el-form-item>
        <el-form-item label="到場日期">
          <el-date-picker
            v-model="formData.arrivalDate"
            type="date"
            placeholder="選擇日期"
            format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="入手成本">
          <el-input v-model="formData.cost" type="number" />
        </el-form-item>
        <el-form-item label="備註">
          <el-input v-model="formData.notes" type="textarea" :rows="3" />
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
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 定義蛇隻資料介面
interface Snake {
  code: string
  species: string
  lineage: string
  gender: string
  birthYear: string
  stage: string
  status: string
  source: string
  arrivalDate: string
  cost: number
  notes: string
}

// 表格資料
const tableData = ref<Snake[]>([])
const loading = ref(false)
const searchKeyword = ref('')

// 分頁
const currentPage = ref(1)
const pageSize = ref(10)

// 對話框
const dialogVisible = ref(false)
const dialogTitle = ref('新增蛇隻')
const formData = ref({
  code: '',
  species: '',
  lineage: '',
  gender: '公',
  birthYear: '',
  stage: '幼體',
  source: '自繁',
  arrivalDate: '',
  cost: 0,
  notes: ''
})

// 篩選後的表格資料
const filteredTableData = computed(() => {
  let data: Snake[] = tableData.value
  if (searchKeyword.value) {
    data = data.filter((item: Snake) =>
      item.code.includes(searchKeyword.value) ||
      item.species.includes(searchKeyword.value)
    )
  }
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return data.slice(start, end)
})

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

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增蛇隻'
  formData.value = {
    code: '',
    species: '',
    lineage: '',
    gender: '公',
    birthYear: '',
    stage: '幼體',
    source: '自繁',
    arrivalDate: '',
    cost: 0,
    notes: ''
  }
  dialogVisible.value = true
}

// 編輯
const handleEdit = (row: any) => {
  dialogTitle.value = '編輯蛇隻'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 刪除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('確定要刪除這筆資料嗎？', '警告', {
      type: 'warning'
    })
    // TODO: 呼叫後端 API 刪除
    ElMessage.success('刪除成功')
  } catch {
    // 取消刪除
  }
}

// 儲存
const handleSave = () => {
  // TODO: 呼叫後端 API 儲存
  ElMessage.success('儲存成功')
  dialogVisible.value = false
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

/* 響應式設計 */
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
