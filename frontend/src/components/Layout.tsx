import { Link, NavLink, Outlet } from 'react-router-dom'
import { useSesion } from '../auth'
import Marca from './Marca'

/** Cabecera común del panel: marca, navegación, usuario de la sesión y salida. */
export default function Layout() {
  const { usuario, salir } = useSesion()

  return (
    <>
      <header className="cabecera">
        <Link to="/" className="marca__enlace">
          <Marca />
          <span className="marca__panel">Panel</span>
        </Link>
        <nav aria-label="Principal" className="nav">
          <NavLink to="/" end>
            Panel
          </NavLink>
          <NavLink to="/articulos">Artículos</NavLink>
          <NavLink to="/medios">Medios</NavLink>
          {/* Los mensajes y los correos de visitantes son datos personales: solo el ADMIN. */}
          {usuario?.roles.includes('ADMIN') && <NavLink to="/comunidad">Comunidad</NavLink>}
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
