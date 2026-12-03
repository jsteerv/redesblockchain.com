import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Dashboard() {
  const [m, setM] = useState<{ published: number; drafts: number; views30d: number } | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api
      .metrics()
      .then(setM)
      .catch((e) => setError(e instanceof Error ? e.message : 'Error'))
  }, [])

  return (
    <main className="layout">
      <h1>Panel</h1>
      {error && <p className="error">{error}</p>}
      <div className="cards">
        <div className="card stat">
          <span className="muted">Publicados</span>
          <strong>{m?.published ?? '-'}</strong>
        </div>
        <div className="card stat">
          <span className="muted">Borradores</span>
          <strong>{m?.drafts ?? '-'}</strong>
        </div>
        <div className="card stat">
          <span className="muted">Visitas 30 d</span>
          <strong>{m?.views30d ?? '-'}</strong>
        </div>
      </div>
      <nav className="nav">
        <a href="/admin/articulos">Articulos</a>
        <a href="/">Volver al panel</a>
      </nav>
    </main>
  )
}
