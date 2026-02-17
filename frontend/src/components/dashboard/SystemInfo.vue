<template>
  <el-card>
    <template #header>
      <span>系統資訊</span>
    </template>
    <p>歡迎使用 Snake Keeper 蛇類飼養管理系統</p>
    <p>版本：1.0.0</p>
    <p>最後更新：{{ new Date().toLocaleDateString('zh-TW') }}</p>
  </el-card>
</template>
