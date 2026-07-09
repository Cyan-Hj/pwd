<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { reactive, watch } from 'vue'
import { updateManagedPlayerDeposit } from '../../api/admin'
import AdminDrawerShell from './AdminDrawerShell.vue'
import AdminFormActions from './AdminFormActions.vue'

const props = defineProps<{ visible: boolean; player: Record<string, any> | null }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void; (e: 'saved'): void }>()

const form = reactive({ deposit: 0 })

watch(() => props.visible, (v) => {
  if (v && props.player) {
    form.deposit = Number(props.player.deposit || 0)
  }
})

async function save() {
  if (!props.player) return
  await updateManagedPlayerDeposit(props.player.id, form.deposit)
  ElMessage.success('押金已更新')
  emit('update:visible', false)
  emit('saved')
}
</script>

<template>
  <AdminDrawerShell :visible="visible" title="调整押金" size="380px" @update:visible="emit('update:visible', $event)">
    <p class="muted">押金将保留在平台账户，直至陪玩师离职退还。</p>
    <label class="field">
      <span>押金金额（¥）</span>
      <el-input-number v-model="form.deposit" :min="0" :precision="2" :step="100" style="width: 100%" />
    </label>
    <AdminFormActions @cancel="emit('update:visible', false)" @confirm="save" confirm-text="保存" />
  </AdminDrawerShell>
</template>
