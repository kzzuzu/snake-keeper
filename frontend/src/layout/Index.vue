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
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>儀表板</span>
        </el-menu-item>

        <el-sub-menu index="1">
          <template #title>
            <el-icon><List /></el-icon>
            <span>蛇隻管理</span>
          </template>
          <el-menu-item index="/snakes">蛇基本資料</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="2">
          <template #title>
            <el-icon><Food /></el-icon>
            <span>餵食管理</span>
          </template>
          <el-menu-item index="/feeding">餵食狀況</el-menu-item>
          <el-menu-item index="/feeding-records">餵食紀錄</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="3">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>財務管理</span>
          </template>
          <el-menu-item index="/finance">損益表</el-menu-item>
          <el-menu-item index="/finance-summary">財務總表</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/breeding">
          <el-icon><Collection /></el-icon>
          <span>交配紀錄</span>
        </el-menu-item>

        <el-menu-item index="/customers">
          <el-icon><User /></el-icon>
          <span>客戶資料</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主要內容區 -->
    <el-container>
      <el-header class="header">
        <h3>{{ currentTitle }}</h3>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

// 當前選中的選單項
const activeMenu = computed(() => route.path)

// 當前頁面標題
const currentTitle = computed(() => {
  return route.meta.title as string || 'Snake Keeper'
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #545c64;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  border-bottom: 1px solid #434a50;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
