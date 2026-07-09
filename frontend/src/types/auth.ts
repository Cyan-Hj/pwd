export type UserRole = 'BOSS' | 'PLAYER' | 'CUSTOMER_SERVICE' | 'ADMIN'

export interface LoginResponse {
  userId: number
  role: UserRole
  token: string
  status: string
}

export interface UserProfile {
  id: number
  phone: string
  nickname: string
  role: UserRole
  status: string
  playerNo?: string
  bio?: string
  gender?: string
  serviceRegion?: string
  serviceTags?: string
  availableHours?: string
  totalIncome?: number
  availableBalance?: number
  levelName?: string
  pricePerHour?: number
  avatar?: string
  onlineStatus?: string
  rating?: number
  totalOrders?: number
}
