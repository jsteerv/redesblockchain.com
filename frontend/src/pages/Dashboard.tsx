import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, type PanelSummary } from '../api'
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
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let vigente = true
    api
      .resumenPanel()
      .then((datos) => {
        if (vigente) setResumen(datos)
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
      </div>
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
