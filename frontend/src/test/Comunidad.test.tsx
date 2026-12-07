import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Route } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import type { ContactMessage, Subscriber } from '../api'
import Comunidad from '../pages/Comunidad'
import { simularApi, type Ruta } from './fetchSimulado'
import { renderApp, SESION } from './sesion'

const RUTAS = <Route path="/comunidad" element={<Comunidad />} />

const MENSAJE: ContactMessage = {
  id: 1,
  nombre: 'Ana Pérez',
  correo: 'ana@ejemplo.com',
  asunto: 'Sobre el artículo de Aave',
  cuerpo: 'Hola, tengo una duda sobre el factor de salud.',
  leido: false,
  archivado: false,
  createdAt: '2026-12-07T10:00:00Z',
}

const SUSCRIPTOR: Subscriber = {
  id: 5,
  correo: 'suscriptor@ejemplo.com',
  estado: 'ACTIVO',
  createdAt: '2026-12-07T09:00:00Z',
}

function pagina<T>(contenido: T[]) {
  return { content: contenido, page: 0, size: 20, totalElements: contenido.length, totalPages: 1 }
}

function rutasComunidad(mensajes: ContactMessage[] = [MENSAJE]): Ruta[] {
  return [
    ...SESION,
    { metodo: 'GET', url: /\/api\/v1\/contactos\?/, responder: { body: pagina(mensajes) } },
    { metodo: 'GET', url: /\/api\/v1\/suscriptores\?/, responder: { body: pagina([SUSCRIPTOR]) } },
  ]
}

describe('Comunidad', () => {
  it('muestra los mensajes sin leer y los suscriptores', async () => {
    simularApi(rutasComunidad())
    renderApp('/comunidad', RUTAS)

    await screen.findByText('Ana Pérez')
    expect(screen.getByText('Sobre el artículo de Aave')).toBeTruthy()
    expect(screen.getByText('Sin leer')).toBeTruthy()
    expect(screen.getByText('suscriptor@ejemplo.com')).toBeTruthy()
  })

  it('marca un mensaje como leído y vuelve a cargar la bandeja', async () => {
    let leido = false
    const { llamadas } = simularApi([
      ...SESION,
      {
        metodo: 'GET',
        url: /\/api\/v1\/contactos\?/,
        responder: () => ({ body: pagina([{ ...MENSAJE, leido }]) }),
      },
      { metodo: 'GET', url: /\/api\/v1\/suscriptores\?/, responder: { body: pagina([SUSCRIPTOR]) } },
      {
        metodo: 'POST',
        url: '/api/v1/contactos/1/leer',
        responder: () => {
          leido = true
          return { body: { ...MENSAJE, leido: true } }
        },
      },
    ])
    const user = userEvent.setup()
    renderApp('/comunidad', RUTAS)
    await screen.findByText('Ana Pérez')
    const lecturas = llamadas.filter((llamada) => llamada.url.startsWith('/api/v1/contactos?')).length

    await user.click(screen.getByRole('button', { name: 'Marcar como leído' }))

    await waitFor(() => expect(leido).toBe(true))
    await waitFor(() =>
      expect(llamadas.filter((llamada) => llamada.url.startsWith('/api/v1/contactos?')).length).toBe(lecturas + 1),
    )
    await waitFor(() => expect(screen.queryByText('Sin leer')).toBeNull())
  })

  it('saca el mensaje de la bandeja cuando se archiva', async () => {
    let archivado = false
    simularApi([
      ...SESION,
      {
        metodo: 'GET',
        url: /\/api\/v1\/contactos\?/,
        responder: () => ({ body: pagina(archivado ? [] : [MENSAJE]) }),
      },
      { metodo: 'GET', url: /\/api\/v1\/suscriptores\?/, responder: { body: pagina([]) } },
      {
        metodo: 'POST',
        url: '/api/v1/contactos/1/archivar',
        responder: () => {
          archivado = true
          return { body: { ...MENSAJE, archivado: true } }
        },
      },
    ])
    const user = userEvent.setup()
    renderApp('/comunidad', RUTAS)
    await screen.findByText('Ana Pérez')

    await user.click(screen.getByRole('button', { name: 'Archivar' }))

    await screen.findByText('No hay mensajes en la bandeja.')
  })

  it('da de baja un suscriptor', async () => {
    const { llamadas } = simularApi([
      ...rutasComunidad(),
      { metodo: 'POST', url: '/api/v1/suscriptores/5/baja', responder: { body: { ...SUSCRIPTOR, estado: 'BAJA' } } },
    ])
    const user = userEvent.setup()
    renderApp('/comunidad', RUTAS)
    const fila = await screen.findByRole('row', { name: /suscriptor@ejemplo.com/ })

    await user.click(within(fila).getByRole('button', { name: 'Dar de baja' }))

    await waitFor(() =>
      expect(llamadas.some((llamada) => llamada.metodo === 'POST' && llamada.url === '/api/v1/suscriptores/5/baja')).toBe(
        true,
      ),
    )
  })

  it('muestra el error del servidor cuando la ruta no está permitida', async () => {
    simularApi([
      ...SESION,
      {
        metodo: 'GET',
        url: /\/api\/v1\/contactos\?/,
        responder: { status: 403, body: { code: 'FORBIDDEN', detail: 'No tienes permiso para esta operacion.' } },
      },
      { metodo: 'GET', url: /\/api\/v1\/suscriptores\?/, responder: { body: pagina([]) } },
    ])
    renderApp('/comunidad', RUTAS)

    expect((await screen.findByRole('alert')).textContent).toContain('No tienes permiso para esta operacion.')
  })
})
