<script setup lang="ts">
import { computed } from 'vue'
import type { DistributionItem } from './types'

const props = defineProps<{ items: DistributionItem[] }>()

const distributionTotal = computed(() => props.items.reduce((s, x) => s + x.value, 0))

interface DonutSeg { d: string; color: string; label: string; value: number; percent: number }

const donutSegments = computed<DonutSeg[]>(() => {
  const total = distributionTotal.value || 1
  const cx = 100, cy = 100, r = 72, rInner = 46
  const palette = ['var(--vermilion)', 'var(--goldrod)', 'var(--moss)', 'var(--slate-blue)', 'var(--clay)']
  let angle = -Math.PI / 2
  return props.items.map((item, i) => {
    const ratio = item.value / total
    const sweep = ratio * Math.PI * 2
    const end = angle + sweep
    const large = sweep > Math.PI ? 1 : 0
    const x1 = cx + r * Math.cos(angle)
    const y1 = cy + r * Math.sin(angle)
    const x2 = cx + r * Math.cos(end)
    const y2 = cy + r * Math.sin(end)
    const x3 = cx + rInner * Math.cos(end)
    const y3 = cy + rInner * Math.sin(end)
    const x4 = cx + rInner * Math.cos(angle)
    const y4 = cy + rInner * Math.sin(angle)
    const d = `M ${x1} ${y1} A ${r} ${r} 0 ${large} 1 ${x2} ${y2} L ${x3} ${y3} A ${rInner} ${rInner} 0 ${large} 0 ${x4} ${y4} Z`
    angle = end
    return { d, color: palette[i % palette.length], label: item.label, value: item.value, percent: ratio * 100 }
  })
})

function fmtMoney(v: number) {
  return '¥' + v.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
</script>

<template>
  <section class="panel chart-panel">
    <header class="chart-panel__head">
      <div>
        <p class="eyebrow">Distribution · 收入结构</p>
        <h3>本月收入分布</h3>
      </div>
      <span class="chart-panel__total num">{{ fmtMoney(distributionTotal) }}</span>
    </header>

    <div class="donut-wrap">
      <svg viewBox="0 0 200 200" class="donut-svg">
        <template v-if="distributionTotal">
          <path
            v-for="(seg, i) in donutSegments"
            :key="i"
            :d="seg.d"
            :fill="seg.color"
            class="donut-slice"
            :style="{ animationDelay: `${i * 90}ms` }"
          />
        </template>
        <circle v-else cx="100" cy="100" r="60" fill="none" stroke="var(--border-hair)" stroke-width="26" />
        <text x="100" y="94" text-anchor="middle" class="donut-lbl-t">TOTAL</text>
        <text x="100" y="118" text-anchor="middle" class="donut-lbl-v">
          {{ distributionTotal ? '¥' + distributionTotal.toFixed(0) : '—' }}
        </text>
      </svg>

      <ul class="donut-legend">
        <li v-for="(seg, i) in donutSegments" :key="i">
          <span class="legend-dot" :style="{ background: seg.color }"></span>
          <span class="legend-label">{{ seg.label }}</span>
          <span class="legend-value num">{{ fmtMoney(seg.value) }}</span>
          <span class="legend-pct num">{{ seg.percent.toFixed(1) }}%</span>
        </li>
        <li v-if="!donutSegments.length" class="muted" style="justify-content: center">暂无收入数据</li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.chart-panel { padding: 22px 24px; display: flex; flex-direction: column; gap: 14px; min-height: 340px; }
.chart-panel__head {
  display: flex; justify-content: space-between; align-items: flex-end;
  padding-bottom: 12px; border-bottom: 1px solid var(--border-hair);
}
.chart-panel__head h3 {
  font-family: var(--font-display); font-size: 18px; font-weight: 500; margin: 4px 0 0;
}
.chart-panel__total {
  font-family: var(--font-mono); font-size: 18px; font-weight: 600; color: var(--vermilion);
}

.donut-wrap {
  display: grid; grid-template-columns: 210px 1fr;
  align-items: center; gap: 24px; flex: 1;
}
@media (max-width: 640px) { .donut-wrap { grid-template-columns: 1fr; justify-items: center; } }

.donut-svg { width: 210px; height: 210px; }
.donut-slice {
  transform-origin: 100px 100px;
  animation: donutIn 500ms cubic-bezier(0.16, 1, 0.3, 1) both;
  transition: opacity 200ms ease;
}
.donut-slice:hover { opacity: 0.85; }
@keyframes donutIn {
  from { opacity: 0; transform: scale(0.85); }
  to   { opacity: 1; transform: scale(1); }
}
.donut-lbl-t { font-family: 'JetBrains Mono', ui-monospace, monospace; font-size: 9.5px; letter-spacing: 0.16em; fill: var(--text-3); }
.donut-lbl-v { font-family: var(--font-mono); font-size: 18px; font-weight: 600; fill: var(--ink-900); }

.donut-legend { list-style: none; padding: 0; margin: 0; display: grid; gap: 10px; }
.donut-legend li {
  display: grid; grid-template-columns: 12px 1fr auto auto;
  align-items: center; gap: 10px; padding: 6px 0;
  border-bottom: 1px dashed var(--border-hair); font-size: 13px;
}
.donut-legend li:last-child { border-bottom: none; }
.legend-dot { width: 10px; height: 10px; border-radius: 3px; }
.legend-label { color: var(--ink-800); }
.legend-value { font-family: var(--font-mono); font-size: 12.5px; color: var(--ink-700); }
.legend-pct { font-family: var(--font-mono); font-size: 11.5px; color: var(--text-3); min-width: 44px; text-align: right; }
</style>
