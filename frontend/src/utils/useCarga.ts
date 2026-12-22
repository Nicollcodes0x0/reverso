import { useCallback, useEffect, useState } from 'react'
import { ApiError } from '../api/cliente'

/** Carga datos del backend y expone estado de carga, error y una función para recargar. */
export function useCarga<T>(cargar: () => Promise<T>, dependencias: unknown[]) {
  const [datos, setDatos] = useState<T | null>(null)
  const [error, setError] = useState<ApiError | null>(null)
  const [cargando, setCargando] = useState(true)
  const [version, setVersion] = useState(0)

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const fn = useCallback(cargar, dependencias)

  useEffect(() => {
    let vigente = true
    setCargando(true)
    fn()
      .then((d) => { if (vigente) { setDatos(d); setError(null) } })
      .catch((e) => { if (vigente) setError(e instanceof ApiError ? e : new ApiError(500, 'Error inesperado')) })
      .finally(() => { if (vigente) setCargando(false) })
    return () => { vigente = false }
  }, [fn, version])

  const recargar = useCallback(() => setVersion((v) => v + 1), [])
  return { datos, setDatos, error, cargando, recargar }
}
