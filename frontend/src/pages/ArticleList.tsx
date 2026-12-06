import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type ArticleStatus, type ArticleSummary } from '../api'
import { mensajeDe } from '../errores'

const TAMANO = 10
const RETARDO_BUSQUEDA_MS = 300

const ESTADOS = [
  { valor: '', texto: 'Todos' },
  { valor: 'BORRADOR', texto: 'Borradores' },
  { valor: 'PUBLICADO', texto: 'Publicados' },
  { valor: 'ARCHIVADO', texto: 'Archivados' },
]

type Accion = 'publicar' | 'archivar' | 'desarchivar'

/** La acción que ofrece el listado es la que el estado del artículo permite. */
function accionDe(estado: ArticleStatus): Accion {
  if (estado === 'BORRADOR') return 'publicar'
  return estado === 'PUBLICADO' ? 'archivar' : 'desarchivar'
}

const TEXTO_ACCION: Record<Accion, string> = {
  publicar: 'Publicar',
  archivar: 'Archivar',
  desarchivar: 'Desarchivar',
}

function fecha(iso: string): string {
  return new Date(iso).toLocaleDateString('es-ES', { dateStyle: 'medium' })
}

export default function ArticleList() {
  const [articulos, setArticulos] = useState<ArticleSummary[]>([])
  const [pagina, setPagina] = useState(0)
  const [totalPaginas, setTotalPaginas] = useState(0)
  const [estado, setEstado] = useState('')
  const [texto, setTexto] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [recarga, setRecarga] = useState(0)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)

  // La búsqueda se envía al servidor cuando el usuario deja de escribir.
  useEffect(() => {
    const temporizador = setTimeout(() => {
      setBusqueda(texto)
      setPagina(0)
    }, RETARDO_BUSQUEDA_MS)
    return () => clearTimeout(temporizador)
  }, [texto])

  useEffect(() => {
    let vigente = true
    setCargando(true)
    api
      .listarArticulos({
        pagina,
        tamano: TAMANO,
        estado: estado || undefined,
        q: busqueda || undefined,
      })
      .then((respuesta) => {
        if (!vigente) return
        setArticulos(respuesta.content)
        setTotalPaginas(respuesta.totalPages)
        setError(null)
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
  }, [pagina, estado, busqueda, recarga])

  async function cambiarEstado(id: number, accion: Accion) {
    try {
      await api[accion](id)
      setRecarga((valor) => valor + 1)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }

  return (
    <section>
      <h1>Artículos</h1>
      <div className="filtros">
        <div>
          <label htmlFor="estado">Estado</label>
          <select id="estado" value={estado} onChange={(e) => { setEstado(e.target.value); setPagina(0) }}>
            {ESTADOS.map((opcion) => (
              <option key={opcion.valor} value={opcion.valor}>
                {opcion.texto}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="texto">Buscar por título o slug</label>
          <input
            id="texto"
            type="search"
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
            placeholder="bitcoin"
          />
        </div>
        <Link className="boton" to="/articulos/nuevo">
          Nuevo artículo
        </Link>
      </div>
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      <table className="tabla">
        <thead>
          <tr>
            <th>Título</th>
            <th>Estado</th>
            <th>Categoría</th>
            <th>Actualizado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {articulos.map((articulo) => {
            const accion = accionDe(articulo.status)
            return (
              <tr key={articulo.id}>
                <td>
                  <Link to={`/articulos/${articulo.id}`}>{articulo.title}</Link>
                </td>
                <td>
                  <span className={`estado ${articulo.status.toLowerCase()}`}>{articulo.status}</span>
                </td>
                <td>{articulo.category?.name ?? '—'}</td>
                <td>{fecha(articulo.updatedAt)}</td>
                <td>
                  <button
                    type="button"
                    className="secundario"
                    onClick={() => void cambiarEstado(articulo.id, accion)}
                  >
                    {TEXTO_ACCION[accion]}
                  </button>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
      {!cargando && articulos.length === 0 && <p className="muted">No hay artículos con estos filtros.</p>}
      <nav aria-label="Paginación" className="paginacion">
        <button type="button" className="secundario" onClick={() => setPagina((p) => p - 1)} disabled={pagina === 0}>
          Anterior
        </button>
        <span className="muted">
          Página {pagina + 1} de {Math.max(totalPaginas, 1)}
        </span>
        <button
          type="button"
          className="secundario"
          onClick={() => setPagina((p) => p + 1)}
          disabled={pagina + 1 >= totalPaginas}
        >
          Siguiente
        </button>
      </nav>
    </section>
  )
}
