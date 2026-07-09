<script setup lang="ts">
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import AdminFilterToolbar from '../../components/admin/AdminFilterToolbar.vue'
import AdminStatCardGrid from '../../components/admin/AdminStatCardGrid.vue'
import PlayerDetailDrawer from '../../components/admin/PlayerDetailDrawer.vue'
import PlayerEditDrawer from '../../components/admin/PlayerEditDrawer.vue'
import PlayerDepositDrawer from '../../components/admin/PlayerDepositDrawer.vue'
import { approvePlayer, getManagementPlayers, getServiceLevels, updateManagedUserStatus } from '../../api/admin'

const rows = ref<any[]>([])
const levels = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')

// Drawer controls
const detailVisible = ref(false)
const editVisible = ref(false)
const depositVisible = ref(false)
const currentRow = ref<any | null>(null)

const statusLabel: Record<string, string> = { PENDING: '待审核', ACTIVE: '启用', DISABLED: '禁用' }

const filteredRows = computed(() => {
  let list = rows.value
  if (statusFilter.value) list = list.filter(r => r.status === statusFilter.value)
  const text = keyword.value.trim().toLowerCase()
  if (text) list = list.filter(r => (r.nickname || '').toLowerCase().includes(text) || (r.phone || '').includes(text))
  return list
})

const stats = computed(() => ({
  total: rows.value.length,
  active: rows.value.filter(r => r.status === 'ACTIVE').length,
  pending: rows.value.filter(r => r.status === 'PENDING').length,
  disabled: rows.value.filter(r => r.status === 'DISABLED').length,
  depositPool: rows.value.reduce((s, r) => s + Number(r.deposit || 0), 0),
}))

async function loadData() { loading.value = true; try { rows.value = (await getManagementPlayers()).data } finally { loading.value = false } }
async function loadLevels() { try { levels.value = (await getServiceLevels()).data } catch { /* optional */ } }
onMounted(() => { loadData(); loadLevels() })

function openDetail(row: any) { currentRow.value = row; detailVisible.value = true }
function openEdit(row: any) { currentRow.value = row; editVisible.value = true }
function openDeposit(row: any) { currentRow.value = row; depositVisible.value = true }

async function toggleStatus(row: any) {
  const ns = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await updateManagedUserStatus('PLAYER', row.id, ns)
  ElMessage.success(`状态已切换为 ${statusLabel[ns]}`)
  await loadData()
}
async function handleApprove(row: any) { await approvePlayer(row.id); ElMessage.success('已通过审核'); await loadData() }

function statusType(s: string) { return s === 'ACTIVE' ? 'success' : s === 'PENDING' ? 'warning' : 'danger' }
function handleCommand(cmd: string, row: any) {
  switch (cmd) {
    case 'approve': handleApprove(row); break
    case 'detail': openDetail(row); break
    case 'edit': openEdit(row); break
    case 'deposit': openDeposit(row); break
    case 'toggle': toggleStatus(row); break
  }
}
</script>

<template>
  <AdminPageShell
    title="陪玩管理"
    subtitle="陪玩师账号入驻审核、资料维护、押金调整与业绩查询集中入口。"
    eyebrow="Player Directory" index="04 / 10"
  >
    <template #actions><el-button @click="loadData">刷新</el-button></template>

    <template #kpi>
      <AdminStatCardGrid :items="[
        { eyebrow: 'TOTAL · 全部陪玩', value: stats.total },
        { eyebrow: 'ACTIVE · 启用中', value: stats.active },
        { eyebrow: 'PENDING · 待审核入驻', value: stats.pending },
        { eyebrow: 'DEPOSIT · 押金池', value: `¥${stats.depositPool.toFixed(2)}` },
      ]" />
    </template>

    <template #filters>
      <AdminFilterToolbar>
        <el-input v-model="keyword" placeholder="搜索昵称或手机号" clearable style="width: 240px" />
        <el-select v-model="statusFilter" placeholder="按状态筛选" clearable style="width: 160px">
          <el-option v-for="(v, k) in statusLabel" :key="k" :label="v" :value="k" />
        </el-select>
        <template #meta>
          <span class="muted">显示 <strong>{{ filteredRows.length }}</strong> / {{ stats.total }}</span>
        </template>
      </AdminFilterToolbar>
    </template>

    <div class="admin-table-wrap" v-loading="loading">
      <el-table :data="filteredRows" table-layout="fixed">
        <el-table-column label="编号" width="100">
          <template #default="{ row }"><span class="id-cell">p-{{ String(row.id).padStart(4, '0') }}</span></template>
        </el-table-column>
        <el-table-column label="昵称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cell-user"><span class="cell-user__av">{{ (row.nickname || '?').slice(0, 1) }}</span><span>{{ row.nickname || '未命名' }}</span></div>
          </template>
        </el-table-column>
        <el-table-column label="性别" width="70" align="center">
          <template #default="{ row }"><el-tag size="small" :type="row.gender === '女' ? 'danger' : ''">{{ row.gender || '—' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="手机号" min-width="130">
          <template #default="{ row }"><span class="num">{{ row.phone }}</span></template>
        </el-table-column>
        <el-table-column label="等级" width="100">
          <template #default="{ row }"><span class="lvl-chip">{{ row.levelName || '未分级' }}</span></template>
        </el-table-column>
        <el-table-column label="单价" width="100" align="right">
          <template #default="{ row }"><span class="money-cell">{{ row.pricePerHour ? '¥' + Number(row.pricePerHour).toFixed(0) : '—' }}/h</span></template>
        </el-table-column>
        <el-table-column label="累计收入" width="130" align="right">
          <template #default="{ row }"><span class="money-cell">¥{{ Number(row.totalIncome || 0).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="可提现" width="120" align="right">
          <template #default="{ row }"><span class="money-cell money-cell--pos">¥{{ Number(row.availableBalance || 0).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="押金" width="110" align="right">
          <template #default="{ row }"><span class="money-cell">¥{{ Number(row.deposit || 0).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="106">
          <template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ statusLabel[row.status] || row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="90" align="center">
          <template #default="{ row }">
            <el-dropdown trigger="click" @command="handleCommand(String($event), row)">
              <el-button type="primary" size="small">操作<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 'PENDING'" command="approve">通过</el-dropdown-item>
                  <el-dropdown-item command="detail">详情</el-dropdown-item>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="deposit">押金</el-dropdown-item>
                  <el-dropdown-item command="toggle">{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <PlayerDetailDrawer :visible="detailVisible" :player="currentRow" @update:visible="detailVisible = $event" />
    <PlayerEditDrawer :visible="editVisible" :player="currentRow" :levels="levels" @update:visible="editVisible = $event" @saved="loadData" />
    <PlayerDepositDrawer :visible="depositVisible" :player="currentRow" @update:visible="depositVisible = $event" @saved="loadData" />
  </AdminPageShell>
</template>

<style scoped>
.admin-toolbar { justify-content: space-between; }
.toolbar__group { display: flex; gap: 10px; flex-wrap: wrap; }
.cell-user { display: flex; align-items: center; gap: 8px; }
.cell-user__av {
  width: 26px; height: 26px; border-radius: 6px; display: grid; place-items: center;
  font-family: var(--font-display); font-size: 13px;
  background: linear-gradient(135deg, var(--vermilion), var(--goldrod-lo)); color: var(--paper-50); font-weight: 500;
}
.lvl-chip {
  display: inline-flex; align-items: center; padding: 2px 8px;
  border: 1px solid var(--border-hair); border-radius: 999px;
  font-family: var(--font-mono); font-size: 11px; letter-spacing: 0.05em;
  color: var(--ink-700); background: var(--bg-inset);
}
.money-cell--pos { color: var(--moss); }
</style>
