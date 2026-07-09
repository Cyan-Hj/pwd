<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import { auditServiceRecord, batchAuditServiceRecords, getPendingServiceRecords } from '../../api/report'

const pendingRecords = ref<any[]>([])
const selectedIds = ref<number[]>([])
const rejectDrawer = ref(false)
const rejectId = ref<number | null>(null)
const rejectForm = reactive({ reason: '' })
const loading = ref(false)
const keyword = ref('')
const modeFilter = ref('')

const modeLabel: Record<string, string> = {
  FINAL: '最终',
  DRAFT: '暂存',
  APPEND: '追加',
}

const filteredRecords = computed(() => {
  let list = pendingRecords.value
  if (modeFilter.value) list = list.filter(r => r.submitMode === modeFilter.value)
  const text = keyword.value.trim().toLowerCase()
  if (text) {
    list = list.filter(r =>
      (r.orderNo || '').toLowerCase().includes(text) ||
      (r.bossInfo || '').toLowerCase().includes(text) ||
      (r.serviceType || '').toLowerCase().includes(text),
    )
  }
  return list
})

const pendingAmount = computed(() =>
  pendingRecords.value.reduce((sum, r) => sum + Number(r.totalAmount || 0), 0),
)
const selectedAmount = computed(() =>
  pendingRecords.value.filter(r => selectedIds.value.includes(r.id))
    .reduce((sum, r) => sum + Number(r.totalAmount || 0), 0),
)

async function loadData() {
  loading.value = true
  try {
    pendingRecords.value = (await getPendingServiceRecords()).data
  } finally {
    loading.value = false
  }
}

async function approveRecord(id: number) {
  await auditServiceRecord(id, { approved: true, rejectReason: '' })
  ElMessage.success('审核通过')
  await loadData()
}
function openReject(id: number) {
  rejectId.value = id
  rejectForm.reason = ''
  rejectDrawer.value = true
}
async function submitReject() {
  await auditServiceRecord(rejectId.value!, { approved: false, rejectReason: rejectForm.reason })
  ElMessage.success('已驳回')
  rejectDrawer.value = false
  await loadData()
}
async function batchApprove() {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先勾选待审核报单')
    return
  }
  await batchAuditServiceRecords(selectedIds.value)
  ElMessage.success('批量审核完成')
  selectedIds.value = []
  await loadData()
}
function handleSelectionChange(rows: any[]) {
  selectedIds.value = rows.map((r: any) => r.id)
}

onMounted(loadData)
</script>

<template>
  <AdminPageShell
    title="审核中台"
    subtitle="集中处理服务报单审核，通过后自动进入结算池；驳回单据保留驳回理由便于跟进。"
    eyebrow="Review Hub · 报单审核"
    index="02 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
      <el-button type="primary" @click="batchApprove">
        批量通过
        <span v-if="selectedIds.length" class="btn-badge">{{ selectedIds.length }}</span>
      </el-button>
    </template>

    <template #kpi>
      <div class="kpi-bar">
        <article class="stat-card">
          <p class="eyebrow">PENDING · 待审报单</p>
          <h2 class="num">{{ pendingRecords.length }}</h2>
          <p class="stat-card__foot"><span class="pulse-dot"></span>等待处理</p>
        </article>
        <article class="stat-card">
          <p class="eyebrow">AMOUNT · 待结算金额</p>
          <h2 class="num">¥{{ pendingAmount.toFixed(2) }}</h2>
          <p class="stat-card__foot">审核通过后进入结算池</p>
        </article>
        <article class="stat-card">
          <p class="eyebrow">SELECTED · 当前勾选</p>
          <h2 class="num">{{ selectedIds.length }}</h2>
          <p class="stat-card__foot">
            <span v-if="selectedIds.length" class="pulse-dot pulse-dot--sel"></span>
            {{ selectedIds.length ? `合计 ¥${selectedAmount.toFixed(2)}` : '未勾选' }}
          </p>
        </article>
        <article class="stat-card">
          <p class="eyebrow">SLA · 平均响应</p>
          <h2 class="num">— h</h2>
          <p class="stat-card__foot">当前批次响应时间</p>
        </article>
      </div>
    </template>

    <template #filters>
      <div class="admin-toolbar">
        <div class="toolbar__group">
          <el-input v-model="keyword" placeholder="搜索单号、老板或服务类型" clearable style="width: 280px" />
          <el-select v-model="modeFilter" placeholder="按提交模式筛选" clearable style="width: 160px">
            <el-option v-for="(v, k) in modeLabel" :key="k" :label="v" :value="k" />
          </el-select>
        </div>
        <div class="toolbar__meta">
          <span class="muted">显示 <strong>{{ filteredRecords.length }}</strong> / {{ pendingRecords.length }}</span>
        </div>
      </div>
    </template>

    <div class="admin-table-wrap" v-loading="loading">
      <el-table :data="filteredRecords" table-layout="fixed" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="42" />
        <el-table-column prop="orderNo" label="报单单号" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="id-cell">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column prop="bossInfo" label="老板" min-width="160" show-overflow-tooltip />
        <el-table-column prop="playerId" label="陪玩" width="80">
          <template #default="{ row }"><span class="id-cell">#{{ row.playerId }}</span></template>
        </el-table-column>
        <el-table-column prop="serviceType" label="服务类型" width="130" show-overflow-tooltip />
        <el-table-column prop="serviceHours" label="时长" width="80" align="right">
          <template #default="{ row }"><span class="num">{{ row.serviceHours || '—' }}h</span></template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <span class="money-cell">¥{{ Number(row.totalAmount).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="模式" width="90">
          <template #default="{ row }">
            <el-tag :type="row.submitMode === 'FINAL' ? 'primary' : row.submitMode === 'DRAFT' ? 'warning' : 'info'" size="small">
              {{ modeLabel[row.submitMode] || row.submitMode }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="160">
          <template #default="{ row }"><span class="num">{{ row.createdAt }}</span></template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="140" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="approveRecord(row.id)">通过</el-button>
            <el-button link size="small" @click="openReject(row.id)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-drawer v-model="rejectDrawer" title="驳回报单" size="420px">
      <div class="stack-form">
        <p class="muted">请填写驳回理由，理由会返回给提交人参考。</p>
        <el-input v-model="rejectForm.reason" type="textarea" :rows="6" placeholder="例：服务时长与老板反馈不符，请核对后重新提交。" />
        <div class="action-row">
          <el-button @click="rejectDrawer = false">取消</el-button>
          <el-button type="primary" @click="submitReject">提交驳回</el-button>
        </div>
      </div>
    </el-drawer>
  </AdminPageShell>
</template>

<style scoped>
.btn-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  margin-left: 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.28);
  color: #fff;
  font-family: var(--font-mono);
  font-size: 10.5px;
  font-weight: 600;
}

.stat-card__foot {
  margin-top: auto;
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 10.5px;
  color: var(--text-3);
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.pulse-dot {
  width: 6px; height: 6px; border-radius: 50%;
  background: var(--goldrod);
  box-shadow: 0 0 6px var(--goldrod);
}
.pulse-dot--sel { background: var(--vermilion); box-shadow: 0 0 6px var(--vermilion); }
</style>
