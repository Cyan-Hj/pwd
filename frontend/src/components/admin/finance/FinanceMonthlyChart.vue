<script setup lang="ts">
import { computed } from 'vue'
import type { MonthlyFlow } from './types'

const props = defineProps<{ items: MonthlyFlow[] }>()

const monthlyMax = computed(() => {
  let max = 1
  for (const m of props.items) {
    if (m.income > max) max = m.income
    if (m.expense > max) max = m.expense
  }
  return max
})

const monthlyTicks = computed(() => {
  const max = monthlyMax.value
  return [1, 0.75, 0.5, 0.25, 0].map(f => ({ ratio: f, value: max * f }))
})

function fmtMoney(v: number) {
  return '¥' + v.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
</script>

<template>
  <section class="panel chart-panel">
    <header class="chart-panel__head">
      <div>
        <p class="eyebrow">Monthly · 月度收支</p>
        <h3>近 6 个月现金流</h3>
      </div>
      <div class="chart-legend-inline">
        <span><i class="dot dot--in"></i>收入</span>
        <span><i class="dot dot--out"></i>支出</span>
      </div>
    </header>

    <div class="bars-wrap">
      <div class="bars-yaxis">
        <div
          v-for="(t, i) in monthlyTicks"
          :key="i"
          class="bars-tick"
          :style="{ bottom: `${t.ratio * 100}%` }"
        >
          <span class="bars-tick__lbl">{{ fmtMoney(t.value) }}</span>
        </div>
      </div>

      <div class="bars-plot">
        <div v-if="!items.length" class="muted bars-empty">暂无月度收支数据</div>
        <div
          v-for="(m, i) in items"
          :key="m.month"
          class="bar-group"
          :style="{ animationDelay: `${i * 70}ms` }"
        >
          <div class="bar-pair">
            <div
              class="bar bar--in"
              :style="{ height: `${(m.income / monthlyMax) * 100}%` }"
              :data-v="fmtMoney(m.income)"
            ></div>
            <div
              class="bar bar--out"
              :style="{ height: `${(m.expense / monthlyMax) * 100}%` }"
              :data-v="fmtMoney(m.expense)"
            ></div>
          </div>
          <span class="bar-lbl">{{ m.month }}</span>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.chart-panel { padding: 22px 24px; display: flex; flex-direction: column; gap: 14px; min-height: 340px; }
.chart-panel__head {
  display: flex; justify-content: space-between; align-items: flex-end;
  padding-bottom: 12px; border-bottom: 1px solid var(--border-hair);
}
.chart-panel__head h3 { font-family: var(--font-display); font-size: 18px; font-weight: 500; margin: 4px 0 0; }

.chart-legend-inline {
  display: flex; gap: 14px;
  font-family: var(--font-mono); font-size: 11px; letter-spacing: 0.06em; color: var(--text-3);
}
.chart-legend-inline .dot {
  display: inline-block; width: 8px; height: 8px; border-radius: 2px;
  margin-right: 5px; vertical-align: middle;
}
.dot--in  { background: var(--goldrod); }
.dot--out { background: var(--vermilion); }

.bars-wrap { position: relative; flex: 1; min-height: 240px; padding-left: 56px; padding-top: 6px; }
.bars-yaxis { position: absolute; left: 0; top: 6px; bottom: 26px; width: 56px; }
.bars-tick { position: absolute; left: 0; right: 8px; transform: translateY(50%); border-top: 1px dashed var(--border-hair); }
.bars-tick__lbl { position: absolute; right: 8px; top: -8px; font-family: 'JetBrains Mono', ui-monospace, monospace; font-size: 10px; color: var(--text-3); }

.bars-plot {
  position: relative; height: 100%;
  display: flex; align-items: flex-end; gap: 18px;
  padding-bottom: 26px; border-left: 1px solid var(--border-hair);
}
.bars-empty { align-self: center; margin: auto; width: 100%; text-align: center; }

.bar-group {
  flex: 1; min-width: 40px;
  display: flex; flex-direction: column; align-items: center; gap: 6px;
  position: relative; animation: barIn 500ms cubic-bezier(0.16, 1, 0.3, 1) both;
}
@keyframes barIn {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}
.bar-pair { width: 100%; height: 100%; display: flex; align-items: flex-end; justify-content: center; gap: 6px; }
.bar {
  width: 26px; border-radius: 3px 3px 0 0; position: relative;
  transition: transform 200ms ease, filter 200ms ease; min-height: 2px;
}
.bar:hover { transform: translateY(-2px); filter: brightness(1.1); }
.bar:hover::before {
  content: attr(data-v);
  position: absolute; bottom: 100%; left: 50%; transform: translate(-50%, -6px);
  background: var(--ink-900); color: var(--paper-50);
  padding: 4px 8px; border-radius: 4px;
  font-family: var(--font-mono); font-size: 11px; white-space: nowrap; z-index: 2;
}
.bar--in  { background: linear-gradient(180deg, var(--goldrod), var(--goldrod-lo)); }
.bar--out { background: linear-gradient(180deg, var(--vermilion), var(--clay)); }

.bar-lbl {
  position: absolute; bottom: -22px;
  font-family: var(--font-mono); font-size: 10.5px; color: var(--text-2); letter-spacing: 0.02em;
}
</style>
