import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Index.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/Dashboard.vue'),
          meta: { title: '儀表板' }
        },
        {
          path: 'snakes',
          name: 'Snakes',
          component: () => import('../views/snakes/Index.vue'),
          meta: { title: '蛇基本資料' }
        },
        {
          path: 'feeding',
          name: 'Feeding',
          component: () => import('../views/feeding/Index.vue'),
          meta: { title: '餵食狀況' }
        },
        {
          path: 'feeding-records',
          name: 'FeedingRecords',
          component: () => import('../views/feeding/Records.vue'),
          meta: { title: '餵食紀錄' }
        },
        {
          path: 'finance',
          name: 'Finance',
          component: () => import('../views/finance/Index.vue'),
          meta: { title: '損益表' }
        },
        {
          path: 'finance-summary',
          name: 'FinanceSummary',
          component: () => import('../views/finance/Summary.vue'),
          meta: { title: '財務總表' }
        },
        {
          path: 'breeding',
          name: 'Breeding',
          component: () => import('../views/breeding/Index.vue'),
          meta: { title: '交配紀錄' }
        },
        {
          path: 'customers',
          name: 'Customers',
          component: () => import('../views/customers/Index.vue'),
          meta: { title: '客戶資料' }
        }
      ]
    }
  ]
})

export default router
