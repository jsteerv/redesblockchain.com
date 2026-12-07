import { Link, Outlet } from 'react-router-dom'
import { useSesion } from '../auth'

/** Cabecera común del panel: navegación, usuario de la sesión y salida. */
export default function Layout() {
  const { usuario, salir } = useSesion()

  return (
    <>
      <header className="cabecera">
        <nav aria-label="Principal" className="nav">
          <Link to="/">Panel</Link>
          <Link to="/articulos">Artículos</Link>
          <Link to="/medios">Medios</Link>
          {/* Los mensajes y los correos de visitantes son datos personales: solo el ADMIN. */}
          {usuario?.roles.includes('ADMIN') && <Link to="/comunidad">Comunidad</Link>}
        </nav>
        <div className="sesion">
          <span className="muted">{usuario?.email}</span>
          <button type="button" className="secundario" onClick={() => void salir()}>
            Salir
          </button>
        </div>
      </header>
      <main className="contenido">
        <Outlet />
      </main>
    </>
  )
}
