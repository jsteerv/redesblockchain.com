// Cliente HTTP del panel. Sin dependencias externas: fetch + tipado.
const BASE = '/api/v1'

export type Article = {
  id: number
  title: string
  slug: string
  summary: string
  contentMd: string
  status: 'BORRADOR' | 'PUBLICADO' | 'ARCHIVADO'
  categoryId: number | null
  publishedAt: string | null
  updatedAt: string
}

export type Page<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${path}`, {
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json', ...(init?.headers ?? {}) },
    ...init,
  })
  if (!res.ok) {
    const body = await res.text()
    throw new Error(`${res.status} ${res.statusText}: ${body}`)
  }
  return res.status === 204 ? (undefined as T) : ((await res.json()) as T)
}

export const api = {
  login: (email: string, password: string) =>
    request<void>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  logout: () => request<void>('/auth/logout', { method: 'POST' }),
  me: () => request<{ email: string; role: string }>('/auth/me'),
  listArticles: (page = 0, size = 20) =>
    request<Page<Article>>(`/admin/articles?page=${page}&size=${size}`),
  getArticle: (id: number) => request<Article>(`/admin/articles/${id}`),
  createArticle: (payload: Partial<Article>) =>
    request<Article>('/admin/articles', { method: 'POST', body: JSON.stringify(payload) }),
  updateArticle: (id: number, payload: Partial<Article>) =>
    request<Article>(`/admin/articles/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  publishArticle: (id: number) =>
    request<Article>(`/admin/articles/${id}/publish`, { method: 'POST' }),
  metrics: () => request<{ published: number; drafts: number; views30d: number }>('/admin/metrics/overview'),
}
