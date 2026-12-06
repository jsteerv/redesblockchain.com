import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, type Article, type ArticleInput, type ArticleStatus, type Revision, type Taxonomy } from '../api'
import { mensajeDe } from '../errores'
import { slugificar } from '../slug'

type Datos = {
  title: string
  slug: string
  summary: string
  contentMd: string
  categoryId: string
  tagIds: number[]
}

const VACIO: Datos = { title: '', slug: '', summary: '', contentMd: '', categoryId: '', tagIds: [] }
const RETARDO_VISTA_PREVIA_MS = 400

type Accion = 'publicar' | 'archivar' | 'desarchivar'

const TEXTO_ACCION: Record<Accion, string> = {
  publicar: 'Publicar',
  archivar: 'Archivar',
  desarchivar: 'Desarchivar',
}

const MENSAJE_ACCION: Record<Accion, string> = {
  publicar: 'Artículo publicado: ya se ve en el sitio.',
  archivar: 'Artículo archivado: ya no se ve en el sitio.',
  desarchivar: 'Artículo desarchivado: vuelve a ser un borrador.',
}

function fecha(iso: string): string {
  return new Date(iso).toLocaleString('es-ES', { dateStyle: 'medium', timeStyle: 'short' })
}

export default function ArticleEdit() {
  const { id } = useParams()
  const navigate = useNavigate()
  const esNuevo = !id
  const [datos, setDatos] = useState<Datos>(VACIO)
  const [articulo, setArticulo] = useState<Article | null>(null)
  const [categorias, setCategorias] = useState<Taxonomy[]>([])
  const [etiquetas, setEtiquetas] = useState<Taxonomy[]>([])
  const [revisiones, setRevisiones] = useState<Revision[]>([])
  const [vistaPrevia, setVistaPrevia] = useState('')
  const [slugManual, setSlugManual] = useState(false)
  const [cargando, setCargando] = useState(!esNuevo)
  const [ocupado, setOcupado] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [mensaje, setMensaje] = useState<string | null>(null)
  const area = useRef<HTMLTextAreaElement>(null)
  const selectorArchivo = useRef<HTMLInputElement>(null)

  const estado: ArticleStatus = articulo?.status ?? 'BORRADOR'
  // Un artículo archivado está congelado: el servidor rechaza cualquier edición.
  const congelado = estado === 'ARCHIVADO'

  useEffect(() => {
    let vigente = true
    Promise.all([api.categorias(), api.etiquetas()])
      .then(([listaCategorias, listaEtiquetas]) => {
        if (!vigente) return
        setCategorias(listaCategorias)
        setEtiquetas(listaEtiquetas)
      })
      .catch((e) => {
        if (vigente) setError(mensajeDe(e))
      })
    return () => {
      vigente = false
    }
  }, [])

  useEffect(() => {
    if (!id) return
    let vigente = true
    setCargando(true)
    Promise.all([api.obtenerArticulo(Number(id)), api.revisiones(Number(id))])
      .then(([cargado, historial]) => {
        if (!vigente) return
        setArticulo(cargado)
        setDatos({
          title: cargado.title,
          slug: cargado.slug,
          summary: cargado.summary ?? '',
          contentMd: cargado.contentMd,
          categoryId: cargado.category ? String(cargado.category.id) : '',
          tagIds: cargado.tags.map((etiqueta) => etiqueta.id),
        })
        setRevisiones(historial.content)
        setSlugManual(true)
      })
      .catch((e) => {
        if (vigente) setError(mensajeDe(e))
      })
      .finally(() => {
        if (vigente) setCargando(false)
      })
    return () => {
      vigente = false
    }
  }, [id])

  // La vista previa la renderiza el servidor con el mismo renderizador del sitio, así
  // que coincide con lo que se publicará. Se pide cuando el usuario deja de escribir.
  useEffect(() => {
    if (!datos.contentMd.trim()) {
      setVistaPrevia('')
      return
    }
    let vigente = true
    const temporizador = setTimeout(() => {
      api
        .vistaPrevia(datos.contentMd)
        .then((respuesta) => {
          if (vigente) setVistaPrevia(respuesta.html)
        })
        .catch(() => {
          if (vigente) setVistaPrevia('')
        })
    }, RETARDO_VISTA_PREVIA_MS)
    return () => {
      vigente = false
      clearTimeout(temporizador)
    }
  }, [datos.contentMd])

  function cambiarTitulo(titulo: string) {
    setDatos((actuales) => ({
      ...actuales,
      title: titulo,
      slug: esNuevo && !slugManual ? slugificar(titulo) : actuales.slug,
    }))
  }

  function alternarEtiqueta(idEtiqueta: number) {
    setDatos((actuales) => ({
      ...actuales,
      tagIds: actuales.tagIds.includes(idEtiqueta)
        ? actuales.tagIds.filter((valor) => valor !== idEtiqueta)
        : [...actuales.tagIds, idEtiqueta],
    }))
  }

  async function guardar(event: React.FormEvent) {
    event.preventDefault()
    setOcupado(true)
    setError(null)
    setMensaje(null)
    const entrada: ArticleInput = {
      title: datos.title,
      slug: datos.slug,
      summary: datos.summary || null,
      contentMd: datos.contentMd,
      categoryId: datos.categoryId ? Number(datos.categoryId) : null,
      tagIds: datos.tagIds,
    }
    try {
      if (esNuevo) {
        const creado = await api.crearArticulo(entrada)
        navigate(`/articulos/${creado.id}`, { replace: true })
      } else if (articulo) {
        const guardado = await api.editarArticulo(articulo.id, { ...entrada, version: articulo.version })
        setArticulo(guardado)
        setMensaje('Cambios guardados.')
        api
          .revisiones(guardado.id)
          .then((historial) => setRevisiones(historial.content))
          .catch(() => undefined)
      }
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setOcupado(false)
    }
  }

  async function cambiarEstado(accion: Accion) {
    if (!articulo) return
    setOcupado(true)
    setError(null)
    setMensaje(null)
    try {
      setArticulo(await api[accion](articulo.id))
      setMensaje(MENSAJE_ACCION[accion])
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setOcupado(false)
    }
  }

  async function subirImagen(event: React.ChangeEvent<HTMLInputElement>) {
    const fichero = event.target.files?.[0]
    event.target.value = ''
    if (!fichero) return
    setOcupado(true)
    setError(null)
    setMensaje(null)
    try {
      const medio = await api.subirMedio(fichero)
      const markdown = `![${medio.filename}](${medio.url})`
      // La imagen se inserta donde está el cursor del editor.
      const inicio = area.current?.selectionStart ?? datos.contentMd.length
      const fin = area.current?.selectionEnd ?? inicio
      setDatos((actuales) => ({
        ...actuales,
        contentMd: actuales.contentMd.slice(0, inicio) + markdown + actuales.contentMd.slice(fin),
      }))
      setMensaje(`Imagen subida: ${medio.filename}.`)
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setOcupado(false)
    }
  }

  if (cargando) {
    return <p role="status">Cargando artículo…</p>
  }

  return (
    <section>
      <h1>{esNuevo ? 'Nuevo artículo' : 'Editar artículo'}</h1>
      <p className="muted">
        Estado: <span className={`estado ${estado.toLowerCase()}`}>{estado}</span>
        {articulo?.publishedAt && <> · Publicado el {fecha(articulo.publishedAt)}</>}
        {estado === 'PUBLICADO' && (
          <>
            {' · '}
            <a href={`/articulos/${datos.slug}`} target="_blank" rel="noreferrer">
              Ver en el sitio
            </a>
          </>
        )}
      </p>
      {congelado && (
        <p className="aviso">
          Un artículo archivado no se edita. Desarchívalo para volver a convertirlo en borrador.
        </p>
      )}
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      {mensaje && (
        <p role="status" className="aviso">
          {mensaje}
        </p>
      )}
      <form onSubmit={guardar}>
        <fieldset disabled={congelado || ocupado}>
          <label htmlFor="titulo">Título</label>
          <input
            id="titulo"
            value={datos.title}
            onChange={(e) => cambiarTitulo(e.target.value)}
            maxLength={200}
            required
          />
          <label htmlFor="slug">Slug</label>
          <input
            id="slug"
            value={datos.slug}
            onChange={(e) => {
              setSlugManual(true)
              setDatos((actuales) => ({ ...actuales, slug: e.target.value }))
            }}
            maxLength={220}
            pattern="[a-z0-9]+(-[a-z0-9]+)*"
            required
          />
          <label htmlFor="resumen">Resumen</label>
          <textarea
            id="resumen"
            rows={3}
            value={datos.summary}
            onChange={(e) => setDatos((actuales) => ({ ...actuales, summary: e.target.value }))}
            maxLength={500}
          />
          <label htmlFor="categoria">Categoría</label>
          <select
            id="categoria"
            value={datos.categoryId}
            onChange={(e) => setDatos((actuales) => ({ ...actuales, categoryId: e.target.value }))}
          >
            <option value="">Sin categoría</option>
            {categorias.map((categoria) => (
              <option key={categoria.id} value={categoria.id}>
                {categoria.name}
              </option>
            ))}
          </select>
          <fieldset className="etiquetas">
            <legend>Etiquetas</legend>
            {etiquetas.map((etiqueta) => (
              <label key={etiqueta.id} className="casilla">
                <input
                  type="checkbox"
                  checked={datos.tagIds.includes(etiqueta.id)}
                  onChange={() => alternarEtiqueta(etiqueta.id)}
                />
                {etiqueta.name}
              </label>
            ))}
          </fieldset>
          <label htmlFor="contenido">Contenido (Markdown)</label>
          <textarea
            id="contenido"
            ref={area}
            rows={18}
            value={datos.contentMd}
            onChange={(e) => setDatos((actuales) => ({ ...actuales, contentMd: e.target.value }))}
            required
          />
        </fieldset>
        <div className="acciones">
          <button type="submit" disabled={ocupado || congelado}>
            Guardar
          </button>
          <button
            type="button"
            className="secundario"
            onClick={() => selectorArchivo.current?.click()}
            disabled={ocupado || congelado}
          >
            Subir imagen
          </button>
          <input
            ref={selectorArchivo}
            type="file"
            accept="image/png,image/jpeg,image/webp"
            onChange={(e) => void subirImagen(e)}
            hidden
          />
          {articulo && estado !== 'ARCHIVADO' && (
            <button type="button" className="secundario" onClick={() => void cambiarEstado(accionDe(estado))} disabled={ocupado}>
              {TEXTO_ACCION[accionDe(estado)]}
            </button>
          )}
          {articulo && estado === 'ARCHIVADO' && (
            <button type="button" onClick={() => void cambiarEstado('desarchivar')} disabled={ocupado}>
              Desarchivar
            </button>
          )}
        </div>
      </form>
      <section aria-labelledby="vista-previa-titulo">
        <h2 id="vista-previa-titulo">Vista previa</h2>
        {vistaPrevia ? (
          // El HTML lo genera el servidor escapando el HTML crudo del Markdown.
          <div className="vista-previa" dangerouslySetInnerHTML={{ __html: vistaPrevia }} />
        ) : (
          <p className="muted">Escribe el contenido para ver cómo quedará en el sitio.</p>
        )}
      </section>
      {revisiones.length > 0 && (
        <section aria-labelledby="historial-titulo">
          <h2 id="historial-titulo">Historial</h2>
          <table className="tabla">
            <thead>
              <tr>
                <th>Fecha</th>
                <th>Título</th>
              </tr>
            </thead>
            <tbody>
              {revisiones.map((revision) => (
                <tr key={revision.id}>
                  <td>{fecha(revision.createdAt)}</td>
                  <td>{revision.title}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
      <p>
        <Link to="/articulos">Volver al listado</Link>
      </p>
    </section>
  )
}

/** La acción que ofrece el editor es la que el estado del artículo permite. */
function accionDe(estado: ArticleStatus): Accion {
  if (estado === 'BORRADOR') return 'publicar'
  return estado === 'PUBLICADO' ? 'archivar' : 'desarchivar'
}
