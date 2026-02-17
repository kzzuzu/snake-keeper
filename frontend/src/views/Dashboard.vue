<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in statCards" :key="card.title">
        <StatCard v-bind="card" />
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <QuickLinks />
      </el-col>
      <el-col :span="12">
        <SystemInfo />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, markRaw } from 'vue'
import { List, Food, Collection, Money } from '@element-plus/icons-vue'
import http from '@/api/http'
import StatCard from '@/components/dashboard/StatCard.vue'
import QuickLinks from '@/components/dashboard/QuickLinks.vue'
import SystemInfo from '@/components/dashboard/SystemInfo.vue'

// 統計資料
const stats = ref({
  totalSnakes: 0,
  todayFeeding: 0,
  breeding: 0,
  monthlyProfit: 0
})

const statCards = computed(() => [
  { icon: markRaw(List), iconColor: '#409EFF', title: '總蛇數', value: stats.value.totalSnakes },
  { icon: markRaw(Food), iconColor: '#67C23A', title: '今日待餵', value: stats.value.todayFeeding },
  { icon: markRaw(Collection), iconColor: '#E6A23C', title: '繁殖中', value: stats.value.breeding },
  { icon: markRaw(Money), iconColor: '#F56C6C', title: '本月收益', value: stats.value.monthlyProfit },
])

// 載入統計資料（未來會從後端 API 取得）
const loadStats = async () => {
  // TODO: 從後端 API 取得資料
  // const data = await http.get('/statistics')
  // stats.value = data

  // 暫時使用假資料
  stats.value = {
    totalSnakes: 0,
    todayFeeding: 0,
    breeding: 0,
    monthlyProfit: 0
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}
</style>
