// 统一 CSV 导出：管理后台各页面共用，避免每页重复实现 Blob/下载逻辑
export interface CsvColumn<T> {
  label: string
  value: (row: T) => string | number | null | undefined
}

export function useCsvExport() {
  function exportCsv<T>(fileName: string, columns: CsvColumn<T>[], rows: T[]) {
    const headers = columns.map(c => c.label)
    const lines = rows.map(row =>
      columns.map(c => {
        const raw = c.value(row)
        return `"${String(raw ?? '').replace(/"/g, '""')}"`
      }).join(','),
    )
    // ﻿ BOM 保证 Excel 打开中文不乱码
    const csv = `﻿${headers.join(',')}\n${lines.join('\n')}`
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${fileName}-${Date.now()}.csv`
    a.click()
    URL.revokeObjectURL(url)
  }

  return { exportCsv }
}
