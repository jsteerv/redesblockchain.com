import { vi } from 'vitest'

export type RespuestaSimulada = { status?: number; body?: unknown }

export type Ruta = {
  metodo: string
  url: string | RegExp
  responder: RespuestaSimulada | (() => RespuestaSimulada)
}

export type Llamada = {
  metodo: string
  url: string
  cuerpo: string | FormData | URLSearchParams | null
  cabeceras: Record<string, string>
}

/**
 * Sustituye fetch por una tabla de rutas. Cada petición se anota tal como sale del
 * cliente (método, URL, cuerpo y cabeceras) y se responde con lo que diga su ruta; una
 * ruta que no está en la tabla responde 404, para que un endpoint olvidado se note.
 */
export function simularApi(rutas: Ruta[]) {
  const llamadas: Llamada[] = []
  const fetch = vi.fn(async (input: RequestInfo | URL, init?: RequestInit): Promise<Response> => {
    const url = String(input)
    const metodo = (init?.method ?? 'GET').toUpperCase()
    const cabeceras: Record<string, string> = {}
    new Headers(init?.headers).forEach((valor, nombre) => {
      cabeceras[nombre] = valor
    })
    llamadas.push({ metodo, url, cuerpo: (init?.body ?? null) as Llamada['cuerpo'], cabeceras })

    const ruta = rutas.find(
      (candidata) =>
        candidata.metodo === metodo &&
        (typeof candidata.url === 'string' ? candidata.url === url : candidata.url.test(url)),
    )
    const respuesta: RespuestaSimulada = ruta
      ? typeof ruta.responder === 'function'
        ? ruta.responder()
        : ruta.responder
      : { status: 404, body: { code: 'RESOURCE_NOT_FOUND', detail: `Sin ruta simulada: ${metodo} ${url}` } }
    return new Response(respuesta.body === undefined ? null : JSON.stringify(respuesta.body), {
      status: respuesta.status ?? 200,
      headers: { 'Content-Type': 'application/json' },
    })
  })
  vi.stubGlobal('fetch', fetch)
  return { llamadas, fetch }
}
