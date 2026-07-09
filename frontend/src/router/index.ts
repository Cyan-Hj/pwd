import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../store/auth'

const LoginPage = () => import('../views/auth/LoginPage.vue')
const AppShell = () => import('../layout/AppShell.vue')
const AdminDashboard = () => import('../views/admin/AdminDashboard.vue')
const FinanceStatsPage = () => import('../views/admin/FinanceStatsPage.vue')
const WithdrawalReviewPage = () => import('../views/admin/WithdrawalReviewPage.vue')
const PlatformSettingsPage = () => import('../views/admin/PlatformSettingsPage.vue')
const ConfigDictionaryPage = () => import('../views/admin/ConfigDictionaryPage.vue')
const OperationLogPage = () => import('../views/admin/OperationLogPage.vue')
const OrderManagementPage = () => import('../views/admin/OrderManagementPage.vue')
const PlayerManagementPage = () => import('../views/admin/PlayerManagementPage.vue')
const BossManagementPage = () => import('../views/admin/BossManagementPage.vue')
const CustomerServiceManagementPage = () => import('../views/admin/CustomerServiceManagementPage.vue')
const PlayerProfilePage = () => import('../views/player/PlayerProfilePage.vue')
const PlayerVoicePage = () => import('../views/player/PlayerVoicePage.vue')
const PlayerPhotoPage = () => import('../views/player/PlayerPhotoPage.vue')
const PlayerReviewPage = () => import('../views/player/PlayerReviewPage.vue')
const PlayerReportPage = () => import('../views/player/PlayerReportPage.vue')
const PlayerRecordsPage = () => import('../views/player/PlayerRecordsPage.vue')
const PlayerIncomePage = () => import('../views/player/PlayerIncomePage.vue')
const PlayerWithdrawPage = () => import('../views/player/PlayerWithdrawPage.vue')
const BossDiscoveryPage = () => import('../views/boss/BossDiscoveryPage.vue')
const BossDiscoveryDetailPage = () => import('../views/boss/BossDiscoveryDetailPage.vue')
const BossOrdersPage = () => import('../views/boss/BossOrdersPage.vue')
const ProfileCenterPage = () => import('../views/common/ProfileCenterPage.vue')

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginPage },
    {
      path: '/',
      component: AppShell,
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/showcase' },
        { path: 'showcase', name: 'showcase', component: BossDiscoveryPage, meta: { roles: ['BOSS', 'CUSTOMER_SERVICE', 'ADMIN'] } },
        { path: 'showcase/:id', name: 'showcase-detail', component: BossDiscoveryDetailPage, meta: { roles: ['BOSS', 'CUSTOMER_SERVICE', 'ADMIN'] } },

        { path: 'admin', redirect: '/admin/review-hub' },
        { path: 'admin/platform', redirect: '/admin/platform-settings' },
        { path: 'admin/finance', redirect: '/admin/finance-display' },
        { path: 'admin/withdrawals', redirect: '/admin/withdraw-review-hub' },
        { path: 'admin/dictionaries', redirect: '/admin/platform-settings/dictionaries' },
        { path: 'boss/discovery', redirect: '/showcase' },
        { path: 'boss/discovery/:id', redirect: (to) => `/showcase/${to.params.id}` },

        { path: 'admin/review-hub', name: 'admin-review-hub', component: AdminDashboard, meta: { roles: ['ADMIN', 'CUSTOMER_SERVICE'] } },
        { path: 'admin/order-management', name: 'admin-order-management', component: OrderManagementPage, meta: { roles: ['ADMIN', 'CUSTOMER_SERVICE'] } },
        { path: 'admin/player-management', name: 'admin-player-management', component: PlayerManagementPage, meta: { roles: ['ADMIN', 'CUSTOMER_SERVICE'] } },
        { path: 'admin/boss-management', name: 'admin-boss-management', component: BossManagementPage, meta: { roles: ['ADMIN'] } },
        { path: 'admin/customer-service-management', name: 'admin-customer-service-management', component: CustomerServiceManagementPage, meta: { roles: ['ADMIN'] } },
        { path: 'admin/finance-display', name: 'admin-finance-display', component: FinanceStatsPage, meta: { roles: ['ADMIN', 'CUSTOMER_SERVICE'] } },
        { path: 'admin/withdraw-review-hub', name: 'admin-withdraw-review-hub', component: WithdrawalReviewPage, meta: { roles: ['ADMIN'] } },
        { path: 'admin/platform-settings', name: 'admin-platform-settings', component: PlatformSettingsPage, meta: { roles: ['ADMIN'] } },
        { path: 'admin/platform-settings/dictionaries', name: 'admin-dictionaries', component: ConfigDictionaryPage, meta: { roles: ['ADMIN'] } },
        { path: 'admin/operation-logs', name: 'admin-operation-logs', component: OperationLogPage, meta: { roles: ['ADMIN'] } },
        { path: 'profile-center', name: 'profile-center', component: ProfileCenterPage, meta: { roles: ['BOSS', 'PLAYER', 'CUSTOMER_SERVICE', 'ADMIN'] } },
        { path: 'player/profile', name: 'player-profile', component: PlayerProfilePage, meta: { roles: ['PLAYER'] } },
        { path: 'player/voices', name: 'player-voices', component: PlayerVoicePage, meta: { roles: ['PLAYER'] } },
        { path: 'player/photos', name: 'player-photos', component: PlayerPhotoPage, meta: { roles: ['PLAYER'] } },
        { path: 'player/reviews', name: 'player-reviews', component: PlayerReviewPage, meta: { roles: ['PLAYER'] } },
        { path: 'player/report', name: 'player-report', component: PlayerReportPage, meta: { roles: ['PLAYER', 'CUSTOMER_SERVICE'] } },
        { path: 'player/records', name: 'player-records', component: PlayerRecordsPage, meta: { roles: ['PLAYER'] } },
        { path: 'player/income', name: 'player-income', component: PlayerIncomePage, meta: { roles: ['PLAYER'] } },
        { path: 'player/withdraw', name: 'player-withdraw', component: PlayerWithdrawPage, meta: { roles: ['PLAYER'] } },
        { path: 'boss/orders', name: 'boss-orders', component: BossOrdersPage, meta: { roles: ['BOSS'] } },
      ],
    },
  ],
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()

  if (to.path !== '/login') {
    if (!authStore.isLoggedIn) {
      return '/login'
    }

    if (!authStore.profile) {
      try {
        await authStore.fetchMe()
      } catch {
        authStore.logout()
        return '/login'
      }
    }

    const roles = to.meta.roles as string[] | undefined
    if (roles?.length && authStore.profile && !roles.includes(authStore.profile.role)) {
      return authStore.defaultRoute()
    }
  }

  if (to.path === '/login' && authStore.isLoggedIn) {
    if (!authStore.profile) {
      try {
        await authStore.fetchMe()
      } catch {
        authStore.logout()
        return true
      }
    }
    return authStore.defaultRoute()
  }

  return true
})

export default router
