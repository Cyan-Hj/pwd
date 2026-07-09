<script setup lang="ts">
defineProps<{ visible: boolean; row: Record<string, any> | null }>()
defineEmits<{ (e: 'update:visible', v: boolean): void }>()

const statusLabel: Record<string, string> = {
  DRAFT: '草稿', AUDITING: '审核中', APPROVED: '已通过', REJECTED: '已驳回', APPENDABLE: '可追加',
}
const submitModeLabel: Record<string, string> = { FINAL: '最终', DRAFT: '暂存', APPEND: '追加' }

function statusType(s: string) {
  return s === 'APPROVED' ? 'success' : s === 'REJECTED' ? 'danger' : s === 'AUDITING' ? 'warning' : s === 'APPENDABLE' ? 'primary' : 'info'
}
function submitModeType(s: string) {
  return s === 'FINAL' ? 'primary' : s === 'DRAFT' ? 'warning' : 'info'
}
function fmtMoney(v: any) { return `¥${Number(v || 0).toFixed(2)}` }
</script>

<template>
  <el-drawer :model-value="visible" @update:model-value="$emit('update:visible', $event)" title="订单详情" size="460px">
    <div v-if="row" class="stack-form">
      <div class="drawer-hero">
        <p class="eyebrow">SERVICE RECORD</p>
        <h3 class="drawer-hero__no">{{ row.orderNo }}</h3>
        <div class="drawer-hero__row">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel[row.status] || row.status }}</el-tag>
          <el-tag :type="submitModeType(row.submitMode)" size="small">{{ submitModeLabel[row.submitMode] || row.submitMode }}</el-tag>
          <span class="drawer-hero__amount money-cell">{{ fmtMoney(row.totalAmount) }}</span>
        </div>
      </div>
      <div class="profile-stat-card"><span class="muted">老板信息</span><strong>{{ row.bossInfo }}</strong></div>
      <div class="profile-stat-card"><span class="muted">陪玩师ID</span><strong>#{{ row.playerId }}</strong></div>
      <div class="profile-stat-card"><span class="muted">服务类型</span><strong>{{ row.serviceType }}</strong></div>
      <div class="profile-stat-card"><span class="muted">服务内容</span><strong>{{ row.serviceContent || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">服务时长</span><strong>{{ row.serviceHours }} 小时</strong></div>
      <div class="profile-stat-card"><span class="muted">开始时间</span><strong>{{ row.serviceStartTime || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">结束时间</span><strong>{{ row.serviceEndTime || '—' }}</strong></div>
      <div class="profile-stat-card"><span class="muted">驳回原因</span><strong>{{ row.rejectReason || '—' }}</strong></div>
    </div>
  </el-drawer>
</template>
