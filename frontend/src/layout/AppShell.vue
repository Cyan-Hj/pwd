<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'

interface MenuItem { label: string; path: string; code?: string }
interface MenuGroup { title: string; items: MenuItem[] }

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()

const profileMenuOpen = ref(false)

function toggleProfileMenu() {
  profileMenuOpen.value = !profileMenuOpen.value
}

function closeProfileMenu() {
  profileMenuOpen.value = false
}

// close popover on route change
watch(() => route.fullPath, () => {
  profileMenuOpen.value = false
})

const menuGroups = computed<MenuGroup[]>(() => {
  switch (authStore.profile?.role) {
    case 'ADMIN':
      return [
        {
          title: '业务',
          items: [
            { label: '陪玩展示', path: '/showcase', code: 'SHW' },
            { label: '审核中台', path: '/admin/review-hub', code: 'RVW' },
            { label: '订单管理', path: '/admin/order-management', code: 'ORD' },
          ],
        },
        {
          title: '账号',
          items: [
            { label: '陪玩管理', path: '/admin/player-management', code: 'PLY' },
            { label: '老板管理', path: '/admin/boss-management', code: 'BOS' },
            { label: '客服管理', path: '/admin/customer-service-management', code: 'CSR' },
          ],
        },
        {
          title: '财务',
          items: [
            { label: '财务展示', path: '/admin/finance-display', code: 'FIN' },
            { label: '提现审核', path: '/admin/withdraw-review-hub', code: 'WDL' },
          ],
        },
        {
          title: '系统',
          items: [
            { label: '平台设置', path: '/admin/platform-settings', code: 'CFG' },
            { label: '操作日志', path: '/admin/operation-logs', code: 'LOG' },
          ],
        },
      ]
    case 'CUSTOMER_SERVICE':
      return [
        {
          title: '业务',
          items: [
            { label: '陪玩展示', path: '/showcase', code: 'SHW' },
            { label: '审核中台', path: '/admin/review-hub', code: 'RVW' },
            { label: '订单管理', path: '/admin/order-management', code: 'ORD' },
            { label: '财务展示', path: '/admin/finance-display', code: 'FIN' },
          ],
        },
      ]
    case 'PLAYER':
      return [
        {
          title: '业务',
          items: [
            { label: '提交报单', path: '/player/report', code: 'RPT' },
            { label: '我的报单', path: '/player/records', code: 'REC' },
          ],
        },
        {
          title: '财务',
          items: [
            { label: '我的收入', path: '/player/income', code: 'INC' },
            { label: '申请提现', path: '/player/withdraw', code: 'WDL' },
          ],
        },
        {
          title: '资料',
          items: [
            { label: '资料管理', path: '/player/profile', code: 'PRO' },
          ],
        },
      ]
    case 'BOSS':
      return [
        {
          title: '发现',
          items: [
            { label: '陪玩展示', path: '/showcase', code: 'SHW' },
            { label: '我的订单', path: '/boss/orders', code: 'ORD' },
          ],
        },
      ]
    default:
      return []
  }
})

const roleLabel = computed(() => {
  switch (authStore.profile?.role) {
    case 'ADMIN': return '管理员'
    case 'CUSTOMER_SERVICE': return '客服'
    case 'PLAYER': return '陪玩师'
    case 'BOSS': return '老板'
    default: return '访客'
  }
})

function goProfile() { router.push('/profile-center') }
function logout() {
  authStore.logout()
  router.push('/login')
}

const avatarLetter = computed(() => (authStore.profile?.nickname || authStore.profile?.phone || '?').slice(0, 1).toUpperCase())

const now = new Date()
const dateLabel = `${now.getFullYear()}.${String(now.getMonth() + 1).padStart(2, '0')}.${String(now.getDate()).padStart(2, '0')}`
</script>

<template>
  <div class="shell">
    <aside class="shell__nav">
      <div class="shell__brand">
        <p>Playmate · Ops</p>
        <h1>陪玩管理终端</h1>
      </div>

      <nav class="shell__menu-groups">
        <div v-for="group in menuGroups" :key="group.title" class="shell__menu-group">
          <div class="shell__menu-title">
            <span>{{ group.title }}</span>
            <em>{{ String(group.items.length).padStart(2, '0') }}</em>
          </div>
          <div class="shell__menu">
            <RouterLink
              v-for="item in group.items"
              :key="item.path"
              :to="item.path"
              class="shell__link"
            >
              <span class="shell__link-label">{{ item.label }}</span>
              <span v-if="item.code" class="shell__link-code">{{ item.code }}</span>
            </RouterLink>
          </div>
        </div>
      </nav>

      <div class="shell__profile" v-if="authStore.profile">
        <div class="shell__date">
          <span>{{ dateLabel }}</span>
          <em>UTC+08 · 在线</em>
        </div>

        <div class="profile-popover-wrap">
          <button class="profile-avatar-btn" @click="toggleProfileMenu">
            <span class="profile-avatar-btn__letter">{{ avatarLetter }}</span>
            <div class="profile-avatar-btn__info">
              <strong>{{ authStore.profile.nickname || authStore.profile.phone }}</strong>
              <span class="muted">{{ roleLabel }}</span>
            </div>
            <span class="profile-avatar-btn__chevron" :class="{ open: profileMenuOpen }">▾</span>
          </button>

          <div class="profile-popover" v-show="profileMenuOpen">
            <button class="profile-popover__item" @click="goProfile(); closeProfileMenu()">
              <span class="profile-popover__icon">👤</span>
              <span>个人信息</span>
            </button>
            <button class="profile-popover__item profile-popover__item--danger" @click="logout()">
              <span class="profile-popover__icon">⏻</span>
              <span>退出登录</span>
            </button>
          </div>
        </div>
      </div>
    </aside>

    <main class="shell__main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.shell__menu-groups {
  display: grid;
  gap: 18px;
  position: relative;
  z-index: 1;
  overflow-y: auto;
  padding-right: 4px;
  margin-right: -4px;
}
.shell__menu-groups::-webkit-scrollbar { width: 3px; }
.shell__menu-groups::-webkit-scrollbar-thumb { background: rgba(255, 255, 255, 0.08); border-radius: 2px; }

.shell__menu-group { display: grid; gap: 4px; }

.shell__menu-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 12px 6px;
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 10px;
  letter-spacing: 0.24em;
  text-transform: uppercase;
  color: rgba(200, 150, 58, 0.9);
}
.shell__menu-title em {
  font-style: normal;
  color: rgba(255, 255, 255, 0.25);
  font-size: 9.5px;
}

.shell__link { display: flex; justify-content: space-between; align-items: center; }

.shell__link-label { flex: 1; }

.shell__link-code {
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 9.5px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.28);
  font-weight: 500;
  transition: color 220ms ease;
}
.shell__link:hover .shell__link-code { color: rgba(200, 150, 58, 0.8); }
.shell__link.router-link-active .shell__link-code {
  color: rgba(255, 255, 255, 0.55);
}

.shell__date {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 10.5px;
  color: rgba(255, 255, 255, 0.45);
  letter-spacing: 0.08em;
  border: 1px dashed rgba(255, 255, 255, 0.08);
  border-radius: 6px;
  margin-bottom: 4px;
}
.shell__date em {
  font-style: normal;
  font-size: 9.5px;
  color: rgba(74, 200, 130, 0.75);
  letter-spacing: 0.12em;
}
.shell__date em::before {
  content: '● ';
  color: rgba(92, 154, 109, 1);
}

/* ---- profile popover ---- */
.profile-popover-wrap {
  position: relative;
}

.profile-avatar-btn__chevron {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.35);
  transition: transform 220ms ease;
  margin-left: auto;
}
.profile-avatar-btn__chevron.open {
  transform: rotate(180deg);
}

.profile-popover {
  position: absolute;
  bottom: calc(100% + 6px);
  left: 0;
  right: 0;
  background: var(--ink-900);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--r-md);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5);
  overflow: hidden;
  z-index: 20;
  animation: popoverIn 180ms ease;
}

@keyframes popoverIn {
  from { opacity: 0; transform: translateY(4px); }
  to   { opacity: 1; transform: translateY(0); }
}

.profile-popover__item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 14px;
  border: none;
  background: transparent;
  color: var(--ink-200);
  font-size: 13px;
  cursor: pointer;
  transition: all 160ms ease;
  text-align: left;
  font-family: inherit;
}
.profile-popover__item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--paper-50);
}
.profile-popover__item--danger:hover {
  background: rgba(217, 74, 42, 0.15);
  color: var(--vermilion);
}

.profile-popover__icon {
  font-size: 14px;
  width: 20px;
  text-align: center;
  flex-shrink: 0;
}
</style>
