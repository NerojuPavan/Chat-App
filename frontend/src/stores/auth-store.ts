import { create } from 'zustand'
import * as authApi from '@/lib/auth-api'
import type { User } from '@/lib/auth-api'

const STORAGE_KEY = 'auth'

interface StoredAuth {
  accessToken: string
  refreshToken: string
  user: User | null
}

interface AuthState {
  user: User | null
  accessToken: string | null
  refreshToken: string | null
  isAuthenticated: boolean
  isLoading: boolean
  hydrateFromStorage: () => void
  setTokens: (accessToken: string, refreshToken: string) => void
  setAuth: (accessToken: string, refreshToken: string, user: User) => void
  login: (email: string, password: string) => Promise<void>
  loginWithGoogle: (idToken: string) => Promise<void>
  register: (payload: authApi.RegisterPayload) => Promise<void>
  fetchUser: () => Promise<void>
  logout: () => Promise<void>
}

function persist(state: StoredAuth) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state))
}

function loadFromStorage(): StoredAuth | null {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as StoredAuth
  } catch {
    return null
  }
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  accessToken: null,
  refreshToken: null,
  isAuthenticated: false,
  isLoading: false,

  hydrateFromStorage: () => {
    const stored = loadFromStorage()
    if (stored?.accessToken && stored.refreshToken) {
      set({
        accessToken: stored.accessToken,
        refreshToken: stored.refreshToken,
        user: stored.user,
        isAuthenticated: true,
      })
    }
  },

  setTokens: (accessToken, refreshToken) => {
    const { user } = get()
    set({ accessToken, refreshToken, isAuthenticated: true })
    persist({ accessToken, refreshToken, user })
  },

  setAuth: (accessToken, refreshToken, user) => {
    set({ accessToken, refreshToken, user, isAuthenticated: true })
    persist({ accessToken, refreshToken, user })
  },

  login: async (email, password) => {
    set({ isLoading: true })
    try {
      const response = await authApi.login({ email, password })
      get().setAuth(response.accessToken, response.refreshToken, response.user)
    } finally {
      set({ isLoading: false })
    }
  },

  loginWithGoogle: async (idToken) => {
    set({ isLoading: true })
    try {
      const response = await authApi.googleLogin(idToken)
      get().setAuth(response.accessToken, response.refreshToken, response.user)
    } finally {
      set({ isLoading: false })
    }
  },

  register: async (payload) => {
    set({ isLoading: true })
    try {
      const response = await authApi.register(payload)
      get().setAuth(response.accessToken, response.refreshToken, response.user)
    } finally {
      set({ isLoading: false })
    }
  },

  fetchUser: async () => {
    const { accessToken } = get()
    if (!accessToken) return

    set({ isLoading: true })
    try {
      const user = await authApi.getMe()
      const { refreshToken } = get()
      set({ user, isAuthenticated: true })
      if (refreshToken) {
        persist({ accessToken, refreshToken, user })
      }
    } catch {
      await get().logout()
    } finally {
      set({ isLoading: false })
    }
  },

  logout: async () => {
    const { refreshToken } = get()
    if (refreshToken) {
      try {
        await authApi.logout(refreshToken)
      } catch {
        // Clear local state even if server logout fails
      }
    }
    localStorage.removeItem(STORAGE_KEY)
    set({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
    })
  },
}))
