import { useCallback, useEffect, useState } from 'react'
import { api, type ContactMessage, type Subscriber } from '../api'
import { mensajeDe } from '../errores'

type AccionMensaje = 'leerContacto' | 'archivarContacto'

function fecha(iso: string): string {
  return new Date(iso).toLocaleString('es-ES', { dateStyle: 'medium', timeStyle: 'short' })
}

/**
 * Mensajes de contacto y altas de newsletter. Es una página del ADMIN: el servidor
 * rechaza con 403 a cualquier otro rol, y la SPA solo muestra el error.
 */
export default function Comunidad() {
  const [mensajes, setMensajes] = useState<ContactMessage[]>([])
  const [suscriptores, setSuscriptores] = useState<Subscriber[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(() => {
    setCargando(true)
    Promise.all([api.listarContactos(), api.listarSuscriptores()])
      .then(([bandeja, altas]) => {
        setMensajes(bandeja.content)
        setSuscriptores(altas.content)
        setError(null)
      })
      .catch((e) => setError(mensajeDe(e)))
      .finally(() => setCargando(false))
  }, [])

  useEffect(() => {
    cargar()
  }, [cargar])

  async function moderar(id: number, accion: AccionMensaje) {
    try {
      await api[accion](id)
      cargar()
    } catch (e) {
      setError(mensajeDe(e))
    }
  }

  async function darDeBaja(id: number) {
    try {
      await api.darDeBajaSuscriptor(id)
      cargar()
    } catch (e) {
      setError(mensajeDe(e))
    }
  }

  return (
    <section>
      <h1>Comunidad</h1>
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      <h2>Mensajes de contacto</h2>
      <ul className="mensajes">
        {mensajes.map((mensaje) => (
          <li key={mensaje.id} className="tarjeta">
            <p className="mensaje__cabecera">
              <strong>{mensaje.nombre}</strong>
              <span className="muted">
                {' '}
                · {mensaje.correo} · {fecha(mensaje.createdAt)}
              </span>
              {!mensaje.leido && <span className="estado nuevo">Sin leer</span>}
            </p>
            {mensaje.asunto && <p className="mensaje__asunto">{mensaje.asunto}</p>}
            <p className="mensaje__cuerpo">{mensaje.cuerpo}</p>
            <div className="acciones">
              {!mensaje.leido && (
                <button type="button" className="secundario" onClick={() => void moderar(mensaje.id, 'leerContacto')}>
                  Marcar como leído
                </button>
              )}
              <button type="button" className="secundario" onClick={() => void moderar(mensaje.id, 'archivarContacto')}>
                Archivar
              </button>
            </div>
          </li>
        ))}
      </ul>
      {!cargando && mensajes.length === 0 && <p className="muted">No hay mensajes en la bandeja.</p>}

      <h2>Suscriptores de la newsletter</h2>
      <table className="tabla">
        <thead>
          <tr>
            <th>Correo</th>
            <th>Estado</th>
            <th>Alta</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {suscriptores.map((suscriptor) => (
            <tr key={suscriptor.id}>
              <td>{suscriptor.correo}</td>
              <td>
                <span className={`estado ${suscriptor.estado === 'ACTIVO' ? 'publicado' : 'archivado'}`}>
                  {suscriptor.estado}
                </span>
              </td>
              <td>{fecha(suscriptor.createdAt)}</td>
              <td>
                {suscriptor.estado === 'ACTIVO' && (
                  <button type="button" className="secundario" onClick={() => void darDeBaja(suscriptor.id)}>
                    Dar de baja
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {!cargando && suscriptores.length === 0 && <p className="muted">Todavía no hay suscriptores.</p>}
    </section>
  )
}
