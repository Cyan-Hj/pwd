<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import AdminFilterToolbar from '../../components/admin/AdminFilterToolbar.vue'
import AdminStatCardGrid from '../../components/admin/AdminStatCardGrid.vue'
import AdminFormActions from '../../components/admin/AdminFormActions.vue'
import { createCustomerService, getManagementCustomerServices, updateManagedUserStatus } from '../../api/admin'

const rows = ref<any[]>([])
const loading = ref(false)
const createVisible = ref(false)
const detailVisible = ref(false)
const currentRow = ref<any | null>(null)
const keyword = ref('')
const statusFilter = ref('')
const form = reactive({ phone: '', nickname: '', role: 'CUSTOMER_SERVICE' as const })

const statusLabel: Record<string, string> = { ACTIVE: '启用', DISABLED: '禁用' }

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
  disabled: rows.value.filter(r => r.status === 'DISABLED').length,
}))

async function loadData() {
  loading.value = true
  try { rows.value = (await getManagementCustomerServices()).data } finally { loading.value = false }
}
onMounted(loadData)

async function submit() {
  await createCustomerService(form)
  ElMessage.success('客服账号已创建')
  createVisible.value = false
  form.phone = ''; form.nickname = ''
  await loadData()
}

function openDetail(row: any) { currentRow.value = row; detailVisible.value = true }

async function toggleStatus(row: any) {
  const ns = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await updateManagedUserStatus('CUSTOMER_SERVICE', row.id, ns)
  ElMessage.success(`状态已切换为 ${statusLabel[ns]}`)
  await loadData()
}
</script>

<template>
  <AdminPageShell
    title="客服管理"
    subtitle="维护平台客服账号并管理账号状态。"
    eyebrow="Customer Service Directory" index="06 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
      <el-button type="primary" @click="createVisible = true">创建客服</el-button>
    </template>

    <template #kpi>
      <AdminStatCardGrid :items="[
        { eyebrow: 'TOTAL · 客服账号', value: stats.total },
        { eyebrow: 'ACTIVE · 启用中', value: stats.active },
        { eyebrow: 'DISABLED · 已禁用', value: stats.disabled },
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

    <div class="admin-table-wrap">
      <el-table :data="filteredRows" stripe table-layout="fixed">
        <el-table-column label="编号" width="90">
          <template #default="{ row }"><span class="id-cell">c-{{ String(row.id).padStart(4, '0') }}</span></template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="130" show-overflow-tooltip />
        <el-table-column label="手机号" min-width="140">
          <template #default="{ row }"><span class="num">{{ row.phone }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">{{ statusLabel[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="160" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDetail(row)">详情</el-button>
            <el-button link size="small" @click="toggleStatus(row)">{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-drawer v-model="createVisible" title="创建客服账号" size="420px">
      <div class="stack-form">
        <label class="field"><span>手机号</span><el-input v-model="form.phone" placeholder="客服手机号" /></label>
        <label class="field"><span>昵称</span><el-input v-model="form.nickname" placeholder="客服昵称" /></label>
        <AdminFormActions @cancel="createVisible = false" @confirm="submit" />
      </div>
    </el-drawer>

    <el-drawer v-model="detailVisible" title="客服详情" size="420px">
      <div v-if="currentRow" class="stack-form">
        <div class="profile-stat-card"><span class="muted">昵称</span><strong>{{ currentRow.nickname || '—' }}</strong></div>
        <div class="profile-stat-card"><span class="muted">手机号</span><strong>{{ currentRow.phone }}</strong></div>
        <div class="profile-stat-card"><span class="muted">状态</span><strong>{{ statusLabel[currentRow.status] || currentRow.status }}</strong></div>
      </div>
    </el-drawer>
  </AdminPageShell>
</template>
