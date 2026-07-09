<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { reactive, watch } from 'vue'
import { updateManagedPlayer } from '../../api/admin'

const props = defineProps<{ visible: boolean; player: Record<string, any> | null; levels: Record<string, any>[] }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void; (e: 'saved'): void }>()

const form = reactive({ nickname: '', gender: '', bio: '', serviceRegion: '', serviceTags: '', availableHours: '', levelName: '', pricePerHour: 0 })

watch(() => props.visible, (v) => {
  if (v && props.player) {
    const p = props.player
    form.nickname = p.nickname || ''
    form.gender = p.gender || ''
    form.bio = p.bio || ''
    form.serviceRegion = p.serviceRegion || ''
    form.serviceTags = p.serviceTags || ''
    form.availableHours = p.availableHours || ''
    form.levelName = p.levelName || ''
    form.pricePerHour = Number(p.pricePerHour || 0)
  }
})

function onLevelChange(name: string) {
  const hit = props.levels.find(l => l.levelName === name)
  if (hit && Number(form.pricePerHour || 0) === 0) {
    form.pricePerHour = Number(hit.defaultPrice || 0)
  }
}

async function save() {
  if (!props.player) return
  await updateManagedPlayer(props.player.id, form)
  ElMessage.success('陪玩资料已更新')
  emit('update:visible', false)
  emit('saved')
}
</script>

<template>
  <el-drawer :model-value="visible" @update:model-value="emit('update:visible', $event)" title="编辑陪玩资料" size="480px">
    <div class="stack-form">
      <label class="field"><span>昵称</span><el-input v-model="form.nickname" placeholder="昵称" /></label>
      <label class="field">
        <span>性别</span>
        <el-select v-model="form.gender" placeholder="选择性别" clearable style="width: 100%">
          <el-option label="男" value="男" />
          <el-option label="女" value="女" />
          <el-option label="保密" value="保密" />
        </el-select>
      </label>
      <div class="field-row">
        <label class="field">
          <span>陪玩等级</span>
          <el-select v-model="form.levelName" placeholder="选择等级" clearable style="width: 100%" @change="onLevelChange">
            <el-option v-for="l in levels" :key="l.id" :label="l.levelName" :value="l.levelName" />
          </el-select>
        </label>
        <label class="field">
          <span>时薪（¥/小时）</span>
          <el-input-number v-model="form.pricePerHour" :min="0" :precision="2" :step="10" style="width: 100%" />
        </label>
      </div>
      <label class="field"><span>服务区域</span><el-input v-model="form.serviceRegion" placeholder="例：全国 / 华东 / 上海" /></label>
      <label class="field"><span>服务标签</span><el-input v-model="form.serviceTags" placeholder="逗号分隔，例：王者荣耀,和平精英,王者荣耀陪打" /></label>
      <label class="field"><span>可接时间</span><el-input v-model="form.availableHours" placeholder="例：19:00-24:00 / 全天" /></label>
      <label class="field"><span>个人介绍</span><el-input v-model="form.bio" type="textarea" :rows="4" placeholder="个人介绍" /></label>
      <div class="action-row">
        <el-button @click="emit('update:visible', false)">取消</el-button>
        <el-button type="primary" @click="save">保存修改</el-button>
      </div>
    </div>
  </el-drawer>
</template>
