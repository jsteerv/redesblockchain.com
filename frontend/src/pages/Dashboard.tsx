import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type PanelSummary, type VisitsSummary } from '../api'
import { mensajeDe } from '../errores'

function Indicador({ etiqueta, valor }: { etiqueta: string; valor: number | undefined }) {
  return (
    <div className="tarjeta">
      <span className="muted">{etiqueta}</span>
      <strong>{valor ?? '—'}</strong>
    </div>
  )
}

/** Indicadores del panel. Todos vienen del servidor: no hay cifras estimadas. */
export default function Dashboard() {
  const [resumen, setResumen] = useState<PanelSummary | null>(null)
  const [visitas, setVisitas] = useState<VisitsSummary | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let vigente = true
    Promise.all([api.resumenPanel(), api.visitas()])
      .then(([panel, metricas]) => {
        if (!vigente) return
        setResumen(panel)
        setVisitas(metricas)
      })
      .catch((e) => {
        if (vigente) setError(mensajeDe(e))
      })
    return () => {
      vigente = false
    }
  }, [])

  return (
    <section>
      <h1>Panel</h1>
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      <div className="tarjetas">
        <Indicador etiqueta="Publicados" valor={resumen?.articulos.publicados} />
        <Indicador etiqueta="Borradores" valor={resumen?.articulos.borradores} />
        <Indicador etiqueta="Archivados" valor={resumen?.articulos.archivados} />
        <Indicador etiqueta="Medios" valor={resumen?.medios} />
        <Indicador etiqueta="Eventos pendientes" valor={resumen?.outbox.pendientes} />
        <Indicador etiqueta="Eventos fallidos" valor={resumen?.outbox.fallidos} />
        <Indicador etiqueta="Visitas (30 días)" valor={resumen?.visitas30dias} />
        <Indicador etiqueta="Suscriptores" valor={resumen?.suscriptores} />
        <Indicador etiqueta="Mensajes sin leer" valor={resumen?.mensajesSinLeer} />
      </div>
      <h2>Más leídos (30 días)</h2>
      <ul className="listado">
        {visitas?.porArticulo.map((articulo) => (
          <li key={articulo.articuloId}>
            <a href={`/articulos/${articulo.slug}`} target="_blank" rel="noreferrer">
              {articulo.titulo}
            </a>
            <span className="muted"> · {articulo.visitas} visitas</span>
          </li>
        ))}
      </ul>
      {visitas && visitas.porArticulo.length === 0 && <p className="muted">Todavía no hay visitas registradas.</p>}
      <h2>Últimos publicados</h2>
      <ul className="listado">
        {resumen?.ultimosPublicados.map((articulo) => (
          <li key={articulo.slug}>
            <a href={`/articulos/${articulo.slug}`} target="_blank" rel="noreferrer">
              {articulo.titulo}
            </a>
            <span className="muted"> · {articulo.fecha}</span>
          </li>
        ))}
      </ul>
      <p>
        <Link to="/articulos/nuevo">Nuevo artículo</Link>
      </p>
    </section>
  )
}
