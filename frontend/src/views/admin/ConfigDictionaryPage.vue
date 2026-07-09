<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, ref } from 'vue'

import { getLevels, getReviewTags, getServiceTypes, saveLevel, saveReviewTag, saveServiceType } from '../../api/boss'

const levels = ref<any[]>([])
const serviceTypes = ref<any[]>([])
const reviewTags = ref<any[]>([])
const levelDrawer = ref(false)
const typeDrawer = ref(false)
const tagDrawer = ref(false)
const editingLevelId = ref<number | undefined>()
const editingTypeId = ref<number | undefined>()
const editingTagId = ref<number | undefined>()

const levelForm = { levelName: '', defaultPrice: 0, icon: '', sortOrder: 1, enabled: true }
const typeForm = { typeName: '', sortOrder: 1, enabled: true }
const tagForm = { tagName: '', sortOrder: 1, enabled: true }

const lf = ref({ ...levelForm })
const tf = ref({ ...typeForm })
const rgf = ref({ ...tagForm })

async function loadData() {
  const [levelResp, typeResp, tagResp] = await Promise.all([getLevels(), getServiceTypes(), getReviewTags()])
  levels.value = levelResp.data
  serviceTypes.value = typeResp.data
  reviewTags.value = tagResp.data
}

function openLevel(row?: any) {
  editingLevelId.value = row?.id
  lf.value = row ? { levelName: row.levelName, defaultPrice: Number(row.defaultPrice || 0), icon: row.icon || '', sortOrder: row.sortOrder || 1, enabled: row.enabled !== false } : { ...levelForm }
  levelDrawer.value = true
}
function openType(row?: any) {
  editingTypeId.value = row?.id
  tf.value = row ? { typeName: row.typeName, sortOrder: row.sortOrder || 1, enabled: row.enabled !== false } : { ...typeForm }
  typeDrawer.value = true
}
function openTag(row?: any) {
  editingTagId.value = row?.id
  rgf.value = row ? { tagName: row.tagName, sortOrder: row.sortOrder || 1, enabled: row.enabled !== false } : { ...tagForm }
  tagDrawer.value = true
}

async function submitLevel() {
  if (!lf.value.levelName.trim()) { ElMessage.warning('等级名称不能为空'); return }
  await saveLevel({ ...lf.value, levelName: lf.value.levelName.trim() }, editingLevelId.value)
  ElMessage.success(editingLevelId.value ? '等级已更新' : '等级已新增')
  levelDrawer.value = false
  await loadData()
}
async function submitType() {
  if (!tf.value.typeName.trim()) { ElMessage.warning('服务类型不能为空'); return }
  await saveServiceType({ ...tf.value, typeName: tf.value.typeName.trim() }, editingTypeId.value)
  ElMessage.success(editingTypeId.value ? '服务类型已更新' : '服务类型已新增')
  typeDrawer.value = false
  await loadData()
}
async function submitTag() {
  if (!rgf.value.tagName.trim()) { ElMessage.warning('评价标签不能为空'); return }
  await saveReviewTag({ ...rgf.value, tagName: rgf.value.tagName.trim() }, editingTagId.value)
  ElMessage.success(editingTagId.value ? '评价标签已更新' : '评价标签已新增')
  tagDrawer.value = false
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="panel page-section admin-page-shell">
    <header class="admin-page-shell__header">
      <div>
        <p class="eyebrow">Platform Settings</p>
        <h2>配置字典</h2>
        <p class="muted">维护服务等级、服务类型与评价标签；支持新增和编辑已有项。</p>
      </div>
    </header>

    <div class="page-grid page-grid--admin">
      <section class="panel page-section">
        <div class="section-header"><div><h3>等级管理</h3></div>
          <el-button type="primary" size="small" @click="openLevel()">新增</el-button></div>
        <div class="admin-table-wrap">
          <el-table :data="levels" stripe table-layout="fixed" size="small">
            <el-table-column prop="levelName" label="名称" min-width="120" />
            <el-table-column label="默认价格" width="120"><template #default="{ row }">¥{{ Number(row.defaultPrice || 0).toFixed(2) }}</template></el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="70" />
            <el-table-column label="启用" width="80"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" size="small">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
            <el-table-column label="操作" width="90"><template #default="{ row }"><el-button link type="primary" size="small" @click="openLevel(row)">编辑</el-button></template></el-table-column>
          </el-table>
        </div>
      </section>

      <section class="panel page-section">
        <div class="section-header"><div><h3>服务类型管理</h3></div>
          <el-button type="primary" size="small" @click="openType()">新增</el-button></div>
        <div class="admin-table-wrap">
          <el-table :data="serviceTypes" stripe table-layout="fixed" size="small">
            <el-table-column prop="typeName" label="服务类型" min-width="160" />
            <el-table-column prop="sortOrder" label="排序" width="70" />
            <el-table-column label="启用" width="80"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" size="small">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
            <el-table-column label="操作" width="90"><template #default="{ row }"><el-button link type="primary" size="small" @click="openType(row)">编辑</el-button></template></el-table-column>
          </el-table>
        </div>
      </section>

      <section class="panel page-section page-section--full">
        <div class="section-header"><div><h3>评价标签管理</h3></div>
          <el-button type="primary" size="small" @click="openTag()">新增</el-button></div>
        <div class="admin-table-wrap">
          <el-table :data="reviewTags" stripe table-layout="fixed" size="small">
            <el-table-column prop="tagName" label="标签名称" min-width="200" />
            <el-table-column prop="sortOrder" label="排序" width="70" />
            <el-table-column label="启用" width="80"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" size="small">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
            <el-table-column label="操作" width="90"><template #default="{ row }"><el-button link type="primary" size="small" @click="openTag(row)">编辑</el-button></template></el-table-column>
          </el-table>
        </div>
      </section>
    </div>

    <el-drawer v-model="levelDrawer" :title="editingLevelId ? '编辑等级' : '新增等级'" size="420px">
      <div class="stack-form">
        <label class="field"><span>等级名称</span><el-input v-model="lf.levelName" placeholder="等级名称" /></label>
        <label class="field"><span>默认价格</span><el-input-number v-model="lf.defaultPrice" :min="0" :precision="2" style="width: 100%" /></label>
        <label class="field"><span>图标 URL</span><el-input v-model="lf.icon" placeholder="图标 URL" /></label>
        <label class="field"><span>排序</span><el-input-number v-model="lf.sortOrder" :min="1" style="width: 100%" /></label>
        <label class="field"><span>是否启用</span><el-switch v-model="lf.enabled" /></label>
        <el-button type="primary" @click="submitLevel">保存</el-button>
      </div>
    </el-drawer>
    <el-drawer v-model="typeDrawer" :title="editingTypeId ? '编辑服务类型' : '新增服务类型'" size="420px">
      <div class="stack-form">
        <label class="field"><span>服务类型名称</span><el-input v-model="tf.typeName" placeholder="服务类型名称" /></label>
        <label class="field"><span>排序</span><el-input-number v-model="tf.sortOrder" :min="1" style="width: 100%" /></label>
        <label class="field"><span>是否启用</span><el-switch v-model="tf.enabled" /></label>
        <el-button type="primary" @click="submitType">保存</el-button>
      </div>
    </el-drawer>
    <el-drawer v-model="tagDrawer" :title="editingTagId ? '编辑评价标签' : '新增评价标签'" size="420px">
      <div class="stack-form">
        <label class="field"><span>评价标签名称</span><el-input v-model="rgf.tagName" placeholder="评价标签名称" /></label>
        <label class="field"><span>排序</span><el-input-number v-model="rgf.sortOrder" :min="1" style="width: 100%" /></label>
        <label class="field"><span>是否启用</span><el-switch v-model="rgf.enabled" /></label>
        <el-button type="primary" @click="submitTag">保存</el-button>
      </div>
    </el-drawer>
  </section>
</template>
