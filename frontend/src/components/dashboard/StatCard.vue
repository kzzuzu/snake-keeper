<template>
  <el-card shadow="hover">
    <div class="stat-card">
      <el-icon class="stat-icon" :size="40" :color="iconColor">
        <component :is="icon" />
      </el-icon>
      <div class="stat-content">
        <h3>{{ title }}</h3>
        <p class="stat-number">{{ value }}</p>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import type { Component } from 'vue'

defineProps<{
  icon: Component
  iconColor: string
  title: string
  value: number
}>()
</script>

<style scoped>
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
</style>
