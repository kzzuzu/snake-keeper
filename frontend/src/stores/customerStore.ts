import { ref } from 'vue'
import { defineStore } from 'pinia'
import { customerApi, type CustomerData } from '@/api/customerApi'

export const useCustomerStore = defineStore('customer', () => {
  const customers = ref<CustomerData[]>([])
  const loaded = ref(false)
  const loading = ref(false)

  async function loadAll() {
    if (loaded.value || loading.value) return
    loading.value = true
    try {
      const res = await customerApi.getAllCustomers(0, 9999)
      if (res.code === 200) {
        customers.value = res.data.content
        loaded.value = true
      }
    } finally {
      loading.value = false
    }
  }

  function invalidate() {
    loaded.value = false
    customers.value = []
  }

  return { customers, loaded, loading, loadAll, invalidate }
})
