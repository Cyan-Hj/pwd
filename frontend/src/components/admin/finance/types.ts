// 财务展示页共享类型：集中放置，避免在 SFC 内混合 script 导出导致 Volar 解析异常。
export interface FinanceKpiItem {
  key: string
  label: string
  value: number
  accent: 'vermilion' | 'goldrod' | 'moss' | 'ink' | 'clay' | 'slate'
  icon: string
  isCount?: boolean
}

export interface DistributionItem {
  label: string
  value: number
}

export interface MonthlyFlow {
  month: string
  income: number
  expense: number
}
