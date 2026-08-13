import { useState } from 'react'
import { Link, Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth/AuthContext'
import CatalogPage from './pages/CatalogPage'
import DetailPage from './pages/DetailPage'
import LocalCollectionPage from './pages/LocalCollectionPage'
import LoginPage from './pages/LoginPage'

function Shell({ children }: { children: React.ReactNode }) {
  const { username, logout, token } = useAuth()
  const [navOpen, setNavOpen] = useState(false)

  const closeNav = () => setNavOpen(false)

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-main">
          <Link to="/" className="brand" onClick={closeNav}>
            <span className="brand-mark">BL</span>
            <span className="brand-text">Pokemon Hub</span>
          </Link>
          <button
            type="button"
            className="nav-toggle ghost-btn"
            aria-expanded={navOpen}
            aria-controls="site-nav"
            onClick={() => setNavOpen((open) => !open)}
          >
            <span className="sr-only">{navOpen ? 'Close menu' : 'Open menu'}</span>
            <span aria-hidden="true">{navOpen ? '✕' : '☰'}</span>
          </button>
        </div>
        <nav id="site-nav" className={`nav${navOpen ? ' is-open' : ''}`}>
          <Link to="/" onClick={closeNav}>Catalog</Link>
          <Link to="/local" onClick={closeNav}>Local Collection</Link>
          {token ? (
            <button type="button" className="ghost-btn sign-out-btn" onClick={() => { logout(); closeNav() }}>
              Sign out
              {username ? <span className="sign-out-user"> ({username})</span> : null}
            </button>
          ) : (
            <Link to="/login" className="primary-link" onClick={closeNav}>Sign in</Link>
          )}
        </nav>
      </header>
      <main className="content">{children}</main>
    </div>
  )
}

function Protected({ children }: { children: React.ReactNode }) {
  const { token } = useAuth()
  if (!token) {
    return <Navigate to="/login" replace />
  }
  return <>{children}</>
}

export default function App() {
  return (
    <Shell>
      <Routes>
        <Route path="/" element={<CatalogPage />} />
        <Route path="/pokemon/:name" element={<DetailPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/local"
          element={(
            <Protected>
              <LocalCollectionPage />
            </Protected>
          )}
        />
      </Routes>
    </Shell>
  )
}
