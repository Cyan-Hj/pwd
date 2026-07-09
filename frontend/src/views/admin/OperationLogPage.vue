<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import { getOperationLogs } from '../../api/boss'

const logs = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const roleFilter = ref('')

async function loadData() {
  loading.value = true
  try { logs.value = (await getOperationLogs()).data } finally { loading.value = false }
}
onMounted(loadData)

const roleLabels: Record<string, string> = {
  ADMIN: '管理员',
  CUSTOMER_SERVICE: '客服',
  PLAYER: '陪玩师',
  BOSS: '老板',
  SYSTEM: '系统',
}

const filtered = computed(() => {
  let list = logs.value
  if (roleFilter.value) list = list.filter(l => l.operatorRole === roleFilter.value)
  const text = keyword.value.trim().toLowerCase()
  if (text) list = list.filter(l =>
    (l.action || '').toLowerCase().includes(text) ||
    (l.detailText || '').toLowerCase().includes(text)
  )
  return list
})

function roleType(role: string) {
  if (role === 'ADMIN') return 'primary'
  if (role === 'CUSTOMER_SERVICE') return 'warning'
  if (role === 'PLAYER') return 'success'
  if (role === 'BOSS') return 'info'
  return 'info'
}
</script>

<template>
  <AdminPageShell
    title="操作日志"
    subtitle="平台关键行为审计流水，可按角色与关键词回溯。"
    eyebrow="Operation Log"
    index="10 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
    </template>

    <template #kpi>
      <div class="kpi-bar">
        <article class="stat-card">
          <p class="eyebrow">TOTAL · 累计条数</p>
          <h2 class="num">{{ logs.length }}</h2>
        </article>
        <article class="stat-card">
          <p class="eyebrow">FILTERED · 当前视图</p>
          <h2 class="num">{{ filtered.length }}</h2>
        </article>
      </div>
    </template>

    <template #filters>
      <div class="admin-toolbar">
        <div class="toolbar__group">
          <el-input v-model="keyword" placeholder="搜索操作类型或详情" clearable style="width: 280px" />
          <el-select v-model="roleFilter" placeholder="按角色筛选" clearable style="width: 160px">
            <el-option v-for="(v, k) in roleLabels" :key="k" :label="v" :value="k" />
          </el-select>
        </div>
      </div>
    </template>

    <div class="admin-table-wrap" v-loading="loading">
      <el-table :data="filtered" table-layout="fixed">
        <el-table-column prop="createdAt" label="时间" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><span class="num">{{ row.createdAt }}</span></template>
        </el-table-column>
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="roleType(row.operatorRole)" size="small">{{ roleLabels[row.operatorRole] || row.operatorRole }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorId" label="操作人" width="100">
          <template #default="{ row }"><span class="id-cell">#{{ row.operatorId }}</span></template>
        </el-table-column>
        <el-table-column prop="action" label="操作类型" min-width="180" show-overflow-tooltip>
          <template #default="{ row }"><code class="log-action">{{ row.action }}</code></template>
        </el-table-column>
        <el-table-column prop="detailText" label="详情" min-width="260" show-overflow-tooltip />
      </el-table>
    </div>
  </AdminPageShell>
</template>

<style scoped>
.log-action {
  font-family: var(--font-mono);
  font-size: 12px;
  padding: 3px 8px;
  background: var(--bg-inset);
  border-radius: var(--r-xs);
  color: var(--ink-700);
  letter-spacing: 0.02em;
}
.toolbar__group { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
