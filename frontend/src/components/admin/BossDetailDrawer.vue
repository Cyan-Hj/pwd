<script setup lang="ts">
import AdminDrawerShell from './AdminDrawerShell.vue'
import AdminStatusTag from './AdminStatusTag.vue'

const props = defineProps<{ visible: boolean; row: Record<string, any> | null }>()
defineEmits<{ (e: 'update:visible', v: boolean): void }>()

const statusLabel: Record<string, string> = { ACTIVE: '启用', DISABLED: '禁用' }
function vipType(v: string) {
  if (!v) return 'info'
  if (v === 'SVIP') return 'danger'
  if (v === 'VIP4' || v === 'VIP5') return 'warning'
  if (v === 'VIP2' || v === 'VIP3') return 'primary'
  return 'info'
}
</script>

<template>
  <AdminDrawerShell :visible="visible" title="老板详情" size="440px" @update:visible="$emit('update:visible', $event)">
    <template v-if="row">
      <div class="drawer-hero">
        <p class="eyebrow">BOSS PROFILE · b-{{ String(row.id).padStart(4, '0') }}</p>
        <h3>{{ row.nickname || '未命名老板' }}</h3>
        <div class="drawer-hero__row">
          <AdminStatusTag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" :label="statusLabel[row.status] || row.status" />
          <AdminStatusTag v-if="row.vipLevel" :type="vipType(row.vipLevel)" :label="row.vipLevel" />
          <span class="num muted">{{ row.phone }}</span>
        </div>
      </div>
      <div class="profile-stat-card"><span class="muted">客户分类</span><strong>{{ row.customerCategory || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">预存余额</span><strong>¥{{ Number(row.availableBalance || 0).toFixed(2) }}</strong></div>
      <div class="profile-stat-card"><span class="muted">累计消费</span><strong>¥{{ Number(row.totalConsumption || row.totalIncome || 0).toFixed(2) }}</strong></div>
      <div class="profile-stat-card"><span class="muted">订单数</span><strong>{{ row.totalOrders || 0 }}</strong></div>
      <div class="profile-stat-card"><span class="muted">备注</span><strong>{{ row.remark || '—' }}</strong></div>
    </template>
  </AdminDrawerShell>
</template>
