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

  function invalidate() {
    loaded.value = false
    snakes.value = []
  }

  const inStockSnakes = computed(() =>
    snakes.value.filter(s => s.status === 'IN_STOCK')
  )

  return { snakes, loaded, loading, loadAll, invalidate, inStockSnakes }
})
