import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Route } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import type { ArticleSummary } from '../api'
import ArticleList from '../pages/ArticleList'
import { simularApi, type Ruta } from './fetchSimulado'
import { renderApp, SESION } from './sesion'

const RUTAS = <Route path="/articulos" element={<ArticleList />} />

const BORRADOR: ArticleSummary = {
  id: 1,
  title: 'Bitcoin y la prueba de trabajo',
  slug: 'bitcoin-y-la-prueba-de-trabajo',
  summary: null,
  status: 'BORRADOR',
  category: { id: 1, name: 'Protocolos', slug: 'protocolos' },
  tags: [],
  authorId: 1,
  publishedAt: null,
  createdAt: '2026-12-06T10:00:00Z',
  updatedAt: '2026-12-06T10:00:00Z',
  version: 0,
}

const PUBLICADO: ArticleSummary = {
  ...BORRADOR,
  id: 2,
  title: 'Ethereum y los contratos inteligentes',
  slug: 'ethereum-y-los-contratos-inteligentes',
  status: 'PUBLICADO',
  category: null,
  publishedAt: '2026-12-05T10:00:00Z',
}

function pagina(contenido: ArticleSummary[]) {
  return { content: contenido, page: 0, size: 10, totalElements: contenido.length, totalPages: 1 }
}

const LISTADO: Ruta = {
  metodo: 'GET',
  url: /\/api\/v1\/articulos\?/,
  responder: { body: pagina([BORRADOR, PUBLICADO]) },
}

describe('Listado de artículos', () => {
  it('muestra cada artículo con la acción que su estado permite', async () => {
    simularApi([...SESION, LISTADO])
    renderApp('/articulos', RUTAS)

    await screen.findByText('Bitcoin y la prueba de trabajo')
    const filaBorrador = screen.getByRole('row', { name: /Bitcoin y la prueba de trabajo/ })
    const filaPublicado = screen.getByRole('row', { name: /Ethereum y los contratos/ })
    expect(within(filaBorrador).getByRole('button', { name: 'Publicar' })).toBeTruthy()
    expect(within(filaPublicado).getByRole('button', { name: 'Archivar' })).toBeTruthy()
    expect(screen.getByText('Protocolos')).toBeTruthy()
  })

  it('pide al servidor los artículos del estado elegido', async () => {
    const { llamadas } = simularApi([...SESION, LISTADO])
    const user = userEvent.setup()
    renderApp('/articulos', RUTAS)
    await screen.findByText('Bitcoin y la prueba de trabajo')

    await user.selectOptions(screen.getByLabelText('Estado'), 'BORRADOR')

    await waitFor(() =>
      expect(llamadas.some((llamada) => llamada.url.includes('status=BORRADOR'))).toBe(true),
    )
  })

  it('busca por texto cuando el usuario deja de escribir', async () => {
    const { llamadas } = simularApi([...SESION, LISTADO])
    const user = userEvent.setup()
    renderApp('/articulos', RUTAS)
    await screen.findByText('Bitcoin y la prueba de trabajo')

    await user.type(screen.getByLabelText('Buscar por título o slug'), 'bitcoin')

    await waitFor(() => expect(llamadas.some((llamada) => llamada.url.includes('q=bitcoin'))).toBe(true))
  })

  it('publica un artículo y vuelve a cargar el listado', async () => {
    const { llamadas } = simularApi([
      ...SESION,
      LISTADO,
      { metodo: 'POST', url: '/api/v1/articulos/1/publicar', responder: { body: { ...BORRADOR, status: 'PUBLICADO' } } },
    ])
    const user = userEvent.setup()
    renderApp('/articulos', RUTAS)
    await screen.findByText('Bitcoin y la prueba de trabajo')
    const listados = llamadas.filter((llamada) => llamada.url.startsWith('/api/v1/articulos?')).length

    await user.click(screen.getByRole('button', { name: 'Publicar' }))

    await waitFor(() =>
      expect(llamadas.some((llamada) => llamada.metodo === 'POST' && llamada.url === '/api/v1/articulos/1/publicar')).toBe(true),
    )
    await waitFor(() =>
      expect(llamadas.filter((llamada) => llamada.url.startsWith('/api/v1/articulos?')).length).toBe(listados + 1),
    )
  })
})
