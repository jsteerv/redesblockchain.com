import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import RequireAuth from './components/RequireAuth'
import ArticleEdit from './pages/ArticleEdit'
import ArticleList from './pages/ArticleList'
import Comunidad from './pages/Comunidad'
import Dashboard from './pages/Dashboard'
import Login from './pages/Login'
import Medios from './pages/Medios'

// Estructura de rutas del panel. Cada pagina es un modulo de la funcionalidad.
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<RequireAuth />}>
        <Route element={<Layout />}>
          <Route path="/" element={<Dashboard />} />
          <Route path="/articulos" element={<ArticleList />} />
          <Route path="/articulos/nuevo" element={<ArticleEdit />} />
          <Route path="/articulos/:id" element={<ArticleEdit />} />
          <Route path="/medios" element={<Medios />} />
          <Route path="/comunidad" element={<Comunidad />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
