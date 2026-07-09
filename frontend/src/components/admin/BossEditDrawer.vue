<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { reactive, watch } from 'vue'
import { updateManagedBoss } from '../../api/admin'

const props = defineProps<{ visible: boolean; row: Record<string, any> | null }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void; (e: 'saved'): void }>()

const vipOptions = ['VIP1', 'VIP2', 'VIP3', 'VIP4', 'VIP5', 'SVIP']
const categoryOptions = ['普通客户', '优质客户', '大客户', '战略客户', '流失客户']
const form = reactive({ nickname: '', vipLevel: '', customerCategory: '', remark: '' })

watch(() => props.visible, (v) => {
  if (v && props.row) {
    form.nickname = props.row.nickname || ''
    form.vipLevel = props.row.vipLevel || ''
    form.customerCategory = props.row.customerCategory || ''
    form.remark = props.row.remark || ''
  }
})

async function save() {
  if (!props.row) return
  await updateManagedBoss(props.row.id, form)
  ElMessage.success('老板资料已更新')
  emit('update:visible', false)
  emit('saved')
}
</script>

<template>
  <el-drawer :model-value="visible" @update:model-value="$emit('update:visible', $event)" title="编辑老板资料" size="440px">
    <div class="stack-form">
      <label class="field"><span>姓名</span><el-input v-model="form.nickname" placeholder="姓名" /></label>
      <label class="field">
        <span>VIP 等级</span>
        <el-select v-model="form.vipLevel" placeholder="选择 VIP 等级" clearable style="width: 100%">
          <el-option v-for="v in vipOptions" :key="v" :label="v" :value="v" />
        </el-select>
      </label>
      <label class="field">
        <span>客户分类</span>
        <el-select v-model="form.customerCategory" placeholder="选择客户分类" clearable style="width: 100%">
          <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
        </el-select>
      </label>
      <label class="field">
        <span>备注</span>
        <el-input v-model="form.remark" type="textarea" :rows="4" placeholder="内部备注，不对客户展示" />
      </label>
      <div class="action-row">
        <el-button @click="$emit('update:visible', false)">取消</el-button>
        <el-button type="primary" @click="save">保存修改</el-button>
      </div>
    </div>
  </el-drawer>
</template>
