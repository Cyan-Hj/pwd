import http from './http'

export const updatePlayerProfile = (payload: {
  nickname: string
  gender?: string
  bio?: string
  serviceRegion?: string
  serviceTags?: string
  availableHours?: string
}) => http.put('/players/me/profile', payload)

export const createServiceRecord = (payload: Record<string, unknown>) => http.post('/service-records', payload)
export const updateRejectedServiceRecord = (id: number, payload: Record<string, unknown>) => http.put(`/service-records/${id}`, payload)
export const getMyServiceRecords = () => http.get('/service-records/my')
export const getServiceRecordDetail = (id: number) => http.get(`/service-records/${id}`)
export const getMyIncomeRecords = () => http.get('/finance/my-records')
export const getMyWithdrawals = () => http.get('/finance/withdraw/my')
export const createWithdrawal = (payload: Record<string, unknown>) => http.post('/finance/withdraw', payload)
export const getPlayerOptions = () => http.get('/players/options')
export const getPlayers = () => http.get('/players')
export const getPlayerProfile = (id: number) => http.get(`/players/${id}`)
export const searchPlayers = (q: string) => http.get('/players/search', { params: { q } })
export const getEscortItems = (gameName: string) => http.get('/platform/escort-items', { params: { gameName } })
export const getServiceLevels = (gameName: string) => http.get('/platform/levels', { params: { gameName } })
export const getServiceTypes = () => http.get('/platform/service-types')
export const getMyVoices = () => http.get('/player-content/voices/me')
export const saveMyVoice = (payload: Record<string, unknown>) => http.post('/player-content/voices/me', payload)
export const getMyPhotos = () => http.get('/player-content/photos/me')
export const saveMyPhoto = (payload: Record<string, unknown>) => http.post('/player-content/photos/me', payload)
export const getMyReviews = () => http.get('/player-content/reviews/me')
export const saveReview = (payload: Record<string, unknown>) => http.post('/player-content/reviews', payload)
