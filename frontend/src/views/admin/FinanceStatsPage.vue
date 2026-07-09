<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminPageShell from '../../components/admin/AdminPageShell.vue'
import FinanceKpiTiles from '../../components/admin/finance/FinanceKpiTiles.vue'
import FinanceDistributionChart from '../../components/admin/finance/FinanceDistributionChart.vue'
import FinanceMonthlyChart from '../../components/admin/finance/FinanceMonthlyChart.vue'
import type { FinanceKpiItem, DistributionItem, MonthlyFlow } from '../../components/admin/finance/types'
import { getFinanceStatistics } from '../../api/boss'
import { useFinanceExport } from '../../composables/admin/useFinanceExport'

const stats = ref<any | null>(null)
const loading = ref(false)

async function loadData() {
  loading.value = true
  try { stats.value = (await getFinanceStatistics()).data } finally { loading.value = false }
}
onMounted(loadData)

const kpis = computed<FinanceKpiItem[]>(() => {
  if (!stats.value) return []
  const s = stats.value
  return [
    { key: 'income', label: '平台净收入', value: Number(s.totalIncome || 0), accent: 'vermilion', icon: '¥' },
    { key: 'deposit', label: '押金总金额', value: Number(s.totalDeposit || 0), accent: 'goldrod', icon: '⛨' },
    { key: 'boss', label: '老板消费总金额', value: Number(s.totalBossConsumption || 0), accent: 'ink', icon: '▤' },
    { key: 'player', label: '陪玩收入总金额', value: Number(s.totalPlayerIncome || 0), accent: 'moss', icon: '◈' },
    { key: 'withdraw', label: '陪玩总提现金额', value: Number(s.totalWithdrawals || 0), accent: 'clay', icon: '⇡' },
    { key: 'pending-amt', label: '待结算提现金额', value: Number(s.pendingWithdrawalAmount || 0), accent: 'slate', icon: '◷' },
    { key: 'pending-cnt', label: '待审提现笔数', value: Number(s.pendingWithdrawalCount || 0), accent: 'vermilion', icon: '≡', isCount: true },
    { key: 'settled', label: '已结算报单数', value: Number(s.settledRecordCount || 0), accent: 'ink', icon: '✓', isCount: true },
  ]
})

const distribution = computed<DistributionItem[]>(() => {
  if (!stats.value?.incomeDistribution) return []
  return stats.value.incomeDistribution.map((x: any) => ({ label: x.label, value: Number(x.value || 0) }))
})

const monthly = computed<MonthlyFlow[]>(() => {
  if (!stats.value?.monthlyFlow) return []
  return stats.value.monthlyFlow.map((x: any) => ({
    month: x.month, income: Number(x.income || 0), expense: Number(x.expense || 0),
  }))
})

const { exportReport } = useFinanceExport()
function onExport() {
  exportReport({
    kpis: kpis.value.map(k => ({ label: k.label, value: k.value, isCount: k.isCount })),
    distribution: distribution.value,
    monthly: monthly.value,
  })
}
</script>

<template>
  <AdminPageShell
    title="财务展示"
    subtitle="平台资金流入流出、结算余额、押金池与月度收支的全景视图。"
    eyebrow="Finance Overview" index="07 / 10"
  >
    <template #actions>
      <el-button @click="loadData">刷新</el-button>
      <el-button type="primary" @click="onExport">导出报表</el-button>
    </template>

    <div v-if="stats" v-loading="loading" class="finance-stack">
      <FinanceKpiTiles :items="kpis" />
      <div class="finance-charts">
        <FinanceDistributionChart :items="distribution" />
        <FinanceMonthlyChart :items="monthly" />
      </div>
    </div>
    <div v-else v-loading="loading" class="finance-empty muted">加载中...</div>
  </AdminPageShell>
</template>

<style scoped>
.finance-stack { display: flex; flex-direction: column; gap: 16px; }
.finance-charts {
  display: grid;
  grid-template-columns: minmax(320px, 1fr) 1.6fr;
  gap: 16px;
}
@media (max-width: 1200px) { .finance-charts { grid-template-columns: 1fr; } }
.finance-empty { padding: 60px 20px; text-align: center; }
</style>
