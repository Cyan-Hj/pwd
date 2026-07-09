<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import AdminFilterToolbar from '../../components/admin/AdminFilterToolbar.vue'
import AdminStatCardGrid from '../../components/admin/AdminStatCardGrid.vue'
import OrderDetailDrawer from '../../components/admin/OrderDetailDrawer.vue'
import { getAllServiceRecords } from '../../api/report'
import { useCsvExport } from '../../composables/useCsvExport'

const rows = ref<any[]>([])
const loading = ref(false)
const detailVisible = ref(false)
const currentRow = ref<any | null>(null)
const statusFilter = ref('')
const submitModeFilter = ref('')
const keyword = ref('')
const pageSize = ref(15)
const currentPage = ref(1)

const statusLabel: Record<string, string> = {
  DRAFT: '草稿', AUDITING: '审核中', APPROVED: '已通过', REJECTED: '已驳回', APPENDABLE: '可追加',
}
const submitModeLabel: Record<string, string> = {
  FINAL: '最终', DRAFT: '暂存', APPEND: '追加',
}

const filteredRows = computed(() => {
  let list = rows.value
  if (statusFilter.value) list = list.filter(r => r.status === statusFilter.value)
  if (submitModeFilter.value) list = list.filter(r => r.submitMode === submitModeFilter.value)
  const text = keyword.value.trim().toLowerCase()
  if (text) list = list.filter(r => (r.orderNo || '').toLowerCase().includes(text) || (r.bossInfo || '').toLowerCase().includes(text))
  return list
})

const pagedRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredRows.value.slice(start, start + pageSize.value)
})

const stats = computed(() => {
  const total = rows.value.length
  const auditing = rows.value.filter(r => r.status === 'AUDITING').length
  const approved = rows.value.filter(r => r.status === 'APPROVED').length
  const totalAmount = rows.value.filter(r => r.status === 'APPROVED').reduce((sum, r) => sum + Number(r.totalAmount || 0), 0)
  return { total, auditing, approved, totalAmount }
})

async function loadData() {
  loading.value = true
  try { rows.value = (await getAllServiceRecords()).data } finally { loading.value = false }
}
onMounted(loadData)

function openDetail(row: any) { currentRow.value = row; detailVisible.value = true }
function fmtMoney(v: any) { return `¥${Number(v || 0).toFixed(2)}` }
function statusType(s: string) {
  return s === 'APPROVED' ? 'success' : s === 'REJECTED' ? 'danger' : s === 'AUDITING' ? 'warning' : s === 'APPENDABLE' ? 'primary' : 'info'
}
function submitModeType(s: string) {
  return s === 'FINAL' ? 'primary' : s === 'DRAFT' ? 'warning' : 'info'
}

const { exportCsv: doExport } = useCsvExport()
function exportCsv() {
  doExport<any>('service-records', [
    { label: '单号', value: row => row.orderNo },
    { label: '老板信息', value: row => row.bossInfo },
    { label: '陪玩ID', value: row => row.playerId },
    { label: '服务类型', value: row => row.serviceType },
    { label: '提交模式', value: row => submitModeLabel[row.submitMode] || row.submitMode },
    { label: '状态', value: row => statusLabel[row.status] || row.status },
    { label: '金额', value: row => Number(row.totalAmount || 0).toFixed(2) },
    { label: '时长', value: row => row.serviceHours },
    { label: '开始时间', value: row => row.serviceStartTime || '' },
    { label: '结束时间', value: row => row.serviceEndTime || '' },
  ], filteredRows.value)
}
function onPageChange(p: number) { currentPage.value = p }
</script>

<template>
  <AdminPageShell
    title="订单管理"
    subtitle="统一查看所有服务记录，多维度筛选、逐单追溯、导出明细。"
    eyebrow="Order Ledger" index="03 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
      <el-button type="primary" @click="exportCsv">导出 CSV</el-button>
    </template>

    <template #kpi>
      <AdminStatCardGrid :items="[
        { eyebrow: 'TOTAL · 全部订单', value: stats.total },
        { eyebrow: 'AUDITING · 待审核', value: stats.auditing },
        { eyebrow: 'APPROVED · 已通过', value: stats.approved },
        { eyebrow: 'REVENUE · 已结算金额', value: `¥${stats.totalAmount.toFixed(2)}` },
      ]" />
    </template>

    <template #filters>
      <AdminFilterToolbar>
        <el-input v-model="keyword" placeholder="搜索单号 / 老板信息" clearable style="width: 260px" />
        <el-select v-model="statusFilter" placeholder="按状态筛选" clearable style="width: 150px">
          <el-option v-for="(v, k) in statusLabel" :key="k" :label="v" :value="k" />
        </el-select>
        <el-select v-model="submitModeFilter" placeholder="按提交模式" clearable style="width: 150px">
          <el-option v-for="(v, k) in submitModeLabel" :key="k" :label="v" :value="k" />
        </el-select>
        <template #meta>
          <span class="muted">共 <strong>{{ filteredRows.length }}</strong> 条</span>
        </template>
      </AdminFilterToolbar>
    </template>

    <div class="admin-table-wrap" v-loading="loading">
      <el-table :data="pagedRows" table-layout="fixed" @row-click="openDetail">
        <el-table-column prop="orderNo" label="单号" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="id-cell">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column prop="bossInfo" label="老板" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-boss">
              <span class="cell-boss__avatar">{{ (row.bossInfo || '?').slice(0, 1) }}</span>
              <span>{{ row.bossInfo || '—' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="playerId" label="陪玩" width="88">
          <template #default="{ row }"><span class="id-cell">#{{ row.playerId }}</span></template>
        </el-table-column>
        <el-table-column prop="serviceType" label="服务类型" width="120" show-overflow-tooltip />
        <el-table-column label="模式" width="92">
          <template #default="{ row }">
            <el-tag :type="submitModeType(row.submitMode)" size="small">{{ submitModeLabel[row.submitMode] || row.submitMode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="106">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="110" align="right">
          <template #default="{ row }"><span class="money-cell">{{ fmtMoney(row.totalAmount) }}</span></template>
        </el-table-column>
        <el-table-column prop="serviceHours" label="时长" width="88" align="right">
          <template #default="{ row }"><span class="num">{{ row.serviceHours || 0 }}h</span></template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="88" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="openDetail(row)">详情 →</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="table-footer__hint">点击任意行查看完整详情</span>
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredRows.length"
          layout="prev, pager, next, jumper"
          background
          @current-change="onPageChange"
        />
      </div>
    </div>

    <OrderDetailDrawer :visible="detailVisible" :row="currentRow" @update:visible="detailVisible = $event" />
  </AdminPageShell>
</template>

<style scoped>
.cell-boss { display: flex; align-items: center; gap: 8px; }
.cell-boss__avatar {
  width: 26px; height: 26px; border-radius: 6px; display: grid; place-items: center;
  font-family: var(--font-display); font-size: 13px; font-weight: 500;
  background: linear-gradient(135deg, var(--paper-200), var(--paper-300)); color: var(--ink-800);
}
:deep(.el-table__row) { cursor: pointer; }
.table-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 16px 6px;
  border-top: 1px solid var(--border-hair);
  background: var(--bg-panel-alt);
}
.table-footer__hint {
  font-family: var(--font-mono);
  font-size: 10.5px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--text-4);
}
</style>

