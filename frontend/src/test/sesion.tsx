import { render } from '@testing-library/react'
import type { ReactElement } from 'react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { ProveedorSesion } from '../auth'
import type { Ruta } from './fetchSimulado'

export const USUARIO = {
  id: 1,
  email: 'editor@pruebas.local',
  displayName: 'Editora',
  roles: ['EDITOR'],
  createdAt: '2026-12-06T10:00:00Z',
}

/** Lo que pide cualquier página del panel al arrancar: token CSRF y usuario de la sesión. */
export const SESION: Ruta[] = [
  {
    metodo: 'GET',
    url: '/api/v1/auth/csrf',
    responder: { body: { headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'token-de-prueba' } },
  },
  { metodo: 'GET', url: '/api/v1/auth/me', responder: { body: USUARIO } },
]

/** Renderiza con sesión y rutas: la ruta "/" es un marcador para saber que se ha navegado. */
export function renderApp(ruta: string, rutas: ReactElement) {
  return render(
    <ProveedorSesion>
      <MemoryRouter initialEntries={[ruta]}>
        <Routes>
          {rutas}
          <Route path="/" element={<p>Panel de prueba</p>} />
        </Routes>
      </MemoryRouter>
    </ProveedorSesion>,
  )
}
