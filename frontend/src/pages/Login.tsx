import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useSesion } from '../auth'
import { mensajeDe } from '../errores'
import Marca from '../components/Marca'

/** Correo del ADMIN con el que arranca el campo: el sitio es de pruebas y no hay que escribirlo. */
const CORREO_POR_DEFECTO = 'admin@redesblockchain.com'

export default function Login() {
  const { usuario, cargando, entrar } = useSesion()
  const navigate = useNavigate()
  const [email, setEmail] = useState(CORREO_POR_DEFECTO)
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  if (!cargando && usuario) {
    return <Navigate to="/" replace />
  }

  async function enviar(event: React.FormEvent) {
    event.preventDefault()
    setEnviando(true)
    setError(null)
    try {
      await entrar(email, password)
      navigate('/', { replace: true })
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="acceso">
      <div className="suelo" aria-hidden="true" />
      <div className="horizonte" aria-hidden="true" />
      <form onSubmit={enviar} className="tarjeta">
        <h1>
          <Marca className="marca--centro" />
        </h1>
        <p className="muted">Panel de administración</p>
        <label htmlFor="email">Correo</label>
        <input
          id="email"
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          autoComplete="username"
          required
        />
        <label htmlFor="password">Contraseña</label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          autoComplete="current-password"
          required
        />
        {error && (
          <p role="alert" className="error">
            {error}
          </p>
        )}
        <button type="submit" disabled={enviando}>
          {enviando ? 'Entrando…' : 'Entrar'}
        </button>
      </form>
    </main>
  )
}
