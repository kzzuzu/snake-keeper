<template>
  <el-container class="layout-container">
    <!-- 側邊欄 -->
    <el-aside width="250px" class="sidebar">
      <div class="logo">
        <h2>🐍 Snake Keeper</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >

        <el-sub-menu index="1">
          <template #title>
            <el-icon><List /></el-icon>
            <span>蛇隻管理</span>
          </template>
          <el-menu-item index="/snakes">在庫蛇隻資料</el-menu-item>
          <el-menu-item index="/snakes/sick">生病蛇隻資料</el-menu-item>
          <el-menu-item index="/snakes/sold">售出蛇隻資料</el-menu-item>
          <el-menu-item index="/snakes/dead">死亡蛇隻資料</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="2">
          <template #title>
            <el-icon><Food /></el-icon>
            <span>餵食管理</span>
          </template>
          <el-menu-item index="/feeding">餵食狀況</el-menu-item>
          <el-menu-item index="/feeding-records">餵食紀錄</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/breeding">
          <el-icon><Collection /></el-icon>
          <span>交配紀錄</span>
        </el-menu-item>

        <el-sub-menu index="3">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>財務管理</span>
          </template>
          <el-menu-item index="/finance">單蛇損益表</el-menu-item>
          <el-menu-item index="/expenses">支出記錄</el-menu-item>
          <el-menu-item index="/finance-monthly">月度財務報表</el-menu-item>
          <el-menu-item index="/finance-yearly">年度財務報表</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/customers">
          <el-icon><User /></el-icon>
          <span>客戶資料</span>
        </el-menu-item>

<!--        訂單管理-->
        <el-menu-item index="/orders">
          <el-icon><ShoppingCart /></el-icon>
          <span>訂單管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主要內容區 -->
    <el-container>
      <el-header class="header">
        <h3>{{ currentTitle }}</h3>
        <div class="header-right">
          <span class="username">{{ authStore.displayName || authStore.username }}</span>
          <el-button type="danger" size="small" plain @click="handleLogout">登出</el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authApi } from '@/api/authApi'
import { useAuthStore } from '@/stores/auth'
import { useSnakeStore } from '@/stores/snakeStore'
import { useCustomerStore } from '@/stores/customerStore'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const snakeStore = useSnakeStore()
const customerStore = useCustomerStore()

onMounted(() => {
  snakeStore.loadAll()
  customerStore.loadAll()
})

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  return route.meta.title as string || 'Snake Keeper'
})

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('確定要登出嗎？', '登出', { type: 'warning' })
    await authApi.logout().catch(() => {})
    authStore.clearAuth()
    ElMessage.success('已登出')
    router.push('/login')
  } catch {
    // 使用者取消
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #545c64;
  overflow-y: auto;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  color: #fff;
  border-bottom: 1px solid #434a50;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
}

/* 確保選單項目與 logo 對齊 */
.sidebar :deep(.el-menu) {
  border-right: none;
}

.sidebar :deep(.el-menu-item),
.sidebar :deep(.el-sub-menu__title) {
  padding-left: 20px !important;
}

.sidebar :deep(.el-sub-menu .el-menu-item) {
  padding-left: 40px !important;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  font-size: 14px;
  color: #606266;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
