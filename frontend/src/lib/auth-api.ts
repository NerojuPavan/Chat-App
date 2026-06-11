import { apiFetch } from '@/lib/api'

export interface User {
  id: number
  email: string
  firstName: string
  lastName: string
  createdAt: string
  authProvider?: 'LOCAL' | 'GOOGLE'
  avatarUrl?: string | null
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  user: User
}

export interface RegisterPayload {
  email: string
  password: string
  firstName: string
  lastName: string
}

export interface LoginPayload {
  email: string
  password: string
}

export function register(payload: RegisterPayload) {
  return apiFetch<AuthResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function login(payload: LoginPayload) {
  return apiFetch<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getMe() {
  return apiFetch<User>('/api/auth/me')
}

export function logout(refreshToken: string) {
  return apiFetch<void>('/api/auth/logout', {
    method: 'POST',
    headers: { 'X-Refresh-Token': refreshToken },
  })
}

export function googleLogin(idToken: string) {
  return apiFetch<AuthResponse>('/api/auth/google', {
    method: 'POST',
    body: JSON.stringify({ idToken }),
  })
}
