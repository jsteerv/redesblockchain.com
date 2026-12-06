import { ApiError } from './api'

/** Texto para mostrar de un error: el detalle del servidor o un aviso de conexión. */
export function mensajeDe(error: unknown): string {
  return error instanceof ApiError ? error.message : 'No se pudo conectar con el servidor.'
}
