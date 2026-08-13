import {
  createContext,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { api } from '../api'
import type { AuthResponse } from '../types'

interface AuthState {
  token: string | null
  username: string | null
  login: (username: string, password: string) => Promise<void>
  register: (username: string, email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthState | undefined>(undefined)
const STORAGE_KEY = 'pokemon-hub-auth'

function loadStoredAuth(): AuthResponse | null {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as AuthResponse
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const stored = loadStoredAuth()
  const [token, setToken] = useState<string | null>(stored?.token ?? null)
  const [username, setUsername] = useState<string | null>(stored?.username ?? null)

  const persist = (auth: AuthResponse | null) => {
    if (!auth) {
      localStorage.removeItem(STORAGE_KEY)
      setToken(null)
      setUsername(null)
      return
    }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(auth))
    setToken(auth.token)
    setUsername(auth.username)
  }

  const value = useMemo<AuthState>(() => ({
    token,
    username,
    login: async (user, password) => {
      const auth = await api.login(user, password)
      persist(auth)
    },
    register: async (user, email, password) => {
      const auth = await api.register(user, email, password)
      persist(auth)
    },
    logout: () => persist(null),
  }), [token, username])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return ctx
}
