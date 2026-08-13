import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../auth/AuthContext'
import type { Pokemon } from '../types'

export default function DetailPage() {
  const { name = '' } = useParams()
  const location = useLocation()
  const catalogPage = (location.state as { page?: number } | null)?.page ?? 0
  const catalogPath = catalogPage > 0 ? `/?page=${catalogPage}` : '/'
  const { token } = useAuth()
  const [pokemon, setPokemon] = useState<Pokemon | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [syncMessage, setSyncMessage] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    api.getCatalogDetails(name)
      .then((data) => {
        if (!cancelled) {
          setPokemon(data)
          setError(null)
        }
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load details')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [name])

  async function syncLocal() {
    if (!token || !pokemon) return
    try {
      const saved = await api.syncLocal(pokemon.name, token)
      setSyncMessage(`Synced to local collection as #${saved.id}`)
    } catch (err) {
      setSyncMessage(err instanceof Error ? err.message : 'Sync failed')
    }
  }

  if (loading) {
    return (
      <div className="loading-state" role="status" aria-live="polite" aria-busy="true">
        <span className="spinner" aria-hidden="true" />
        <span className="sr-only">Loading details</span>
      </div>
    )
  }
  if (error) return <p className="error">{error}</p>
  if (!pokemon) return null

  return (
    <section className="page detail">
      <Link to={catalogPath} className="back-link">← Back to catalog</Link>
      <div className="detail-layout">
        <img className="hero-art" src={pokemon.imageUrl || pokemon.spriteUrl} alt={pokemon.name} />
        <div>
          <p className="eyebrow">User Story 02</p>
          <h1>{pokemon.name}</h1>
          <p className="lede">{pokemon.description}</p>
          <p className="meta">Categories: {pokemon.categories?.join(', ')}</p>
          <p className="meta">Mass: {pokemon.mass} kg</p>
          <p className="meta">Skills: {pokemon.skills?.join(', ')}</p>

          <h2>Base stats</h2>
          <ul className="stat-list">
            {pokemon.stats?.map((stat) => (
              <li key={stat.name}>
                <span>{stat.name}</span>
                <strong>{stat.baseStat}</strong>
              </li>
            ))}
          </ul>

          <h2>Evolution line</h2>
          <p className="evolution">{pokemon.evolutionLine?.join(' → ')}</p>

          <div className="detail-actions">
            {token ? (
              <button type="button" onClick={syncLocal}>Sync to local DB</button>
            ) : (
              <Link to="/login" className="action-btn">Sign in to sync locally</Link>
            )}
            {syncMessage && <p className="muted">{syncMessage}</p>}
          </div>
        </div>
      </div>
    </section>
  )
}
