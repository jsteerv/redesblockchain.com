import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Route } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import type { Article, ArticleStatus, Taxonomy } from '../api'
import ArticleEdit from '../pages/ArticleEdit'
import { simularApi, type Ruta } from './fetchSimulado'
import { renderApp, SESION } from './sesion'

const CATEGORIAS: Taxonomy[] = [{ id: 1, name: 'Protocolos', slug: 'protocolos' }]
const ETIQUETAS: Taxonomy[] = [
  { id: 2, name: 'DeFi', slug: 'defi' },
  { id: 3, name: 'Bitcoin', slug: 'bitcoin' },
]

function articulo(estado: ArticleStatus, version = 3): Article {
  return {
    id: 7,
    title: 'Bitcoin y la prueba de trabajo',
    slug: 'bitcoin-y-la-prueba-de-trabajo',
    summary: 'Resumen',
    contentMd: '# Bitcoin\n\nCuerpo.',
    status: estado,
    category: CATEGORIAS[0],
    tags: [ETIQUETAS[0]],
    authorId: 1,
    publishedAt: estado === 'BORRADOR' ? null : '2026-12-05T10:00:00Z',
    createdAt: '2026-12-05T09:00:00Z',
    updatedAt: '2026-12-05T09:00:00Z',
    version,
  }
}

const SIN_REVISIONES = { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 }

const BASE: Ruta[] = [
  ...SESION,
  { metodo: 'GET', url: '/api/v1/categorias', responder: { body: CATEGORIAS } },
  { metodo: 'GET', url: '/api/v1/etiquetas', responder: { body: ETIQUETAS } },
  {
    metodo: 'POST',
    url: '/api/v1/articulos/vista-previa',
    responder: { body: { html: '<h2>Bitcoin</h2><p>Cuerpo.</p>' } },
  },
]

const RUTAS_ARTICULO: Ruta[] = [
  { metodo: 'GET', url: /\/api\/v1\/articulos\/\d+$/, responder: { body: articulo('BORRADOR') } },
  { metodo: 'GET', url: /\/api\/v1\/articulos\/\d+\/revisiones/, responder: { body: SIN_REVISIONES } },
]

const RUTAS_EDITOR = (
  <>
    <Route path="/articulos/nuevo" element={<ArticleEdit />} />
    <Route path="/articulos/:id" element={<ArticleEdit />} />
  </>
)

function cuerpoDe(llamadas: { metodo: string; url: string; cuerpo: unknown }[], metodo: string, url: string) {
  const llamada = llamadas.find((candidata) => candidata.metodo === metodo && candidata.url === url)
  return JSON.parse(String(llamada?.cuerpo))
}

describe('Editor de artículos', () => {
  it('crea el artículo con el slug generado a partir del título', async () => {
    const { llamadas } = simularApi([
      ...BASE,
      { metodo: 'POST', url: '/api/v1/articulos', responder: { status: 201, body: articulo('BORRADOR', 0) } },
      ...RUTAS_ARTICULO,
    ])
    const user = userEvent.setup()
    renderApp('/articulos/nuevo', RUTAS_EDITOR)

    await user.type(screen.getByLabelText('Título'), 'Bitcoin y la prueba de trabajo')
    expect((screen.getByLabelText('Slug') as HTMLInputElement).value).toBe('bitcoin-y-la-prueba-de-trabajo')
    await user.type(screen.getByLabelText('Contenido (Markdown)'), '# Bitcoin')
    await user.selectOptions(screen.getByLabelText('Categoría'), '1')
    await user.click(screen.getByRole('checkbox', { name: 'DeFi' }))
    await user.click(screen.getByRole('button', { name: 'Guardar' }))

    await waitFor(() =>
      expect(llamadas.some((llamada) => llamada.metodo === 'POST' && llamada.url === '/api/v1/articulos')).toBe(true),
    )
    expect(cuerpoDe(llamadas, 'POST', '/api/v1/articulos')).toEqual({
      title: 'Bitcoin y la prueba de trabajo',
      slug: 'bitcoin-y-la-prueba-de-trabajo',
      summary: null,
      contentMd: '# Bitcoin',
      categoryId: 1,
      tagIds: [2],
    })
    // Tras crear, el editor sigue en el artículo recién creado, que ya se puede publicar.
    await screen.findByRole('button', { name: 'Publicar' })
  })

  it('muestra la vista previa que renderiza el servidor', async () => {
    const { llamadas } = simularApi([...BASE, ...RUTAS_ARTICULO])
    renderApp('/articulos/7', RUTAS_EDITOR)

    const vistaPrevia = await screen.findByRole('region', { name: 'Vista previa' })
    await waitFor(() => expect(within(vistaPrevia).getByRole('heading', { name: 'Bitcoin' })).toBeTruthy())
    expect(within(vistaPrevia).getByText('Cuerpo.')).toBeTruthy()
    expect(cuerpoDe(llamadas, 'POST', '/api/v1/articulos/vista-previa')).toEqual({
      markdown: '# Bitcoin\n\nCuerpo.',
    })
  })

  it('guarda los cambios con la versión que se leyó', async () => {
    const { llamadas } = simularApi([
      ...BASE,
      ...RUTAS_ARTICULO,
      {
        metodo: 'PUT',
        url: '/api/v1/articulos/7',
        responder: { body: { ...articulo('BORRADOR'), title: 'Bitcoin, revisado', version: 4 } },
      },
    ])
    const user = userEvent.setup()
    renderApp('/articulos/7', RUTAS_EDITOR)
    await screen.findByDisplayValue('Bitcoin y la prueba de trabajo')

    await user.clear(screen.getByLabelText('Título'))
    await user.type(screen.getByLabelText('Título'), 'Bitcoin, revisado')
    await user.click(screen.getByRole('button', { name: 'Guardar' }))

    await screen.findByText('Cambios guardados.')
    expect(cuerpoDe(llamadas, 'PUT', '/api/v1/articulos/7')).toEqual({
      title: 'Bitcoin, revisado',
      slug: 'bitcoin-y-la-prueba-de-trabajo',
      summary: 'Resumen',
      contentMd: '# Bitcoin\n\nCuerpo.',
      categoryId: 1,
      tagIds: [2],
      version: 3,
    })
  })

  it('avisa cuando el artículo ha cambiado en el servidor', async () => {
    simularApi([
      ...BASE,
      ...RUTAS_ARTICULO,
      {
        metodo: 'PUT',
        url: '/api/v1/articulos/7',
        responder: {
          status: 409,
          body: {
            code: 'VERSION_DESACTUALIZADA',
            detail: 'El artículo ha cambiado desde que lo abriste. Vuelve a cargarlo.',
          },
        },
      },
    ])
    const user = userEvent.setup()
    renderApp('/articulos/7', RUTAS_EDITOR)
    await screen.findByDisplayValue('Bitcoin y la prueba de trabajo')

    await user.click(screen.getByRole('button', { name: 'Guardar' }))

    expect((await screen.findByRole('alert')).textContent).toBe(
      'El artículo ha cambiado desde que lo abriste. Vuelve a cargarlo.',
    )
  })

  it.each([
    { estado: 'BORRADOR', boton: 'Publicar', ruta: 'publicar' },
    { estado: 'PUBLICADO', boton: 'Archivar', ruta: 'archivar' },
    { estado: 'ARCHIVADO', boton: 'Desarchivar', ruta: 'desarchivar' },
  ] as const)('ofrece $boton cuando el artículo está $estado', async ({ estado, boton, ruta }) => {
    const { llamadas } = simularApi([
      ...BASE,
      { metodo: 'GET', url: /\/api\/v1\/articulos\/\d+$/, responder: { body: articulo(estado) } },
      { metodo: 'GET', url: /\/api\/v1\/articulos\/\d+\/revisiones/, responder: { body: SIN_REVISIONES } },
      {
        metodo: 'POST',
        url: `/api/v1/articulos/7/${ruta}`,
        responder: { body: articulo(estado === 'BORRADOR' ? 'PUBLICADO' : 'BORRADOR') },
      },
    ])
    const user = userEvent.setup()
    renderApp('/articulos/7', RUTAS_EDITOR)

    const accion = await screen.findByRole('button', { name: boton })
    // Un artículo archivado no se edita: el fieldset que envuelve los campos está
    // deshabilitado, y un input dentro de un fieldset deshabilitado no tiene el
    // atributo disabled (por eso se comprueba con :disabled).
    expect(screen.getByLabelText('Título').matches(':disabled')).toBe(estado === 'ARCHIVADO')

    await user.click(accion)

    await waitFor(() =>
      expect(
        llamadas.some((llamada) => llamada.metodo === 'POST' && llamada.url === `/api/v1/articulos/7/${ruta}`),
      ).toBe(true),
    )
  })

  it('sube una imagen y la inserta en el contenido', async () => {
    const { llamadas } = simularApi([
      ...BASE,
      ...RUTAS_ARTICULO,
      {
        metodo: 'POST',
        url: '/api/v1/medios',
        responder: {
          status: 201,
          body: {
            id: 1,
            filename: 'foto.png',
            contentType: 'image/png',
            sizeBytes: 12,
            width: null,
            height: null,
            storageKey: 'x.png',
            url: '/img/x.png',
            createdAt: '2026-12-06T10:00:00Z',
          },
        },
      },
    ])
    const user = userEvent.setup()
    renderApp('/articulos/7', RUTAS_EDITOR)
    // El valor del área de texto se comprueba directamente: findByDisplayValue normaliza
    // los saltos de línea y no encontraría un texto multilínea.
    await waitFor(() =>
      expect((screen.getByLabelText('Contenido (Markdown)') as HTMLTextAreaElement).value).toBe(
        '# Bitcoin\n\nCuerpo.',
      ),
    )

    const selector = document.querySelector('input[type="file"]') as HTMLInputElement
    await user.upload(selector, new File(['png'], 'foto.png', { type: 'image/png' }))

    await waitFor(() =>
      expect((screen.getByLabelText('Contenido (Markdown)') as HTMLTextAreaElement).value).toContain(
        '![foto.png](/img/x.png)',
      ),
    )
    const subida = llamadas.find((llamada) => llamada.url === '/api/v1/medios')
    expect(subida?.cuerpo).toBeInstanceOf(FormData)
  })
})
