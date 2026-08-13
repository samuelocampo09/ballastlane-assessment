import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../api'
import type { Pokemon } from '../types'

export default function CatalogPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const pageParam = Number(searchParams.get('page') ?? '0')
  const page = Number.isFinite(pageParam) && pageParam > 0 ? Math.floor(pageParam) : 0
  const [totalPages, setTotalPages] = useState(0)
  const [items, setItems] = useState<Pokemon[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  function goToPage(nextPage: number) {
    const safePage = Math.max(0, nextPage)
    if (safePage <= 0) {
      setSearchParams({})
      return
    }
    setSearchParams({ page: String(safePage) })
  }

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setItems([])
    setError(null)
    api.listCatalog(page)
      .then((response) => {
        if (cancelled) return
        setItems(response.content)
        setTotalPages(response.totalPages)
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof Error ? err.message : 'Failed to load catalog')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [page])

  return (
    <section className="page">
      <div className="page-header">
        <div>
          <p className="eyebrow">User Story 01</p>
          <h1>Pokemon Catalog</h1>
          <p className="lede">Paginated browse with sprite, category, mass, and skills from PokeAPI.</p>
        </div>
      </div>

      {loading && (
        <div className="loading-state" role="status" aria-live="polite" aria-busy="true">
          <span className="spinner" aria-hidden="true" />
          <span className="sr-only">Loading catalog</span>
        </div>
      )}

      {!loading && error && <p className="error">{error}</p>}

      {!loading && !error && (
        <>
          <div className="grid">
            {items.map((pokemon) => (
              <Link
                key={pokemon.pokeApiId}
                to={`/pokemon/${pokemon.name}`}
                state={{ page }}
                className="poke-tile"
              >
                <img src={pokemon.spriteUrl} alt={pokemon.name} />
                <div>
                  <h2>{pokemon.name}</h2>
                  <p className="meta">{pokemon.categories?.join(' · ')}</p>
                  <p className="meta">Mass: {pokemon.mass} kg</p>
                  <p className="skills">{pokemon.skills?.join(', ')}</p>
                </div>
              </Link>
            ))}
          </div>

          <div className="pager">
            <button type="button" disabled={page <= 0} onClick={() => goToPage(page - 1)}>
              Previous
            </button>
            <span>
              Page {page + 1} of {Math.max(totalPages, 1)}
            </span>
            <button
              type="button"
              disabled={page + 1 >= totalPages}
              onClick={() => goToPage(page + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </section>
  )
}
