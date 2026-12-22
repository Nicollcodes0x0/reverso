import { Navigate } from 'react-router-dom'
import type { ApiError } from '../api/cliente'
import { Boton, EstadoVacio } from './ui'

/** Muestra el error de una carga; si el recurso no existe, lleva a la página 404 propia. */
export function ErrorCarga({ error, reintentar }: { error: ApiError; reintentar?: () => void }) {
  if (error.estado === 404) return <Navigate to="/404" replace />
  return (
    <EstadoVacio titulo="No pudimos cargar esta información">
      <p>{error.message}</p>
      {reintentar && <Boton variante="secundario" className="mt-3" onClick={reintentar}>Reintentar</Boton>}
    </EstadoVacio>
  )
}
