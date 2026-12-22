import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { CLAVE_SESION, onSesionExpirada } from '../api/cliente'
import type { AuthResponse, Usuario } from '../api/tipos'

interface Sesion {
  token: string
  expiraEn: string
  usuario: Usuario
}

interface AuthValor {
  usuario: Usuario | null
  iniciar: (respuesta: AuthResponse) => void
  cerrar: () => void
}

const AuthContext = createContext<AuthValor | null>(null)

function leerSesion(): Sesion | null {
  try {
    const crudo = localStorage.getItem(CLAVE_SESION)
    if (!crudo) return null
    const sesion = JSON.parse(crudo) as Sesion
    return new Date(sesion.expiraEn) > new Date() ? sesion : null
  } catch {
    return null
  }
}

/** Guarda la sesión (token JWT con expiración) y la comparte con toda la app. */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [sesion, setSesion] = useState<Sesion | null>(leerSesion)

  const cerrar = useCallback(() => {
    try { localStorage.removeItem(CLAVE_SESION) } catch { /* almacenamiento bloqueado */ }
    setSesion(null)
  }, [])

  const iniciar = useCallback((r: AuthResponse) => {
    const nueva: Sesion = { token: r.token, expiraEn: r.expiraEn, usuario: r.usuario }
    try { localStorage.setItem(CLAVE_SESION, JSON.stringify(nueva)) } catch { /* almacenamiento bloqueado */ }
    setSesion(nueva)
  }, [])

  useEffect(() => {
    onSesionExpirada(cerrar)
    return () => onSesionExpirada(null)
  }, [cerrar])

  const valor = useMemo(() => ({ usuario: sesion?.usuario ?? null, iniciar, cerrar }), [sesion, iniciar, cerrar])
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider')
  return ctx
}

/** Ruta de inicio según el rol. */
// eslint-disable-next-line react-refresh/only-export-components
export const inicioDe = (u: Usuario) => (u.rol === 'DOCENTE' ? '/docente' : '/estudiante')
