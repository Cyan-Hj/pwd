import http from './http'

export const getBossOrders = () => http.get('/orders/my')
export const getBossRecords = () => http.get('/finance/boss-records')
export const getPlatformConfig = (key: string) => http.get('/platform/config', { params: { key } })
export const getPlatformBundle = () => http.get('/platform/bundle')
export const updatePlatformBundle = (payload: Record<string, unknown>) => http.put('/platform/bundle', payload)
export const getFinanceStatistics = () => http.get('/finance/statistics')
export const getPendingWithdrawals = () => http.get('/finance/withdraw/pending')
export const reviewWithdrawal = (id: number, payload: Record<string, unknown>) => http.post(`/finance/withdraw/${id}/review`, payload)

export const getLevels = (gameName?: string) =>
  http.get('/platform/levels', { params: gameName ? { gameName } : {} })
export const saveLevel = (payload: Record<string, unknown>, id?: number) =>
  id ? http.put(`/platform/levels/${id}`, payload) : http.post('/platform/levels', payload)
export const deleteLevel = (id: number) => http.delete(`/platform/levels/${id}`)

export const getServiceTypes = () => http.get('/platform/service-types')
export const saveServiceType = (payload: Record<string, unknown>, id?: number) =>
  id ? http.put(`/platform/service-types/${id}`, payload) : http.post('/platform/service-types', payload)

export const getReviewTags = () => http.get('/platform/review-tags')
export const saveReviewTag = (payload: Record<string, unknown>, id?: number) =>
  id ? http.put(`/platform/review-tags/${id}`, payload) : http.post('/platform/review-tags', payload)

export const getEscortItems = (gameName?: string) =>
  http.get('/platform/escort-items', { params: gameName ? { gameName } : {} })
export const saveEscortItem = (payload: Record<string, unknown>, id?: number) =>
  id ? http.put(`/platform/escort-items/${id}`, payload) : http.post('/platform/escort-items', payload)
export const deleteEscortItem = (id: number) => http.delete(`/platform/escort-items/${id}`)

export const getOperationLogs = () => http.get('/operation-logs')
