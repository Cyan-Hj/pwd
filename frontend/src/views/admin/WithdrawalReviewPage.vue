<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import { getPendingWithdrawals, reviewWithdrawal } from '../../api/boss'

const records = ref<any[]>([])
const loading = ref(false)

async function loadData() {
  loading.value = true
  try { records.value = (await getPendingWithdrawals()).data } finally { loading.value = false }
}
async function review(id: number, approved: boolean) {
  await reviewWithdrawal(id, { approved, remark: approved ? '审核通过' : '审核驳回' })
  ElMessage.success(approved ? '已通过提现' : '已驳回提现')
  await loadData()
}
onMounted(loadData)

const pendingSum = computed(() =>
  records.value.reduce((s, r) => s + Number(r.amount || 0), 0)
)
</script>

<template>
  <AdminPageShell
    title="提现审核"
    subtitle="审核陪玩师的提现申请，通过后进入放款流程。"
    eyebrow="Withdrawal Review"
    index="08 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
    </template>

    <template #kpi>
      <div class="kpi-bar">
        <article class="stat-card">
          <p class="eyebrow">PENDING · 待审笔数</p>
          <h2 class="num">{{ records.length }}</h2>
        </article>
        <article class="stat-card">
          <p class="eyebrow">AMOUNT · 待审总额</p>
          <h2 class="num">¥{{ pendingSum.toFixed(2) }}</h2>
        </article>
      </div>
    </template>

    <div class="withdraw-list" v-loading="loading">
      <article v-for="(record, i) in records" :key="record.id" class="withdraw-card" :style="{ animationDelay: `${i * 40}ms` }">
        <div class="withdraw-card__hd">
          <div class="withdraw-card__idx">{{ String(i + 1).padStart(2, '0') }}</div>
          <div class="withdraw-card__title">
            <p class="eyebrow">Player · #{{ record.playerId }}</p>
            <h3>申请提现 <span class="money-cell">¥{{ Number(record.amount).toFixed(2) }}</span></h3>
          </div>
        </div>
        <div class="withdraw-card__body">
          <div class="profile-stat-card"><span class="muted">申请单号</span><strong class="id-cell">{{ record.orderNo || `WD-${record.id}` }}</strong></div>
          <div class="profile-stat-card"><span class="muted">备注</span><strong>{{ record.remark || '无备注' }}</strong></div>
        </div>
        <div class="withdraw-card__ft">
          <el-button @click="review(record.id, false)">驳回</el-button>
          <el-button type="primary" @click="review(record.id, true)">通过 →</el-button>
        </div>
      </article>

      <div v-if="!records.length" class="empty-state">
        <p class="eyebrow">All Clear</p>
        <h3>暂无待审提现</h3>
        <p class="muted">所有提现申请已处理完毕。</p>
      </div>
    </div>
  </AdminPageShell>
</template>

<style scoped>
.withdraw-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 14px;
}

.withdraw-card {
  padding: 20px 22px;
  background: var(--bg-panel);
  border: 1px solid var(--border-hair);
  border-radius: var(--r-lg);
  box-shadow: var(--shadow-sm);
  display: grid;
  gap: 14px;
  position: relative;
  overflow: hidden;
  transition: transform 220ms ease, box-shadow 220ms ease;
  animation: cardIn 400ms cubic-bezier(0.16, 1, 0.3, 1) both;
}
.withdraw-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0;
  width: 3px;
  height: 40px;
  background: var(--vermilion);
}
.withdraw-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.withdraw-card__hd { display: flex; gap: 14px; align-items: center; }
.withdraw-card__idx {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 400;
  font-style: italic;
  color: var(--vermilion);
  line-height: 1;
  min-width: 46px;
}
.withdraw-card__title h3 {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 500;
  margin: 4px 0 0;
  display: flex;
  align-items: baseline;
  gap: 8px;
}
.withdraw-card__title .money-cell {
  font-family: var(--font-mono);
  font-size: 20px;
  color: var(--vermilion);
}

.withdraw-card__body { display: grid; gap: 8px; }

.withdraw-card__ft {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px dashed var(--border-hair);
}

.empty-state {
  grid-column: 1 / -1;
  padding: 60px 20px;
  text-align: center;
  border: 1px dashed var(--border-line);
  border-radius: var(--r-lg);
  background: var(--bg-panel);
}
.empty-state h3 { font-family: var(--font-display); font-size: 24px; font-weight: 400; margin: 8px 0; }
</style>
