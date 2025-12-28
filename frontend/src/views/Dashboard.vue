<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="stat-icon" :size="40" color="#409EFF"><List /></el-icon>
            <div class="stat-content">
              <h3>總蛇數</h3>
              <p class="stat-number">{{ stats.totalSnakes }}</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="stat-icon" :size="40" color="#67C23A"><Food /></el-icon>
            <div class="stat-content">
              <h3>今日待餵</h3>
              <p class="stat-number">{{ stats.todayFeeding }}</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="stat-icon" :size="40" color="#E6A23C"><Collection /></el-icon>
            <div class="stat-content">
              <h3>繁殖中</h3>
              <p class="stat-number">{{ stats.breeding }}</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="stat-icon" :size="40" color="#F56C6C"><Money /></el-icon>
            <div class="stat-content">
              <h3>本月收益</h3>
              <p class="stat-number">{{ stats.monthlyProfit }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速連結</span>
          </template>
          <el-space direction="vertical" :size="10">
            <router-link to="/snakes">
              <el-button type="primary" plain>管理蛇基本資料</el-button>
            </router-link>
            <router-link to="/feeding">
              <el-button type="success" plain>查看今日餵食</el-button>
            </router-link>
            <router-link to="/breeding">
              <el-button type="warning" plain>記錄交配</el-button>
            </router-link>
          </el-space>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>系統資訊</span>
          </template>
          <p>歡迎使用 Snake Keeper 蛇類飼養管理系統</p>
          <p>版本：1.0.0</p>
          <p>最後更新：{{ new Date().toLocaleDateString('zh-TW') }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import http from '@/api/http'

// 統計資料
const stats = ref({
  totalSnakes: 0,
  todayFeeding: 0,
  breeding: 0,
  monthlyProfit: 0
})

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

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-content h3 {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.stat-number {
  margin: 10px 0 0 0;
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

a {
  text-decoration: none;
}
</style>
