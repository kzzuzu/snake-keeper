<template>
  <el-card>
    <template #header>
      <span>快速連結</span>
    </template>
    <el-space direction="vertical" :size="10" class="quick-links">
      <router-link v-for="link in links" :key="link.to" :to="link.to">
        <el-button :type="link.type" plain class="quick-link-btn">{{ link.label }}</el-button>
      </router-link>
    </el-space>
  </el-card>
</template>

<script setup lang="ts">
const links = [
  { to: '/snakes', type: 'primary' as const, label: '管理蛇基本資料' },
  { to: '/feeding', type: 'success' as const, label: '查看今日餵食' },
  { to: '/breeding', type: 'warning' as const, label: '記錄交配' },
]
</script>

<style scoped>
a {
  text-decoration: none;
}

.quick-links {
  width: 100%;
}

.quick-link-btn {
  width: 100%;
  min-width: 200px;
}
</style>
