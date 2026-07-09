import http from './http'
import type { LoginResponse, UserProfile } from '../types/auth'

const normalizePhone = (phone: string) => phone.replace(/\s+/g, '').trim()

export const sendCode = (phone: string) =>
  http.post('/auth/send-code', { phone: normalizePhone(phone) })

export const login = (phone: string, code: string) =>
  http.post<never, { success: boolean; data: LoginResponse; message: string }>('/auth/login', { phone: normalizePhone(phone), code })

export const loginByPassword = (phone: string, password: string) =>
  http.post<never, { success: boolean; data: LoginResponse; message: string }>('/auth/login', { phone: normalizePhone(phone), password })

export const getMe = () =>
  http.get<never, { success: boolean; data: UserProfile; message: string }>('/users/me')

export const updatePassword = (password: string) =>
  http.put<never, { success: boolean; data: UserProfile; message: string }>('/users/me/password', { password })
