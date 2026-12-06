import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api, type User } from './api'

type Sesion = {
  usuario: User | null
  cargando: boolean
  entrar: (email: string, password: string) => Promise<void>
  salir: () => Promise<void>
}

const Contexto = createContext<Sesion | null>(null)

/**
 * Sesión del panel. Al arrancar pide el token CSRF (hace falta para cualquier cambio)
 * y comprueba si hay sesión abierta; el servidor es quien decide, no la SPA.
 */
export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<User | null>(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    let vigente = true
    api
      .csrf()
      .catch(() => undefined)
      .then(() => api.me())
      .then((actual) => {
        if (vigente) setUsuario(actual)
      })
      .catch(() => {
        if (vigente) setUsuario(null)
      })
      .finally(() => {
        if (vigente) setCargando(false)
      })
    return () => {
      vigente = false
    }
  }, [])

  const sesion = useMemo<Sesion>(
    () => ({
      usuario,
      cargando,
      entrar: async (email, password) => {
        await api.login(email, password)
        setUsuario(await api.me())
      },
      salir: async () => {
        await api.logout()
        setUsuario(null)
      },
    }),
    [usuario, cargando],
  )

  return <Contexto.Provider value={sesion}>{children}</Contexto.Provider>
}

export function useSesion(): Sesion {
  const sesion = useContext(Contexto)
  if (!sesion) {
    throw new Error('useSesion se usa fuera de ProveedorSesion')
  }
  return sesion
}
