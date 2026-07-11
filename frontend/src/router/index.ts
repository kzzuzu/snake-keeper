import {createRouter, createWebHistory} from 'vue-router'
import Layout from '../layout/Index.vue'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/login',
            name: 'Login',
            component: () => import('../views/auth/Login.vue'),
            meta: {public: true}
        },
        {
            path: '/',
            component: Layout,
            redirect: '/feeding',
            children: [
                {
                    path: 'snakes',
                    name: 'Snakes',
                    component: () => import('../views/snakes/SnakeIndex.vue'),
                    meta: {title: '在庫蛇隻資料'}
                },
                {
                    path: 'snakes/sick',
                    name: 'SnakesSick',
                    component: () => import('../views/snakes/SnakeSickIndex.vue'),
                    meta: {title: '生病蛇隻資料'}
                },
                {
                    path: 'snakes/sold',
                    name: 'SnakesSold',
                    component: () => import('../views/snakes/SnakeSoldIndex.vue'),
                    meta: {title: '售出蛇隻資料'}
                },
                {
                    path: 'snakes/dead',
                    name: 'SnakesDead',
                    component: () => import('../views/snakes/SnakeDeadIndex.vue'),
                    meta: {title: '死亡蛇隻資料'}
                },
                {
                    path: 'snakes/detail/:code',
                    name: 'SnakeDetail',
                    component: () => import('../views/snakes/SnakeDetail.vue'),
                    meta: {title: '蛇隻詳細資料'}
                },
                {
                    path: 'snakes/edit/:code',
                    name: 'SnakeEdit',
                    component: () => import('../views/snakes/SnakeDetailEdit.vue'),
                    meta: {title: '編輯蛇隻資料'}
                },
                {
                    path: 'feeding',
                    name: 'Feeding',
                    component: () => import('../views/feeding/FeedIndex.vue'),
                    meta: {title: '餵食狀況'}
                },
                {
                    path: 'feeding-records',
                    name: 'FeedingRecords',
                    component: () => import('../views/feeding/FeedRecords.vue'),
                    meta: {title: '餵食紀錄'}
                },
                {
                    path: 'finance',
                    name: 'Finance',
                    component: () => import('../views/finance/FinanceSnakeProfitLossIndex.vue'),
                    meta: {title: '單蛇損益表'}
                },
                {
                    path: 'finance/:code',
                    name: 'FinancePLDetail',
                    component: () => import('../views/finance/FinanceSnakeProfitLossDetail.vue'),
                    meta: {title: '單蛇損益明細'}
                },
                {
                    path: 'expenses',
                    name: 'Expenses',
                    component: () => import('../views/finance/FinanceExpensesIndex.vue'),
                    meta: {title: '支出記錄'}
                },
                {
                    path: 'finance-monthly',
                    name: 'FinanceMonthly',
                    component: () => import('../views/finance/FinanceMonthly.vue'),
                    meta: {title: '月度財務總表'}
                },
                {
                    path: 'finance-yearly',
                    name: 'FinanceYearly',
                    component: () => import('../views/finance/FinanceYearly.vue'),
                    meta: {title: '年度財務總表'}
                },
                {
                    path: 'breeding',
                    name: 'Breeding',
                    component: () => import('../views/breeding/BreedingIndex.vue'),
                    meta: {title: '交配紀錄'}
                },
                {
                    path: 'customers',
                    name: 'Customers',
                    component: () => import('../views/customers/CustomersIndex.vue'),
                    meta: {title: '客戶資料'}
                },
                {
                    path: 'customers/:id',
                    name: 'CustomerDetail',
                    component: () => import('../views/customers/CustomerDetail.vue'),
                    meta: {title: '客戶詳細資料'}
                },
                {
                    path: 'orders',
                    name: 'Orders',
                    component: () => import('../views/orders/OrdersIndex.vue'),
                    meta: {title: '訂單管理'}
                },
                {
                    path: 'orders/:id',
                    name: 'OrderDetail',
                    component: () => import('../views/orders/OrderDetail.vue'),
                    meta: {title: '訂單詳情'}
                }

            ]
        }
    ]
})

// Navigation guard：未登入時嘗試以 refresh token 恢復登入狀態，失敗才導向 /login
router.beforeEach(async (to) => {
    if (to.meta.public) return

    const { useAuthStore } = await import('@/stores/auth')
    const authStore = useAuthStore()

    if (authStore.isLoggedIn()) return

    const success = await authStore.tryRefresh()
    if (!success) {
        return { path: '/login', query: { redirect: to.fullPath } }
    }
})

export default router
