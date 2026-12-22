// Conversión entre los pasos del formulario y el formato de la API (solo presentación, sin reglas de negocio).
import type { Operacion } from '../../api/tipos'

export interface PasoEditable {
  operacion: Operacion | ''
  tipoA: string
  numeroA: string
  tipoB: string
  numeroB: string
}
export interface ValoresTaller { pasos: PasoEditable[]; justificacion: string }

export const MAX_PASOS = 10
export const pasoVacio = (): PasoEditable => ({ operacion: '', tipoA: 'precio', numeroA: '', tipoB: 'porcentaje', numeroB: '' })

/** Convierte el operando del formulario al formato que entiende el backend («precio», «paso:2», «100»). */
export const operando = (tipo: string, numero: string) => (tipo === 'numero' ? numero.trim().replace(',', '.') : tipo)

/** Lo contrario: de «paso:2» o «100» a los campos del formulario. */
export function aEditable(op: Operacion, a: string, b: string): PasoEditable {
  const separar = (x: string) => (/^\d/.test(x) ? { tipo: 'numero', numero: x } : { tipo: x, numero: '' })
  const sa = separar(a)
  const sb = separar(b)
  return { operacion: op, tipoA: sa.tipo, numeroA: sa.numero, tipoB: sb.tipo, numeroB: sb.numero }
}

