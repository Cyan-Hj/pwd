<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { reactive, watch } from 'vue'
import { adjustManagedBossBalance } from '../../api/admin'
import AdminDrawerShell from './AdminDrawerShell.vue'
import AdminFormActions from './AdminFormActions.vue'

const props = defineProps<{ visible: boolean; row: Record<string, any> | null }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void; (e: 'saved'): void }>()

const form = reactive({ delta: 0, kind: 'RECHARGE' as 'RECHARGE' | 'DEDUCT' })

watch(() => props.visible, (v) => {
  if (v) { form.delta = 0; form.kind = 'RECHARGE' }
})

async function save() {
  const amount = Math.abs(Number(form.delta || 0))
  if (amount <= 0) { ElMessage.warning('请填写有效金额'); return }
  if (!props.row) return
  const delta = form.kind === 'RECHARGE' ? amount : -amount
  await adjustManagedBossBalance(props.row.id, delta)
  ElMessage.success(form.kind === 'RECHARGE' ? `充值 ¥${amount.toFixed(2)} 成功` : `扣款 ¥${amount.toFixed(2)} 成功`)
  emit('update:visible', false)
  emit('saved')
}
</script>

<template>
  <AdminDrawerShell :visible="visible" title="充值 / 扣款" size="420px" @update:visible="$emit('update:visible', $event)">
    <template v-if="row">
      <div class="drawer-hero">
        <p class="eyebrow">BALANCE · b-{{ String(row.id).padStart(4, '0') }}</p>
        <h3>{{ row.nickname || '未命名老板' }}</h3>
        <div class="drawer-hero__row">
          <span class="muted">当前预存余额</span>
          <strong class="money-cell money-cell--pos">¥{{ Number(row.availableBalance || 0).toFixed(2) }}</strong>
        </div>
      </div>
      <label class="field">
        <span>操作类型</span>
        <el-segmented v-model="form.kind" :options="[{ label: '充值（增加）', value: 'RECHARGE' },{ label: '扣款（减少）', value: 'DEDUCT' }]" />
      </label>
      <label class="field">
        <span>金额（¥）</span>
        <el-input-number v-model="form.delta" :min="0" :precision="2" :step="100" style="width: 100%" />
      </label>
      <p class="muted" style="font-size: 12px">充值后老板预存余额立即增加，用于后续下单扣费；扣款需确认余额充足，否则会失败。</p>
      <AdminFormActions @cancel="$emit('update:visible', false)" @confirm="save" confirm-text="确认" />
    </template>
  </AdminDrawerShell>
</template>
