<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useAuthStore } from '../../store/auth'
import { usePlayerReportForm } from '../../composables/player/usePlayerReportForm'
import { getEscortItems, getServiceLevels, searchPlayers } from '../../api/player'
import { getDispatcherOptions } from '../../api/admin'
import { uploadFile } from '../../api/upload'

const authStore = useAuthStore()
const { form, totalAmount, playerAmount, submit } = usePlayerReportForm()

// ---- 字典 ----
const levels = ref<any[]>([])
const escortItems = ref<any[]>([])
const dispatcherOptions = ref<any[]>([])
const teammateOptions = ref<any[]>([])
const teammateLoading = ref(false)
const screenshotList = ref<string[]>([])
const uploading = ref(false)
const playerName = computed(() => authStore.profile?.nickname || authStore.profile?.phone || '')

onMounted(async () => {
  if (!authStore.profile) await authStore.fetchMe()
  form.playerId = authStore.profile?.id
  const [l, e, d] = await Promise.all([getServiceLevels(form.gameName), getEscortItems(form.gameName), getDispatcherOptions()])
  levels.value = (l as any).data.filter((x: any) => x.enabled !== false)
  escortItems.value = (e as any).data
  dispatcherOptions.value = (d as any).data || []
})

// ---- 事件 ----
function onLevelChange(name: string) {
  const lv = levels.value.find((x: any) => x.levelName === name)
  if (lv) form.pricePerHour = Number(lv.defaultPrice || 0)
}
function onEscortItemChange(id: number) {
  const it = escortItems.value.find((x: any) => x.id === id)
  if (it) { form.escortTotalAmount = Number(it.defaultPrice || 0); form.escortPlayerAmount = Number(it.defaultPrice || 0) }
}
let timer: any = null
function onTeammateSearch(q: string) {
  if (!q?.trim()) { teammateOptions.value = []; return }
  clearTimeout(timer)
  timer = setTimeout(async () => {
    teammateLoading.value = true
    try { teammateOptions.value = ((await searchPlayers(q.trim())) as any).data || [] } finally { teammateLoading.value = false }
  }, 300)
}

// ---- 截图 ----
async function onUpload(opt: any) {
  uploading.value = true
  try {
    const r = await uploadFile(opt.file)
    const url = (r as any)?.data?.url || (r as any)?.data
    if (url) screenshotList.value.push(url)
  } finally { uploading.value = false }
}
function onPaste(e: ClipboardEvent) {
  const items = e.clipboardData?.items
  if (!items) return
  for (let i = 0; i < items.length; i++) {
    if (items[i].type.startsWith('image/')) { e.preventDefault(); const f = items[i].getAsFile(); if (f) onUpload({ file: f }); return }
  }
}
function removeScreenshot(i: number) { screenshotList.value.splice(i, 1) }

async function doSubmit() {
  form.screenshotUrls = screenshotList.value.join(',')
  form.serviceContent = '三角洲行动服务'
  await submit()
  screenshotList.value = []
}
</script>

<template>
  <section class="panel page-section">
    <div class="section-header">
      <div>
        <p class="eyebrow">Service Report</p>
        <h2>提交报单</h2>
      </div>
      <strong class="money-cell">消费 ¥{{ totalAmount.toFixed(2) }} · 到手 ¥{{ playerAmount.toFixed(2) }}</strong>
    </div>

    <!-- ====== SECTION 1: 基本信息 ====== -->
    <div class="report-card">
      <div class="report-card__title">基本信息</div>
      <div class="form-grid">
        <label class="field"><span>游戏</span><el-select v-model="form.gameName"><el-option label="三角洲行动" value="三角洲行动" /></el-select></label>
        <label class="field"><span>派单人</span>
          <el-select v-model="form.dispatcherId" clearable placeholder="选择派单人">
            <el-option v-for="d in dispatcherOptions" :key="d.id" :label="`${d.nickname||d.phone}`" :value="d.id" />
          </el-select>
        </label>
        <label class="field"><span>老板名字</span><el-input v-model="form.bossInfo" placeholder="老板名字" /></label>
      </div>
    </div>

    <!-- ====== SECTION 2: 订单信息 ====== -->
    <div class="report-card">
      <div class="report-card__title">订单信息</div>
      <el-tabs v-model="form.orderType">
        <el-tab-pane label="陪玩单" name="COMPANION">
          <div class="form-grid">
            <label class="field"><span>服务人数</span><el-segmented v-model="form.serviceMode" :options="[{label:'单陪',value:'SOLO'},{label:'双陪',value:'DUO'}]" /></label>
            <label class="field"><span>名字</span><el-input :model-value="playerName" disabled /></label>
            <label v-if="form.serviceMode==='DUO'" class="field"><span>队友</span>
              <el-select v-model="form.teammateId" filterable remote :remote-method="onTeammateSearch" :loading="teammateLoading" clearable placeholder="搜索编号/昵称">
                <el-option v-for="t in teammateOptions" :key="t.id" :label="`${t.nickname||t.phone} (${t.playerNo||t.id})`" :value="t.id" />
              </el-select>
            </label>
          </div>
          <div class="form-grid">
            <label class="field"><span>接单等级</span><el-select v-model="form.orderLevel" filterable @change="onLevelChange"><el-option v-for="l in levels" :key="l.id" :label="`${l.levelName} · ¥${l.defaultPrice}/h`" :value="l.levelName" /></el-select></label>
            <label class="field"><span>单价 (¥/h)</span><el-input-number v-model="form.pricePerHour" :min="0" :precision="2" style="width:100%" /></label>
            <label class="field"><span>总时长 (h)</span><el-input-number v-model="form.serviceHours" :min="0.5" :precision="1" :step="0.5" style="width:100%" /></label>
            <label class="field"><span>开始时间</span><el-date-picker v-model="form.serviceStartTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" /></label>
            <label class="field"><span>结束时间</span><el-date-picker v-model="form.serviceEndTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" /></label>
          </div>
        </el-tab-pane>
        <el-tab-pane label="护航单" name="ESCORT">
          <div class="form-grid">
            <label class="field"><span>服务人数</span><el-segmented v-model="form.serviceMode" :options="[{label:'单人',value:'SOLO'},{label:'双人',value:'DUO'}]" /></label>
            <label class="field"><span>名字</span><el-input :model-value="playerName" disabled /></label>
            <label v-if="form.serviceMode==='DUO'" class="field"><span>队友</span>
              <el-select v-model="form.teammateId" filterable remote :remote-method="onTeammateSearch" :loading="teammateLoading" clearable placeholder="搜索编号/昵称">
                <el-option v-for="t in teammateOptions" :key="t.id" :label="`${t.nickname||t.phone} (${t.playerNo||t.id})`" :value="t.id" />
              </el-select>
            </label>
          </div>
          <div class="form-grid">
            <label class="field"><span>服务项目</span><el-select v-model="form.escortItemId" filterable @change="onEscortItemChange"><el-option v-for="it in escortItems" :key="it.id" :label="`${it.itemName} · ¥${it.defaultPrice}`" :value="it.id" /></el-select></label>
            <label class="field"><span>订单价格 (¥)</span><el-input-number v-model="form.escortTotalAmount" :min="0" :precision="2" style="width:100%" /></label>
            <label class="field"><span>到手金额 (¥)</span><el-input-number v-model="form.escortPlayerAmount" :min="0" :precision="2" style="width:100%" /></label>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- ====== SECTION 3: 截图 & 备注 ====== -->
    <div class="report-card">
      <div class="report-card__title">截图 & 备注</div>
      <div class="form-grid">
        <label class="field">
          <span>证明截图 *</span>
          <div class="screenshot-zone" @paste="onPaste" tabindex="0">
            <div v-if="screenshotList.length" class="screenshot-zone__list">
              <div v-for="(url, i) in screenshotList" :key="i" class="screenshot-zone__item">
                <img :src="url" />
                <span class="screenshot-zone__del" @click="removeScreenshot(i)">×</span>
              </div>
            </div>
            <div v-if="!screenshotList.length" class="screenshot-zone__hint">点击上传或 Ctrl+V 粘贴截图</div>
            <el-upload :show-file-list="false" :http-request="onUpload" accept="image/*">
              <el-button :loading="uploading" size="small">上传</el-button>
            </el-upload>
          </div>
        </label>
        <label class="field">
          <span>注意事项</span>
          <el-input v-model="form.precaution" type="textarea" :rows="3" placeholder="选填" />
        </label>
      </div>
    </div>

    <div class="report-submit">
      <el-button type="primary" size="large" @click="doSubmit">提交审核</el-button>
    </div>
  </section>
</template>

<style scoped>
/* ---- 分区卡片 ---- */
.report-card {
  background: var(--bg-panel-alt);
  border: 1px solid var(--border-hair);
  border-radius: var(--r-md);
  padding: 18px 20px;
  margin-bottom: 16px;
}
.report-card__title {
  font-family: var(--font-mono);
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--text-3);
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-hair);
}

/* ---- 截图区域 ---- */
.screenshot-zone {
  border: 2px dashed var(--border-line);
  border-radius: var(--r-md);
  padding: 12px;
  min-height: 80px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  outline: none;
  background: var(--bg-panel);
}
.screenshot-zone:focus-within { border-color: var(--vermilion); }
.screenshot-zone__list { display: flex; flex-wrap: wrap; gap: 8px; }
.screenshot-zone__item {
  position: relative;
  width: 100px; height: 100px;
  border-radius: var(--r-sm);
  overflow: hidden;
  border: 1px solid var(--border-hair);
}
.screenshot-zone__item img { width: 100%; height: 100%; object-fit: cover; }
.screenshot-zone__del {
  position: absolute; top: 2px; right: 4px;
  cursor: pointer; color: var(--clay);
  font-size: 18px; line-height: 1;
}
.screenshot-zone__hint { color: var(--text-4); font-size: 13px; padding: 6px 0; }

/* ---- submit ---- */
.report-submit {
  display: flex;
  justify-content: flex-end;
  padding-top: 4px;
}
</style>
