import type { AuthResponse, PageResponse, Pokemon, PokemonSuggestion } from './types'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''

async function request<T>(path: string, options: RequestInit = {}, token?: string | null): Promise<T> {
  const headers = new Headers(options.headers)
  headers.set('Content-Type', 'application/json')
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers })
  if (response.status === 204) {
    return undefined as T
  }

  const data = await response.json().catch(() => ({}))
  if (!response.ok) {
    const message = data.message || `Request failed (${response.status})`
    throw new Error(message)
  }
  return data as T
}

export const api = {
  login: (username: string, password: string) =>
    request<AuthResponse>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  register: (username: string, email: string, password: string) =>
    request<AuthResponse>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, email, password }),
    }),

  listCatalog: (page: number, size = 12) =>
    request<PageResponse<Pokemon>>(`/api/pokemon?page=${page}&size=${size}`),

  getCatalogDetails: (nameOrId: string) =>
    request<Pokemon>(`/api/pokemon/${encodeURIComponent(nameOrId)}`),

  suggestCatalog: (query: string, limit = 8) =>
    request<PokemonSuggestion[]>(
      `/api/pokemon/suggestions?q=${encodeURIComponent(query)}&limit=${limit}`,
    ),

  listLocal: (token: string) =>
    request<Pokemon[]>('/api/local/pokemon', {}, token),

  syncLocal: (nameOrId: string, token: string) =>
    request<Pokemon>(`/api/local/pokemon/sync/${encodeURIComponent(nameOrId)}`, { method: 'POST' }, token),

  updateLocal: (
    id: number,
    payload: { localizedName: string; region: string; internalTag: string },
    token: string,
  ) =>
    request<Pokemon>(`/api/local/pokemon/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }, token),

  deleteLocal: (id: number, token: string) =>
    request<void>(`/api/local/pokemon/${id}`, { method: 'DELETE' }, token),
}
