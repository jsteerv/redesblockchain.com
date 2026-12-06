import { useCallback, useEffect, useRef, useState } from 'react'
import { api, type Media } from '../api'
import { mensajeDe } from '../errores'

function tamano(bytes: number): string {
  return bytes < 1024 * 1024 ? `${Math.round(bytes / 1024)} KB` : `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

/** Imágenes subidas al sitio: se suben aquí o desde el editor de un artículo. */
export default function Medios() {
  const [medios, setMedios] = useState<Media[]>([])
  const [subiendo, setSubiendo] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const selectorArchivo = useRef<HTMLInputElement>(null)

  const cargar = useCallback(() => {
    api
      .listarMedios()
      .then((respuesta) => setMedios(respuesta.content))
      .catch((e) => setError(mensajeDe(e)))
  }, [])

  useEffect(() => {
    cargar()
  }, [cargar])

  async function subir(event: React.ChangeEvent<HTMLInputElement>) {
    const fichero = event.target.files?.[0]
    event.target.value = ''
    if (!fichero) return
    setSubiendo(true)
    setError(null)
    try {
      await api.subirMedio(fichero)
      cargar()
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setSubiendo(false)
    }
  }

  return (
    <section>
      <h1>Medios</h1>
      <div className="acciones">
        <button type="button" onClick={() => selectorArchivo.current?.click()} disabled={subiendo}>
          {subiendo ? 'Subiendo…' : 'Subir imagen'}
        </button>
        <input
          ref={selectorArchivo}
          type="file"
          accept="image/png,image/jpeg,image/webp"
          onChange={(e) => void subir(e)}
          hidden
        />
        <span className="muted">PNG, JPEG o WebP de hasta 5 MB.</span>
      </div>
      {error && (
        <p role="alert" className="error">
          {error}
        </p>
      )}
      <ul className="rejilla">
        {medios.map((medio) => (
          <li key={medio.id}>
            <figure>
              <img src={medio.url} alt={medio.filename} loading="lazy" />
              <figcaption>
                {medio.filename} <span className="muted">· {tamano(medio.sizeBytes)}</span>
              </figcaption>
            </figure>
          </li>
        ))}
      </ul>
      {medios.length === 0 && <p className="muted">Todavía no hay imágenes subidas.</p>}
    </section>
  )
}
