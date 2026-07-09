// 财务报表导出：从财务展示页下沉的导出逻辑，页面不再直接持有 Blob/下载细节
export interface FinanceKpi { label: string; value: number; isCount?: boolean }
export interface FinanceDistribution { label: string; value: number }
export interface FinanceMonthly { month: string; income: number; expense: number }

export interface FinanceExportInput {
  kpis: FinanceKpi[]
  distribution: FinanceDistribution[]
  monthly: FinanceMonthly[]
}

function fmtMoney(v: number) {
  return '¥' + v.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
function fmtInt(v: number) {
  return String(Math.round(v))
}

export function useFinanceExport() {
  function exportReport(input: FinanceExportInput) {
    const kpiLines = input.kpis.map(k =>
      [k.label, k.isCount ? fmtInt(k.value) : fmtMoney(k.value)].join(','),
    )
    const distLines = ['收入结构,金额', ...input.distribution.map(d => [d.label, d.value.toFixed(2)].join(','))]
    const monthLines = ['月份,收入,支出', ...input.monthly.map(m => [m.month, m.income.toFixed(2), m.expense.toFixed(2)].join(','))]
    const csv = `﻿财务KPI,数值\n${kpiLines.join('\n')}\n\n${distLines.join('\n')}\n\n${monthLines.join('\n')}`
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `finance-report-${Date.now()}.csv`
    a.click()
    URL.revokeObjectURL(url)
  }

  return { exportReport }
}
