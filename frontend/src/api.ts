// Cliente HTTP del panel. Sin dependencias externas: fetch + tipado.
const BASE = '/api/v1'
const COOKIE_CSRF = 'XSRF-TOKEN'
const CABECERA_CSRF = 'X-XSRF-TOKEN'

export type ArticleStatus = 'BORRADOR' | 'PUBLICADO' | 'ARCHIVADO'

export type Taxonomy = { id: number; name: string; slug: string }

/** Artículo completo, con el cuerpo en Markdown. */
export type Article = {
  id: number
  title: string
  slug: string
  summary: string | null
  contentMd: string
  status: ArticleStatus
  category: Taxonomy | null
  tags: Taxonomy[]
  authorId: number | null
  publishedAt: string | null
  createdAt: string
  updatedAt: string
  version: number
}

export type ArticleSummary = Omit<Article, 'contentMd'>

export type ArticleInput = {
  title: string
  slug: string
  summary: string | null
  contentMd: string
  categoryId: number | null
  tagIds: number[]
}

export type Page<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type Revision = {
  id: number
  articleId: number
  title: string
  contentMd: string
  createdBy: number | null
  createdAt: string
}

export type Media = {
  id: number
  filename: string
  contentType: string
  sizeBytes: number
  width: number | null
  height: number | null
  storageKey: string
  url: string
  createdAt: string
}

export type User = {
  id: number
  email: string
  displayName: string
  roles: string[]
  createdAt: string
}

/** Artículo tal como lo resume el sitio público: los nombres de campo son los del servidor. */
export type ArticleCard = {
  titulo: string
  slug: string
  resumen: string | null
  fecha: string
  categoria: string | null
  categoriaSlug: string | null
  publicadoEn: string | null
}

export type PanelSummary = {
  articulos: { publicados: number; borradores: number; archivados: number }
  medios: number
  outbox: { pendientes: number; publicados: number; fallidos: number }
  ultimosPublicados: ArticleCard[]
  visitas30dias: number
  suscriptores: number
  mensajesSinLeer: number
}

/** Mensaje recibido por el formulario de contacto. */
export type ContactMessage = {
  id: number
  nombre: string
  correo: string
  asunto: string | null
  cuerpo: string
  leido: boolean
  archivado: boolean
  createdAt: string
}

export type Subscriber = {
  id: number
  correo: string
  estado: string
  createdAt: string
}

/** Visitas de los últimos días: total, serie diaria y artículos más leídos. */
export type VisitsSummary = {
  dias: number
  total: number
  porDia: { fecha: string; visitas: number }[]
  porArticulo: { articuloId: number; titulo: string; slug: string; visitas: number }[]
}

export type FieldError = { field: string; message: string }

/** Error de la API con el formato RFC 7807 del proyecto. */
export class ApiError extends Error {
  readonly status: number
  readonly code: string
  readonly campos: FieldError[]

  constructor(status: number, code: string, mensaje: string, campos: FieldError[] = []) {
    super(mensaje)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.campos = campos
  }
}

function cookie(nombre: string): string | null {
  const entrada = document.cookie.split('; ').find((parte) => parte.startsWith(`${nombre}=`))
  return entrada ? decodeURIComponent(entrada.slice(nombre.length + 1)) : null
}

async function errorDe(respuesta: Response): Promise<ApiError> {
  try {
    const cuerpo = (await respuesta.json()) as {
      detail?: string
      title?: string
      code?: string
      errors?: FieldError[]
    }
    const mensaje = cuerpo.detail ?? cuerpo.title ?? `Error ${respuesta.status}`
    return new ApiError(respuesta.status, cuerpo.code ?? 'ERROR', mensaje, cuerpo.errors ?? [])
  } catch {
    return new ApiError(respuesta.status, 'ERROR', `Error ${respuesta.status}`)
  }
}

type Opciones = { sinCuerpo?: boolean }

async function peticion<T>(ruta: string, init: RequestInit = {}, opciones: Opciones = {}): Promise<T> {
  const metodo = (init.method ?? 'GET').toUpperCase()
  const cabeceras = new Headers(init.headers)
  if (metodo !== 'GET' && metodo !== 'HEAD') {
    const token = cookie(COOKIE_CSRF)
    if (token) {
      cabeceras.set(CABECERA_CSRF, token)
    }
  }
  const esFormulario = init.body instanceof FormData
  if (init.body && !esFormulario && !cabeceras.has('Content-Type')) {
    cabeceras.set('Content-Type', 'application/json')
  }
  const respuesta = await fetch(BASE + ruta, { ...init, headers: cabeceras, credentials: 'same-origin' })
  if (!respuesta.ok) {
    throw await errorDe(respuesta)
  }
  if (opciones.sinCuerpo || respuesta.status === 204) {
    return undefined as T
  }
  return (await respuesta.json()) as T
}

export const api = {
  // Sesión
  csrf: () =>
    peticion<{ headerName: string; parameterName: string; token: string }>('/auth/csrf'),
  me: () => peticion<User>('/auth/me'),
  // El login es el formulario de Spring Security: parámetros, no JSON. Pide JSON para
  // que un fallo responda 401 con el detalle del error en lugar de una redirección.
  login: (email: string, password: string) =>
    peticion<void>(
      '/auth/login',
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded', Accept: 'application/json' },
        body: new URLSearchParams({ username: email, password }),
      },
      { sinCuerpo: true },
    ),
  logout: () => peticion<void>('/auth/logout', { method: 'POST' }, { sinCuerpo: true }),

  // Artículos
  listarArticulos: (filtros: { pagina?: number; tamano?: number; estado?: string; q?: string } = {}) => {
    const consulta = new URLSearchParams({
      page: String(filtros.pagina ?? 0),
      size: String(filtros.tamano ?? 20),
    })
    if (filtros.estado) consulta.set('status', filtros.estado)
    if (filtros.q) consulta.set('q', filtros.q)
    return peticion<Page<ArticleSummary>>(`/articulos?${consulta.toString()}`)
  },
  obtenerArticulo: (id: number) => peticion<Article>(`/articulos/${id}`),
  crearArticulo: (datos: ArticleInput) =>
    peticion<Article>('/articulos', { method: 'POST', body: JSON.stringify(datos) }),
  editarArticulo: (id: number, datos: ArticleInput & { version: number }) =>
    peticion<Article>(`/articulos/${id}`, { method: 'PUT', body: JSON.stringify(datos) }),
  publicar: (id: number) => peticion<Article>(`/articulos/${id}/publicar`, { method: 'POST' }),
  archivar: (id: number) => peticion<Article>(`/articulos/${id}/archivar`, { method: 'POST' }),
  desarchivar: (id: number) => peticion<Article>(`/articulos/${id}/desarchivar`, { method: 'POST' }),
  revisiones: (id: number) => peticion<Page<Revision>>(`/articulos/${id}/revisiones?size=20`),
  vistaPrevia: (markdown: string) =>
    peticion<{ html: string }>('/articulos/vista-previa', {
      method: 'POST',
      body: JSON.stringify({ markdown }),
    }),

  // Taxonomía
  categorias: () => peticion<Taxonomy[]>('/categorias'),
  etiquetas: () => peticion<Taxonomy[]>('/etiquetas'),

  // Medios
  listarMedios: (pagina = 0, tamano = 24) =>
    peticion<Page<Media>>(`/medios?page=${pagina}&size=${tamano}`),
  subirMedio: (archivo: File) => {
    const formulario = new FormData()
    formulario.append('archivo', archivo)
    return peticion<Media>('/medios', { method: 'POST', body: formulario })
  },

  // Panel
  resumenPanel: () => peticion<PanelSummary>('/panel/resumen'),
  visitas: (dias = 30) => peticion<VisitsSummary>(`/metricas/visitas?dias=${dias}`),

  // Comunidad: mensajes de contacto y altas de newsletter (solo ADMIN)
  listarContactos: (pagina = 0, tamano = 20) =>
    peticion<Page<ContactMessage>>(`/contactos?page=${pagina}&size=${tamano}`),
  leerContacto: (id: number) => peticion<ContactMessage>(`/contactos/${id}/leer`, { method: 'POST' }),
  archivarContacto: (id: number) => peticion<ContactMessage>(`/contactos/${id}/archivar`, { method: 'POST' }),
  listarSuscriptores: (pagina = 0, tamano = 20) =>
    peticion<Page<Subscriber>>(`/suscriptores?page=${pagina}&size=${tamano}`),
  darDeBajaSuscriptor: (id: number) => peticion<Subscriber>(`/suscriptores/${id}/baja`, { method: 'POST' }),
}
