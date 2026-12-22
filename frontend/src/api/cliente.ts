// Cliente HTTP mínimo sobre fetch. Agrega el token, interpreta ProblemDetail
// y expone los errores por campo para mostrarlos junto a cada input.

const CLAVE_SESION = 'reverso.sesion'

export class ApiError extends Error {
  readonly estado: number
  readonly errores: Record<string, string>

  constructor(estado: number, mensaje: string, errores: Record<string, string> = {}) {
    super(mensaje)
    this.estado = estado
    this.errores = errores
  }
}

type Oyente = () => void
let alExpirarSesion: Oyente | null = null

/** El AuthContext se registra aquí para cerrar sesión si el backend responde 401. */
export function onSesionExpirada(oyente: Oyente | null) {
  alExpirarSesion = oyente
}

export function leerToken(): string | null {
  try {
    const crudo = localStorage.getItem(CLAVE_SESION)
    return crudo ? (JSON.parse(crudo).token as string) : null
  } catch {
    return null
  }
}

export { CLAVE_SESION }

export async function api<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const token = leerToken()
  const headers = new Headers(opciones.headers)
  if (opciones.body) headers.set('Content-Type', 'application/json')
  if (token) headers.set('Authorization', `Bearer ${token}`)

  let respuesta: Response
  try {
    respuesta = await fetch(`/api${ruta}`, { ...opciones, headers })
  } catch {
    throw new ApiError(0, 'No pudimos conectar con el servidor. Revisa tu conexión.')
  }

  if (respuesta.status === 204) return undefined as T
  const cuerpo = await respuesta.json().catch(() => null)

  if (!respuesta.ok) {
    if (respuesta.status === 401 && token) alExpirarSesion?.()
    throw new ApiError(
      respuesta.status,
      cuerpo?.detail ?? 'Ocurrió un error inesperado.',
      cuerpo?.errores ?? {},
    )
  }
  return cuerpo as T
}

export const json = (datos: unknown) => JSON.stringify(datos)
