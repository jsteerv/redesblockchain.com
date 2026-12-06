import { describe, expect, it } from 'vitest'
import { api, ApiError } from '../api'
import { simularApi } from './fetchSimulado'

const NUEVO = {
  title: 'Bitcoin',
  slug: 'bitcoin',
  summary: null,
  contentMd: '# Bitcoin',
  categoryId: null,
  tagIds: [],
}

describe('Cliente de la API', () => {
  it('añade el token CSRF a las peticiones que cambian estado', async () => {
    const { llamadas } = simularApi([
      { metodo: 'POST', url: '/api/v1/articulos', responder: { status: 201, body: { id: 1 } } },
    ])

    await api.crearArticulo(NUEVO)

    expect(llamadas[0].cabeceras['x-xsrf-token']).toBe('token-de-prueba')
    expect(llamadas[0].cabeceras['content-type']).toBe('application/json')
    expect(JSON.parse(String(llamadas[0].cuerpo))).toEqual(NUEVO)
  })

  it('no envía token CSRF en las lecturas', async () => {
    const { llamadas } = simularApi([
      { metodo: 'GET', url: /\/api\/v1\/articulos\?/, responder: { body: { content: [] } } },
    ])

    await api.listarArticulos()

    expect(llamadas[0].cabeceras['x-xsrf-token']).toBeUndefined()
  })

  it('arma la consulta del listado con los filtros', async () => {
    const { llamadas } = simularApi([
      { metodo: 'GET', url: /\/api\/v1\/articulos\?/, responder: { body: { content: [] } } },
    ])

    await api.listarArticulos({ pagina: 2, tamano: 10, estado: 'BORRADOR', q: 'bitcoin' })

    expect(llamadas[0].url).toBe('/api/v1/articulos?page=2&size=10&status=BORRADOR&q=bitcoin')
  })

  it('convierte el error del servidor en ApiError con el detalle por campo', async () => {
    simularApi([
      {
        metodo: 'POST',
        url: '/api/v1/articulos',
        responder: {
          status: 400,
          body: {
            code: 'VALIDATION_ERROR',
            detail: 'Uno o mas campos no son validos.',
            errors: [{ field: 'title', message: 'no debe estar vacío' }],
          },
        },
      },
    ])

    await expect(api.crearArticulo(NUEVO)).rejects.toBeInstanceOf(ApiError)
    await expect(api.crearArticulo(NUEVO)).rejects.toMatchObject({
      status: 400,
      code: 'VALIDATION_ERROR',
      message: 'Uno o mas campos no son validos.',
      campos: [{ field: 'title', message: 'no debe estar vacío' }],
    })
  })

  it('sube un archivo como formulario sin Content-Type', async () => {
    const { llamadas } = simularApi([
      { metodo: 'POST', url: '/api/v1/medios', responder: { status: 201, body: { id: 1 } } },
    ])

    await api.subirMedio(new File(['png'], 'foto.png', { type: 'image/png' }))

    expect(llamadas[0].cuerpo).toBeInstanceOf(FormData)
    expect(llamadas[0].cabeceras['content-type']).toBeUndefined()
    expect(llamadas[0].cabeceras['x-xsrf-token']).toBe('token-de-prueba')
  })
})
