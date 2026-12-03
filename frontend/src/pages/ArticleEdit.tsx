import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { api } from '../api'

export default function ArticleEdit() {
  const { id } = useParams()
  const isNew = !id
  const [title, setTitle] = useState('')
  const [summary, setSummary] = useState('')
  const [contentMd, setContentMd] = useState('')
  const [status, setStatus] = useState('BORRADOR')
  const [message, setMessage] = useState<string | null>(null)

  useEffect(() => {
    if (!id) return
    api
      .getArticle(Number(id))
      .then((a) => {
        setTitle(a.title)
        setSummary(a.summary)
        setContentMd(a.contentMd)
        setStatus(a.status)
      })
      .catch((e) => setMessage(e instanceof Error ? e.message : 'Error'))
  }, [id])

  async function save(event: React.FormEvent) {
    event.preventDefault()
    const payload = { title, summary, contentMd }
    try {
      if (isNew) await api.createArticle(payload)
      else await api.updateArticle(Number(id), payload)
      setMessage('Guardado')
    } catch (e) {
      setMessage(e instanceof Error ? e.message : 'Error')
    }
  }

  return (
    <main className="layout">
      <h1>{isNew ? 'Nuevo articulo' : 'Editar articulo'}</h1>
      <form onSubmit={save} className="form">
        <label htmlFor="title">Titulo</label>
        <input id="title" value={title} onChange={(e) => setTitle(e.target.value)} required />
        <label htmlFor="summary">Resumen</label>
        <textarea id="summary" rows={3} value={summary} onChange={(e) => setSummary(e.target.value)} />
        <label htmlFor="contentMd">Contenido (Markdown)</label>
        <textarea id="contentMd" rows={16} value={contentMd} onChange={(e) => setContentMd(e.target.value)} />
        <p className="muted">Estado: {status}</p>
        {message && <p>{message}</p>}
        <button type="submit">Guardar</button>
      </form>
    </main>
  )
}
