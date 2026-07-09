<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import {
  getPlatformBundle, updatePlatformBundle,
  getLevels, saveLevel, deleteLevel,
  getEscortItems, saveEscortItem, deleteEscortItem,
} from '../../api/boss'

// ---- 基础信息 ----
const bundleForm = reactive({
  platformName: '',
  supportWechat: '',
  supportPhone: '',
  feeRate: 0.2,
})

onMounted(async () => {
  const response = await getPlatformBundle()
  Object.assign(bundleForm, response.data)
})

async function submitBundle() {
  await updatePlatformBundle(bundleForm)
  ElMessage.success('平台设置已更新')
}

// ---- 字典管理 ----
const selectedGame = ref('三角洲行动')
const activeDictTab = ref<'level' | 'escort'>('level')
const levels = ref<any[]>([])
const escortItems = ref<any[]>([])

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('')
const editingId = ref<number | null>(null)
const dictType = ref<'level' | 'escort'>('level')
const dictForm = reactive({ name: '', price: 0, sortOrder: 1, enabled: true })

async function loadDicts() {
  const gameName = selectedGame.value
  if (!gameName) { levels.value = []; escortItems.value = []; return }
  const [l, e] = await Promise.all([getLevels(gameName), getEscortItems(gameName)])
  levels.value = (l as any).data as any[]
  escortItems.value = (e as any).data as any[]
}

function onGameChange() { activeDictTab.value = 'level'; loadDicts() }
onMounted(() => loadDicts())

// ---- 弹窗 ----
function openCreateDialog() {
  editingId.value = null
  dialogTitle.value = activeDictTab.value === 'level' ? '新增陪玩等级' : '新增护航项目'
  dictType.value = activeDictTab.value
  dictForm.name = ''
  dictForm.price = 0
  dictForm.sortOrder = 1
  dictForm.enabled = true
  dialogVisible.value = true
}

function openEditDialog(row: any) {
  editingId.value = row.id
  dialogTitle.value = dictType.value === 'level' ? '编辑陪玩等级' : '编辑护航项目'
  dictType.value = activeDictTab.value
  dictForm.name = row.levelName || row.itemName || ''
  dictForm.price = Number(row.defaultPrice || 0)
  dictForm.sortOrder = row.sortOrder ?? 1
  dictForm.enabled = !!row.enabled
  dialogVisible.value = true
}

async function submitDict() {
  const gameName = selectedGame.value
  const payload: Record<string, unknown> = {
    gameName,
    sortOrder: dictForm.sortOrder,
    enabled: dictForm.enabled,
  }
  if (dictType.value === 'level') {
    payload.levelName = dictForm.name
    payload.defaultPrice = dictForm.price
    await saveLevel(payload, editingId.value || undefined)
  } else {
    payload.itemName = dictForm.name
    payload.defaultPrice = dictForm.price
    await saveEscortItem(payload, editingId.value || undefined)
  }
  ElMessage.success(editingId.value ? '已更新' : '已新增')
  dialogVisible.value = false
  loadDicts()
}

async function removeDict(row: any) {
  try {
    await ElMessageBox.confirm('确定删除该条目？', '确认删除', { type: 'warning' })
  } catch { return }
  if (activeDictTab.value === 'level') {
    await deleteLevel(row.id)
  } else {
    await deleteEscortItem(row.id)
  }
  ElMessage.success('已删除')
  loadDicts()
}

// ---- 游戏下拉选项 (allow-create 无需预填列表) ----
const gameOptions = ref(['三角洲行动'])
</script>

<template>
  <AdminPageShell title="平台设置" subtitle="维护平台品牌、客服联系方式、费率与字典数据。" eyebrow="Platform Settings">
    <div class="page-grid page-grid--admin">
      <!-- ===== 基础信息 ===== -->
      <section class="panel page-section">
        <div class="section-header"><div><h3>基础信息</h3></div></div>
        <div class="stack-form">
          <el-input v-model="bundleForm.platformName" placeholder="平台名称" />
          <el-input v-model="bundleForm.supportWechat" placeholder="客服微信" />
          <el-input v-model="bundleForm.supportPhone" placeholder="客服电话" />
          <el-input-number v-model="bundleForm.feeRate" :min="0" :max="1" :step="0.01" :precision="2" />
          <el-button type="primary" @click="submitBundle">保存平台设置</el-button>
        </div>
      </section>

      <section class="panel page-section">
        <div class="section-header"><div><h3>配置说明</h3></div></div>
        <div class="stack-form">
          <div class="profile-stat-card"><span class="muted">平台名称</span><strong>{{ bundleForm.platformName || '-' }}</strong></div>
          <div class="profile-stat-card"><span class="muted">客服微信</span><strong>{{ bundleForm.supportWechat || '-' }}</strong></div>
          <div class="profile-stat-card"><span class="muted">客服电话</span><strong>{{ bundleForm.supportPhone || '-' }}</strong></div>
          <div class="profile-stat-card"><span class="muted">平台费率</span><strong>{{ bundleForm.feeRate }}</strong></div>
        </div>
      </section>

      <!-- ===== 字典管理 ===== -->
      <section class="panel page-section page-section--full">
        <div class="section-header">
          <div>
            <p class="eyebrow">Dictionary</p>
            <h3>字典管理</h3>
          </div>
        </div>

        <div class="dict-toolbar">
          <label class="field">
            <span>选择游戏</span>
            <el-select
              v-model="selectedGame"
              filterable
              allow-create
              default-first-option
              placeholder="选择或输入游戏名"
              style="width: 220px"
              @change="onGameChange"
            >
              <el-option v-for="g in gameOptions" :key="g" :label="g" :value="g" />
            </el-select>
          </label>
          <el-button type="primary" @click="openCreateDialog" :disabled="!selectedGame">
            + 新增{{ activeDictTab === 'level' ? '等级' : '项目' }}
          </el-button>
        </div>

        <el-tabs v-model="activeDictTab" @tab-change="loadDicts">
          <el-tab-pane label="陪玩等级" name="level">
            <el-table :data="levels" border size="small" empty-text="该游戏暂无等级数据">
              <el-table-column prop="levelName" label="等级名称" min-width="140" />
              <el-table-column prop="defaultPrice" label="单价 (¥/h)" width="130" />
              <el-table-column prop="sortOrder" label="排序" width="70" />
              <el-table-column label="启用" width="70">
                <template #default="{ row }">
                  <span :style="{ color: row.enabled ? 'var(--vermilion)' : 'var(--text-4)' }">
                    {{ row.enabled ? '✓' : '✗' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="140">
                <template #default="{ row }">
                  <el-button size="small" text @click="openEditDialog(row)">编辑</el-button>
                  <el-button size="small" text type="danger" @click="removeDict(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="护航项目" name="escort">
            <el-table :data="escortItems" border size="small" empty-text="该游戏暂无护航项目">
              <el-table-column prop="itemName" label="项目名称" min-width="140" />
              <el-table-column prop="defaultPrice" label="单价 (¥)" width="130" />
              <el-table-column prop="sortOrder" label="排序" width="70" />
              <el-table-column label="启用" width="70">
                <template #default="{ row }">
                  <span :style="{ color: row.enabled ? 'var(--vermilion)' : 'var(--text-4)' }">
                    {{ row.enabled ? '✓' : '✗' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="140">
                <template #default="{ row }">
                  <el-button size="small" text @click="openEditDialog(row)">编辑</el-button>
                  <el-button size="small" text type="danger" @click="removeDict(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </section>
    </div>

    <!-- ===== 新增/编辑 弹窗 ===== -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="420px" destroy-on-close>
      <div class="stack-form">
        <el-input v-model="dictForm.name" :placeholder="dictType === 'level' ? '等级名称' : '项目名称'" />
        <el-input-number v-model="dictForm.price" :min="0" :precision="2" style="width:100%" :placeholder="dictType === 'level' ? '单价 (¥/h)' : '单价 (¥)'" />
        <el-input-number v-model="dictForm.sortOrder" :min="1" style="width:100%" placeholder="排序" />
        <el-switch v-model="dictForm.enabled" active-text="启用" />
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDict">保存</el-button>
      </template>
    </el-dialog>
  </AdminPageShell>
</template>

<style scoped>
.dict-toolbar {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 14px;
}

.page-section--full {
  grid-column: 1 / -1;
}

.stack-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.profile-stat-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid var(--border-hair);
}
.profile-stat-card:last-child { border-bottom: none; }
</style>
