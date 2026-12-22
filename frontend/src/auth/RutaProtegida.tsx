import { Navigate, Outlet, useLocation } from 'react-router-dom'
import type { Rol } from '../api/tipos'
import { inicioDe, useAuth } from './AuthContext'

/**
 * Guarda de ruta por rol. Es solo comodidad de navegación:
 * la autorización real la hace Spring Security en cada endpoint.
 */
export function RutaProtegida({ rol }: { rol: Rol }) {
  const { usuario } = useAuth()
  const ubicacion = useLocation()
  if (!usuario) return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />
  if (usuario.rol !== rol) return <Navigate to={inicioDe(usuario)} replace />
  return <Outlet />
}
