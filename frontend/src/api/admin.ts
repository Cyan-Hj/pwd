import http from './http'

export const getPendingPlayers = () => http.get('/players/manage')
export const approvePlayer = (id: number) => http.post(`/players/${id}/approve`)
export const createCustomerService = (payload: { phone: string; nickname: string; role: 'CUSTOMER_SERVICE' }) =>
  http.post('/users/customer-service', { ...payload, phone: payload.phone.replace(/\s+/g, '').trim() })
export const getManagementPlayers = () => http.get('/management/players')
export const getManagementBosses = () => http.get('/management/bosses')
export const getManagementCustomerServices = () => http.get('/management/customer-services')

export const updateManagedUserStatus = (role: 'PLAYER' | 'BOSS' | 'CUSTOMER_SERVICE', id: number, status: 'ACTIVE' | 'DISABLED') =>
  http.put(`/management/${role}/${id}/status`, { status })

export const updateManagedPlayer = (id: number, payload: Record<string, unknown>) =>
  http.put(`/management/players/${id}`, payload)

export const updateManagedPlayerDeposit = (id: number, deposit: number) =>
  http.put(`/management/players/${id}/deposit`, { deposit })

export const updateManagedBoss = (id: number, payload: Record<string, unknown>) =>
  http.put(`/management/bosses/${id}`, payload)

export const adjustManagedBossBalance = (id: number, delta: number) =>
  http.put(`/management/bosses/${id}/balance`, { delta })

// 服务等级字典（管理员编辑陪玩时用来选择等级）
export const getServiceLevels = () => http.get('/platform/levels')

// 派单人列表：客服 + 管理员
export const getDispatcherOptions = () => http.get('/management/cs-and-admin')