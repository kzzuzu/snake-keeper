<template>
  <div class="finance-index-page">
    <el-card>
      <!-- 搜尋列 -->
      <div class="toolbar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜尋蛇代號"
          class="search-input"
          clearable
          :prefix-icon="Search"
        />
        <el-input
          v-model="searchMorph"
          placeholder="搜尋品系"
          class="search-input"
          clearable
          :prefix-icon="Search"
        />
        <el-select
          v-model="filterStatus"
          placeholder="篩選狀態"
          clearable
          style="width: 160px"
        >
          <el-option label="在庫" value="IN_STOCK" />
          <el-option label="售出" value="SOLD" />
          <el-option label="生病" value="SICK" />
          <el-option label="死亡" value="DEAD" />
        </el-select>
      </div>

      <!-- 表格 -->
      <div class="table-container">
        <el-table
          :data="filteredTableData"
          stripe
          v-loading="loading"
        >
          <el-table-column type="index" label="序號" width="70" :index="indexMethod" />
          <el-table-column label="蛇代號" width="130">
            <template #default="{ row }">
              <el-link type="primary" @click="router.push(`/snakes/detail/${row.code}`)" :underline="false">
                {{ row.code }}
              </el-link>
            </template>
          </el-table-column>
          <el-table-column label="性別" width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.gender === 'M' ? 'primary' : 'danger'" size="small">
                {{ row.genderLabel || row.gender }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="speciesName" label="品種" width="90" />
          <el-table-column label="品系" min-width="140">
            <template #default="{ row }">
              {{ row.morphEn || row.morphZh || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="狀態" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)" size="small">
                {{ row.statusLabel || row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="到場日期" prop="arrivalDate" width="115" />
          <el-table-column label="離場日期" width="115">
            <template #default="{ row }">
              {{ row.departureDate || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="入手成本" width="120" align="right">
            <template #default="{ row }">
              {{ row.acquisitionCost != null ? `NT$ ${row.acquisitionCost.toLocaleString()}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="售出價格" width="120" align="right">
            <template #default="{ row }">
              {{ row.salePrice != null ? `NT$ ${row.salePrice.toLocaleString()}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="handleViewDetail(row)">查看損益</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分頁 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredTotal"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { snakeApi, type SnakeData } from '@/api/snakeApi'

const router = useRouter()
const loading = ref(false)
const tableData = ref<SnakeData[]>([])
const searchKeyword = ref('')
const searchMorph = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const getStatusTagType = (status: string) => {
  const map: Record<string, string> = {
    IN_STOCK: 'success', DEAD: 'info', SICK: 'warning', SOLD: 'danger'
  }
  return map[status] || ''
}

const loadSnakes = async () => {
  loading.value = true
  try {
    const res = await snakeApi.getAllSnakes()
    if (res.code === 200) {
      tableData.value = res.data
    } else {
      ElMessage.error(res.message || '載入失敗')
    }
  } catch {
    ElMessage.error('無法連接到後端服務')
  } finally {
    loading.value = false
  }
}

const filteredData = computed(() => {
  let data = tableData.value
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    data = data.filter(s => s.code.toLowerCase().includes(kw))
  }
  if (searchMorph.value) {
    const m = searchMorph.value.toLowerCase()
    data = data.filter(s =>
      (s.morphZh && s.morphZh.includes(searchMorph.value)) ||
      (s.morphEn && s.morphEn.toLowerCase().includes(m))
    )
  }
  if (filterStatus.value) {
    data = data.filter(s => s.status === filterStatus.value)
  }
  return data
})

const filteredTotal = computed(() => filteredData.value.length)

const filteredTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredData.value.slice(start, start + pageSize.value)
})

const indexMethod = (index: number) => (currentPage.value - 1) * pageSize.value + index + 1

const handleViewDetail = (row: SnakeData) => {
  router.push(`/finance/${row.code}`)
}

onMounted(loadSnakes)
</script>

<style scoped>
.finance-index-page {
  padding: 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.search-input {
  width: 220px;
}

.table-container {
  margin-top: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media screen and (max-width: 768px) {
  .finance-index-page {
    padding: 10px;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-input {
    width: 100%;
  }

  .pagination {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>
