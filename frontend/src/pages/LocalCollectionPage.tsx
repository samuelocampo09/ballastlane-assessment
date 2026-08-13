import { FormEvent, KeyboardEvent, useEffect, useRef, useState } from 'react'
import { api } from '../api'
import { useAuth } from '../auth/AuthContext'
import type { Pokemon, PokemonSuggestion } from '../types'

interface EditState {
  localizedName: string
  region: string
  internalTag: string
}

export default function LocalCollectionPage() {
  const { token } = useAuth()
  const [items, setItems] = useState<Pokemon[]>([])
  const [query, setQuery] = useState('')
  const [suggestions, setSuggestions] = useState<PokemonSuggestion[]>([])
  const [showSuggestions, setShowSuggestions] = useState(false)
  const [activeSuggestion, setActiveSuggestion] = useState(-1)
  const [syncing, setSyncing] = useState(false)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [editForm, setEditForm] = useState<EditState>({
    localizedName: '',
    region: '',
    internalTag: '',
  })
  const [error, setError] = useState<string | null>(null)
  const [message, setMessage] = useState<string | null>(null)
  const searchWrapRef = useRef<HTMLDivElement>(null)
  const debounceRef = useRef<number | null>(null)

  async function refresh() {
    if (!token) return
    const data = await api.listLocal(token)
    setItems(data)
  }

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : 'Failed to load local data'))
  }, [token])

  useEffect(() => {
    function onPointerDown(event: MouseEvent) {
      if (!searchWrapRef.current?.contains(event.target as Node)) {
        setShowSuggestions(false)
        setActiveSuggestion(-1)
      }
    }
    document.addEventListener('mousedown', onPointerDown)
    return () => document.removeEventListener('mousedown', onPointerDown)
  }, [])

  useEffect(() => {
    if (debounceRef.current) {
      window.clearTimeout(debounceRef.current)
    }

    const term = query.trim()
    if (term.length < 1) {
      setSuggestions([])
      setShowSuggestions(false)
      setActiveSuggestion(-1)
      return
    }

    debounceRef.current = window.setTimeout(() => {
      api.suggestCatalog(term)
        .then((results) => {
          setSuggestions(results)
          setShowSuggestions(results.length > 0)
          setActiveSuggestion(-1)
        })
        .catch(() => {
          setSuggestions([])
          setShowSuggestions(false)
        })
    }, 200)

    return () => {
      if (debounceRef.current) {
        window.clearTimeout(debounceRef.current)
      }
    }
  }, [query])

  async function onSyncFromCatalog(event: FormEvent) {
    event.preventDefault()
    if (!token) return

    const nameOrId = query.trim()
    if (!nameOrId) {
      setError('Enter a Pokemon name or id from the catalog')
      return
    }

    setSyncing(true)
    setError(null)
    setMessage(null)
    setShowSuggestions(false)
    try {
      const catalogPokemon = await api.getCatalogDetails(nameOrId)
      const saved = await api.syncLocal(catalogPokemon.name, token)
      setMessage(`Synced ${saved.name} from catalog to local collection`)
      setQuery('')
      setSuggestions([])
      await refresh()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not find or sync that Pokemon')
    } finally {
      setSyncing(false)
    }
  }

  function selectSuggestion(suggestion: PokemonSuggestion) {
    setQuery(suggestion.name)
    setShowSuggestions(false)
    setActiveSuggestion(-1)
    setError(null)
  }

  function onSearchKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (!showSuggestions || suggestions.length === 0) return

    if (event.key === 'ArrowDown') {
      event.preventDefault()
      setActiveSuggestion((current) => (current + 1) % suggestions.length)
    } else if (event.key === 'ArrowUp') {
      event.preventDefault()
      setActiveSuggestion((current) => (current <= 0 ? suggestions.length - 1 : current - 1))
    } else if (event.key === 'Enter' && activeSuggestion >= 0) {
      event.preventDefault()
      selectSuggestion(suggestions[activeSuggestion])
    } else if (event.key === 'Escape') {
      setShowSuggestions(false)
      setActiveSuggestion(-1)
    }
  }

  function clearQuery() {
    setQuery('')
    setSuggestions([])
    setShowSuggestions(false)
    setActiveSuggestion(-1)
    setError(null)
  }

  function startEdit(pokemon: Pokemon) {
    if (!pokemon.id) return
    setEditingId(pokemon.id)
    setEditForm({
      localizedName: pokemon.localizedName || '',
      region: pokemon.region || '',
      internalTag: pokemon.internalTag || '',
    })
  }

  async function onSave(event: FormEvent) {
    event.preventDefault()
    if (!token || editingId == null) return
    try {
      await api.updateLocal(editingId, editForm, token)
      setEditingId(null)
      setMessage('Local Pokemon updated')
      await refresh()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Update failed')
    }
  }

  async function onDelete(id?: number) {
    if (!token || !id) return
    try {
      await api.deleteLocal(id, token)
      if (editingId === id) setEditingId(null)
      setMessage('Deleted local Pokemon')
      await refresh()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Delete failed')
    }
  }

  return (
    <section className="page">
      <div className="page-header">
        <div>
          <p className="eyebrow">User Stories 03 & 04</p>
          <h1>Local Collection</h1>
          <p className="lede">
            Synchronize PokeAPI data into the relational store and manage proprietary fields.
          </p>
        </div>
      </div>

      <form className="search-bar" onSubmit={onSyncFromCatalog}>
        <div className="search-autocomplete" ref={searchWrapRef}>
          <label className="search-field">
            <span className="sr-only">Find Pokemon in catalog by name or id</span>
            <span className="search-icon" aria-hidden="true">⌕</span>
            <input
              value={query}
              onChange={(e) => {
                setQuery(e.target.value)
                setError(null)
              }}
              onFocus={() => {
                if (suggestions.length > 0) setShowSuggestions(true)
              }}
              onKeyDown={onSearchKeyDown}
              placeholder="Find Pokemon by name or id…"
              autoComplete="off"
              role="combobox"
              aria-expanded={showSuggestions}
              aria-controls="catalog-suggestions"
              aria-autocomplete="list"
              required
            />
            {query && (
              <button type="button" className="search-clear" onClick={clearQuery} aria-label="Clear">
                ×
              </button>
            )}
          </label>

          {showSuggestions && suggestions.length > 0 && (
            <ul id="catalog-suggestions" className="suggestion-list" role="listbox">
              {suggestions.map((suggestion, index) => (
                <li key={`${suggestion.pokeApiId}-${suggestion.name}`} role="option" aria-selected={index === activeSuggestion}>
                  <button
                    type="button"
                    className={`suggestion-item${index === activeSuggestion ? ' is-active' : ''}`}
                    onMouseDown={(event) => event.preventDefault()}
                    onClick={() => selectSuggestion(suggestion)}
                  >
                    <span className="suggestion-name">{suggestion.name}</span>
                    {suggestion.pokeApiId != null && (
                      <span className="suggestion-id">#{suggestion.pokeApiId}</span>
                    )}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
        <button type="submit" disabled={syncing || !query.trim()}>
          {syncing ? 'Syncing…' : 'Sync to local'}
        </button>
      </form>

      {error && <p className="error">{error}</p>}
      {message && <p className="muted">{message}</p>}

      <div className="local-list">
        {items.map((pokemon) => {
          const isFlipped = editingId === pokemon.id

          return (
            <div key={pokemon.id} className={`local-card${isFlipped ? ' is-flipped' : ''}`}>
              <div className="local-card-inner">
                <article className="poke-tile local-face local-face-front">
                  <img src={pokemon.spriteUrl} alt={pokemon.name} />
                  <div>
                    <h2>{pokemon.localizedName || pokemon.name}</h2>
                    <p className="meta">API name: {pokemon.name}</p>
                    <p className="meta">Region: {pokemon.region}</p>
                    <p className="meta">Tag: {pokemon.internalTag}</p>
                    <div className="row-actions">
                      <button type="button" className="ghost-btn" onClick={() => startEdit(pokemon)}>
                        Edit
                      </button>
                      <button type="button" className="danger-btn" onClick={() => onDelete(pokemon.id)}>
                        Delete
                      </button>
                    </div>
                  </div>
                </article>

                <form className="form edit-form local-face local-face-back" onSubmit={onSave}>
                  <p className="eyebrow">Edit fields</p>
                  <label>
                    Localized name
                    <input
                      value={isFlipped ? editForm.localizedName : (pokemon.localizedName || '')}
                      onChange={(e) => setEditForm({ ...editForm, localizedName: e.target.value })}
                      required
                      readOnly={!isFlipped}
                    />
                  </label>
                  <label>
                    Region
                    <input
                      value={isFlipped ? editForm.region : (pokemon.region || '')}
                      onChange={(e) => setEditForm({ ...editForm, region: e.target.value })}
                      required
                      readOnly={!isFlipped}
                    />
                  </label>
                  <label>
                    Internal tag
                    <input
                      value={isFlipped ? editForm.internalTag : (pokemon.internalTag || '')}
                      onChange={(e) => setEditForm({ ...editForm, internalTag: e.target.value })}
                      required
                      readOnly={!isFlipped}
                    />
                  </label>
                  <div className="row-actions">
                    <button type="submit" disabled={!isFlipped}>Save</button>
                    <button type="button" className="ghost-btn" onClick={() => setEditingId(null)}>
                      Cancel
                    </button>
                  </div>
                </form>
              </div>
            </div>
          )
        })}
      </div>
    </section>
  )
}
