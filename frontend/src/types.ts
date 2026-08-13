export interface PokemonStat {
  name: string
  baseStat: number
}

export interface Pokemon {
  id?: number
  pokeApiId: number
  name: string
  spriteUrl?: string
  imageUrl?: string
  categories: string[]
  mass: number
  skills: string[]
  stats: PokemonStat[]
  description?: string
  evolutionLine?: string[]
  localizedName?: string
  region?: string
  internalTag?: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface PokemonSuggestion {
  pokeApiId: number | null
  name: string
}

export interface AuthResponse {
  token: string
  username: string
  email: string
  role: string
}
