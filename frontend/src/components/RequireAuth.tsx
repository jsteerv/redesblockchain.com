import { Navigate, Outlet } from 'react-router-dom'
import { useSesion } from '../auth'

/** Protege las rutas del panel: sin sesión, redirige al login. */
export default function RequireAuth() {
  const { usuario, cargando } = useSesion()
  if (cargando) {
    return <p role="status">Comprobando la sesión…</p>
  }
  if (!usuario) {
    return <Navigate to="/login" replace />
  }
  return <Outlet />
}
