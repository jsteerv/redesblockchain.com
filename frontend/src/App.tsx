import { Navigate, Route, Routes } from 'react-router-dom'
import Login from './pages/Login'
import ArticleList from './pages/ArticleList'
import ArticleEdit from './pages/ArticleEdit'
import Dashboard from './pages/Dashboard'

// Estructura de rutas del panel. Cada pagina es un modulo de la funcionalidad.
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Dashboard />} />
      <Route path="/articulos" element={<ArticleList />} />
      <Route path="/articulos/nuevo" element={<ArticleEdit />} />
      <Route path="/articulos/:id" element={<ArticleEdit />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
