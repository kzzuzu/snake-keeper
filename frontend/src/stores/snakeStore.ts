import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { snakeApi, type SnakeData } from '@/api/snakeApi'

export const useSnakeStore = defineStore('snake', () => {
  const snakes = ref<SnakeData[]>([])
  const loaded = ref(false)
  const loading = ref(false)

  async function loadAll() {
    if (loaded.value || loading.value) return
    loading.value = true
    try {
      const res = await snakeApi.getAllSnakes(0, 9999)
      if (res.code === 200) {
        snakes.value = res.data.content
        loaded.value = true
      }
    } finally {
      loading.value = false
    }
  }

  // 重新向後端載入並直接替換清單（不先清空，畫面不會閃成空白）
  async function refresh() {
    loading.value = true
    try {
      const res = await snakeApi.getAllSnakes(0, 9999)
      if (res.code === 200) {
        snakes.value = res.data.content
        loaded.value = true
      }
    } finally {
      loading.value = false
    }
  }

  function invalidate() {
    loaded.value = false
    snakes.value = []
  }

  const inStockSnakes = computed(() =>
    snakes.value.filter(s => s.status === 'IN_STOCK')
  )

  return { snakes, loaded, loading, loadAll, refresh, invalidate, inStockSnakes }
})
