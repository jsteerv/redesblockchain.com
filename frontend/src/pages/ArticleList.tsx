import { useEffect, useState } from 'react'
import { api, type Article } from '../api'

export default function ArticleList() {
  const [articles, setArticles] = useState<Article[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api
      .listArticles()
      .then((p) => setArticles(p.content))
      .catch((e) => setError(e instanceof Error ? e.message : 'Error'))
  }, [])

  async function publish(id: number) {
    try {
      await api.publishArticle(id)
      const p = await api.listArticles()
      setArticles(p.content)
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Error')
    }
  }

  return (
    <main className="layout">
      <h1>Articulos</h1>
      {error && <p className="error">{error}</p>}
      <p>
        <a href="/admin/articulos/nuevo">Nuevo articulo</a>
      </p>
      <table className="table">
        <thead>
          <tr>
            <th>Titulo</th>
            <th>Estado</th>
            <th>Actualizado</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {articles.map((a) => (
            <tr key={a.id}>
              <td>{a.title}</td>
              <td>{a.status}</td>
              <td>{a.updatedAt?.slice(0, 10)}</td>
              <td>
                <a href={`/admin/articulos/${a.id}`}>Editar</a>
                {a.status === 'BORRADOR' && (
                  <button className="link" onClick={() => publish(a.id)}>
                    Publicar
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  )
}
