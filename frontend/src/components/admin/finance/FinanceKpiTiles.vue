<script setup lang="ts">
import type { FinanceKpiItem } from './types'

defineProps<{ items: FinanceKpiItem[] }>()

function fmtMoney(v: number) {
  return '¥' + v.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
function fmtInt(v: number) { return String(Math.round(v)) }
</script>

<template>
  <div class="finance-tiles">
    <article
      v-for="k in items"
      :key="k.key"
      class="finance-tile"
      :class="`finance-tile--${k.accent}`"
    >
      <span class="finance-tile__icon">{{ k.icon }}</span>
      <div class="finance-tile__body">
        <p class="finance-tile__label">{{ k.label }}</p>
        <h3 class="finance-tile__val num">{{ k.isCount ? fmtInt(k.value) : fmtMoney(k.value) }}</h3>
      </div>
      <span class="finance-tile__bar"></span>
    </article>
  </div>
</template>

<style scoped>
.finance-tiles {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 14px;
}
.finance-tile {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: var(--bg-panel);
  border: 1px solid var(--border-hair);
  border-radius: var(--r-lg);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  transition: transform 220ms ease, box-shadow 220ms ease;
  animation: tileIn 400ms cubic-bezier(0.16, 1, 0.3, 1) both;
}
.finance-tile:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }
@keyframes tileIn {
  from { opacity: 0; transform: translateY(6px); }
  to   { opacity: 1; transform: translateY(0); }
}
.finance-tile__icon {
  width: 44px; height: 44px;
  display: grid; place-items: center;
  border-radius: 10px;
  font-size: 20px;
  font-family: var(--font-display);
  color: var(--paper-50);
  flex-shrink: 0;
}
.finance-tile--vermilion .finance-tile__icon { background: linear-gradient(135deg, var(--vermilion), var(--clay)); }
.finance-tile--goldrod   .finance-tile__icon { background: linear-gradient(135deg, var(--goldrod), var(--goldrod-lo)); }
.finance-tile--moss      .finance-tile__icon { background: linear-gradient(135deg, var(--moss), var(--moss-hi)); }
.finance-tile--ink       .finance-tile__icon { background: linear-gradient(135deg, var(--ink-800), var(--ink-600)); }
.finance-tile--clay      .finance-tile__icon { background: linear-gradient(135deg, var(--clay), var(--vermilion-lo)); }
.finance-tile--slate     .finance-tile__icon { background: linear-gradient(135deg, #4a6480, #6b83a0); }
.finance-tile__body { flex: 1; min-width: 0; }
.finance-tile__label {
  font-family: var(--font-mono); font-size: 11px; letter-spacing: 0.08em;
  color: var(--text-3); margin: 0; text-transform: uppercase;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.finance-tile__val {
  font-family: var(--font-mono); font-size: 22px; font-weight: 600;
  margin: 4px 0 0; color: var(--ink-900); letter-spacing: -0.01em;
}
.finance-tile__bar { position: absolute; left: 0; top: 0; bottom: 0; width: 3px; }
.finance-tile--vermilion .finance-tile__bar { background: var(--vermilion); }
.finance-tile--goldrod   .finance-tile__bar { background: var(--goldrod); }
.finance-tile--moss      .finance-tile__bar { background: var(--moss); }
.finance-tile--ink       .finance-tile__bar { background: var(--ink-700); }
.finance-tile--clay      .finance-tile__bar { background: var(--clay); }
.finance-tile--slate     .finance-tile__bar { background: #4a6480; }
</style>
