<script setup lang="ts">
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import AdminFilterToolbar from '../../components/admin/AdminFilterToolbar.vue'
import AdminStatCardGrid from '../../components/admin/AdminStatCardGrid.vue'
import BossDetailDrawer from '../../components/admin/BossDetailDrawer.vue'
import BossEditDrawer from '../../components/admin/BossEditDrawer.vue'
import BossBalanceDrawer from '../../components/admin/BossBalanceDrawer.vue'
import { getManagementBosses, updateManagedUserStatus } from '../../api/admin'

const rows = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')
const vipFilter = ref('')

// Drawer controls
const detailVisible = ref(false)
const editVisible = ref(false)
const balanceVisible = ref(false)
const currentRow = ref<any | null>(null)

const statusLabel: Record<string, string> = { ACTIVE: '启用', DISABLED: '禁用' }
const vipOptions = ['VIP1', 'VIP2', 'VIP3', 'VIP4', 'VIP5', 'SVIP']

const filteredRows = computed(() => {
  let list = rows.value
  if (statusFilter.value) list = list.filter(r => r.status === statusFilter.value)
  if (vipFilter.value) list = list.filter(r => r.vipLevel === vipFilter.value)
  const text = keyword.value.trim().toLowerCase()
  if (text) list = list.filter(r => (r.nickname || '').toLowerCase().includes(text) || (r.phone || '').includes(text))
  return list
})

const stats = computed(() => {
  const total = rows.value.length
  const active = rows.value.filter(r => r.status === 'ACTIVE').length
  const balance = rows.value.reduce((sum, r) => sum + Number(r.availableBalance || 0), 0)
  const consumption = rows.value.reduce((sum, r) => sum + Number(r.totalConsumption || r.totalIncome || 0), 0)
  return { total, active, balance, consumption }
})

async function loadData() { loading.value = true; try { rows.value = (await getManagementBosses()).data } finally { loading.value = false } }
onMounted(loadData)

function openDetail(row: any) { currentRow.value = row; detailVisible.value = true }
function openEdit(row: any) { currentRow.value = row; editVisible.value = true }
function openBalance(row: any) { currentRow.value = row; balanceVisible.value = true }

async function toggleStatus(row: any) {
  const ns = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await updateManagedUserStatus('BOSS', row.id, ns)
  ElMessage.success(`状态已切换为 ${statusLabel[ns]}`)
  await loadData()
}

function vipType(v: string) {
  if (!v) return 'info'
  if (v === 'SVIP') return 'danger'
  if (v === 'VIP4' || v === 'VIP5') return 'warning'
  if (v === 'VIP2' || v === 'VIP3') return 'primary'
  return 'info'
}
function categoryType(c: string) {
  if (c === '大客户' || c === '战略客户') return 'danger'
  if (c === '优质客户') return 'warning'
  if (c === '流失客户') return 'info'
  return 'success'
}
function handleCommand(cmd: string, row: any) {
  switch (cmd) {
    case 'detail': openDetail(row); break
    case 'edit': openEdit(row); break
    case 'balance': openBalance(row); break
    case 'toggle': toggleStatus(row); break
  }
}
</script>

<template>
  <AdminPageShell
    title="老板管理"
    subtitle="老板账户资料、VIP 分层、消费能力与账户余额一站式视图。"
    eyebrow="Boss Directory" index="05 / 10"
  >
    <template #actions><el-button @click="loadData">刷新</el-button></template>

    <template #kpi>
      <AdminStatCardGrid :items="[
        { eyebrow: 'TOTAL · 账号总数', value: stats.total },
        { eyebrow: 'ACTIVE · 启用中', value: stats.active },
        { eyebrow: 'BALANCE · 预存余额池', value: `¥${stats.balance.toFixed(2)}` },
        { eyebrow: 'CONSUMPTION · 累计消费', value: `¥${stats.consumption.toFixed(2)}` },
      ]" />
    </template>

    <template #filters>
      <AdminFilterToolbar>
        <el-input v-model="keyword" placeholder="搜索姓名或联系方式" clearable style="width: 240px" />
        <el-select v-model="vipFilter" placeholder="VIP 等级" clearable style="width: 130px">
          <el-option v-for="v in vipOptions" :key="v" :label="v" :value="v" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 130px">
          <el-option v-for="(v, k) in statusLabel" :key="k" :label="v" :value="k" />
        </el-select>
        <template #meta>
          <span class="muted">显示 <strong>{{ filteredRows.length }}</strong> / {{ stats.total }}</span>
        </template>
      </AdminFilterToolbar>
    </template>

    <div class="admin-table-wrap" v-loading="loading">
      <el-table :data="filteredRows" table-layout="fixed">
        <el-table-column label="编号" width="86">
          <template #default="{ row }"><span class="id-cell">b-{{ String(row.id).padStart(4, '0') }}</span></template>
        </el-table-column>
        <el-table-column label="姓名" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-user"><span class="cell-user__av">{{ (row.nickname || '?').slice(0, 1) }}</span><span>{{ row.nickname || '未命名' }}</span></div>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="140">
          <template #default="{ row }"><span class="num">{{ row.phone }}</span></template>
        </el-table-column>
        <el-table-column label="VIP 等级" width="100">
          <template #default="{ row }"><el-tag :type="vipType(row.vipLevel)" size="small">{{ row.vipLevel || '—' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="客户分类" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.customerCategory" :type="categoryType(row.customerCategory)" size="small" effect="plain">{{ row.customerCategory }}</el-tag>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="预存余额" width="130" align="right">
          <template #default="{ row }"><span class="money-cell money-cell--pos">¥{{ Number(row.availableBalance || 0).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="累计消费" width="130" align="right">
          <template #default="{ row }"><span class="money-cell">¥{{ Number(row.totalConsumption || row.totalIncome || 0).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">{{ statusLabel[row.status] || row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="备注" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="muted">{{ row.remark || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="90" align="center">
          <template #default="{ row }">
            <el-dropdown trigger="click" @command="handleCommand(String($event), row)">
              <el-button type="primary" size="small">操作<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="detail">详情</el-dropdown-item>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="balance">充值 / 扣款</el-dropdown-item>
                  <el-dropdown-item command="toggle">{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <BossDetailDrawer :visible="detailVisible" :row="currentRow" @update:visible="detailVisible = $event" />
    <BossEditDrawer :visible="editVisible" :row="currentRow" @update:visible="editVisible = $event" @saved="loadData" />
    <BossBalanceDrawer :visible="balanceVisible" :row="currentRow" @update:visible="balanceVisible = $event" @saved="loadData" />
  </AdminPageShell>
</template>

<style scoped>
.admin-toolbar { justify-content: space-between; }
.toolbar__group { display: flex; gap: 10px; flex-wrap: wrap; }
.cell-user { display: flex; align-items: center; gap: 8px; }
.cell-user__av {
  width: 26px; height: 26px; border-radius: 6px; display: grid; place-items: center;
  font-family: var(--font-display); font-size: 13px;
  background: linear-gradient(135deg, var(--goldrod), var(--vermilion-lo)); color: var(--paper-50); font-weight: 500;
}
.money-cell--pos { color: var(--moss); }
</style>
