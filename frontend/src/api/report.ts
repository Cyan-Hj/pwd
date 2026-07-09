import http from './http'

export const getAllServiceRecords = () => http.get('/service-records')
export const getPendingServiceRecords = () => http.get('/service-records/pending')
export const auditServiceRecord = (id: number, payload: { approved: boolean; rejectReason?: string }) =>
  http.post(`/service-records/${id}/audit`, payload)
export const batchAuditServiceRecords = (ids: number[]) => http.post('/service-records/batch-audit', ids)
