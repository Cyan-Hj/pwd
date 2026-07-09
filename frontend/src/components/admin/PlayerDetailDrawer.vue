<script setup lang="ts">
import AdminDrawerShell from './AdminDrawerShell.vue'
import AdminStatusTag from './AdminStatusTag.vue'

const props = defineProps<{ visible: boolean; player: Record<string, any> | null }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void }>()

const statusLabel: Record<string, string> = { PENDING: '待审核', ACTIVE: '启用', DISABLED: '禁用' }
function statusType(s: string) { return s === 'ACTIVE' ? 'success' : s === 'PENDING' ? 'warning' : 'danger' }
</script>

<template>
  <AdminDrawerShell :visible="visible" title="陪玩详情" size="440px" @update:visible="emit('update:visible', $event)">
    <template v-if="player">
      <div class="drawer-hero">
        <p class="eyebrow">PLAYER PROFILE · p-{{ String(player.id).padStart(4, '0') }}</p>
        <h3>{{ player.nickname || '未命名服务者' }}</h3>
        <div class="drawer-hero__row">
          <AdminStatusTag :type="statusType(player.status)" :label="statusLabel[player.status] || player.status" />
          <span class="num muted">{{ player.phone }}</span>
        </div>
      </div>
      <div class="profile-stat-card"><span class="muted">等级</span><strong>{{ player.levelName || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">单价</span><strong>{{ player.pricePerHour ? '¥' + Number(player.pricePerHour).toFixed(2) + '/h' : '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">累计收入</span><strong>¥{{ Number(player.totalIncome || 0).toFixed(2) }}</strong></div>
      <div class="profile-stat-card"><span class="muted">可提现</span><strong>¥{{ Number(player.availableBalance || 0).toFixed(2) }}</strong></div>
      <div class="profile-stat-card"><span class="muted">押金</span><strong>¥{{ Number(player.deposit || 0).toFixed(2) }}</strong></div>
      <div class="profile-stat-card"><span class="muted">性别</span><strong>{{ player.gender || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">个人介绍</span><strong>{{ player.bio || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">累计单数</span><strong>{{ player.totalOrders || 0 }}</strong></div>
      <div class="profile-stat-card"><span class="muted">评分</span><strong>{{ player.rating || 0 }} ★</strong></div>
    </template>
  </AdminDrawerShell>
</template>
