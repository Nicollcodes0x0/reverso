import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { ApiError } from '../api/cliente'
import type { EstadoMision, Operacion, TipoPatron } from '../api/tipos'

const pesos = new Intl.NumberFormat('es-CL', { style: 'currency', currency: 'CLP', maximumFractionDigits: 0 })
const numero = new Intl.NumberFormat('es-CL', { maximumFractionDigits: 2 })
const fecha = new Intl.DateTimeFormat('es-CL', { dateStyle: 'medium', timeStyle: 'short' })

export const formatearPesos = (valor: number | null | undefined) => (valor == null ? '—' : pesos.format(valor))
export const formatearNumero = (valor: number | null | undefined) => (valor == null ? '—' : numero.format(valor))
export const formatearFecha = (iso: string | null | undefined) => (iso ? fecha.format(new Date(iso)) : '—')

export const ETIQUETA_ESTADO: Record<EstadoMision, string> = {
  BORRADOR: 'Borrador',
  PUBLICADA: 'Publicada',
  ARCHIVADA: 'Archivada',
}

export const SIMBOLO: Record<Operacion, string> = {
  SUMAR: '+',
  RESTAR: '−',
  MULTIPLICAR: '×',
  DIVIDIR: '÷',
}

export const ETIQUETA_OPERACION: Record<Operacion, string> = {
  SUMAR: 'Sumar',
  RESTAR: 'Restar',
  MULTIPLICAR: 'Multiplicar',
  DIVIDIR: 'Dividir',
}

export const ETIQUETA_PATRON: Record<TipoPatron, string> = {
  PORCENTAJE_COMO_PESOS: 'Suma o resta el % directo al precio',
  SOLO_CALCULA_EL_PORCENTAJE: 'Confunde la parte con el total',
  OPERACION_INVERTIDA: 'Suma cuando debía restar (o al revés)',
  OLVIDA_DIVIDIR_POR_CIEN: 'Olvida dividir por 100',
  INVIERTE_ORDEN: 'Invierte dos pasos seguidos',
  OMITE_PASO: 'Se salta un paso',
  USA_DISTRACTOR: 'Incluye un paso que no corresponde',
  ORDEN_INCORRECTO: 'Ordena los pasos de otra manera',
}

/** Fecha corta como en el Figma: «Hoy», «Ayer» o «25 nov». */
export function fechaCorta(iso: string | null | undefined) {
  if (!iso) return '—'
  const d = new Date(iso)
  const hoy = new Date()
  const dias = Math.floor((new Date(hoy.toDateString()).getTime() - new Date(d.toDateString()).getTime()) / 86_400_000)
  if (dias === 0) return 'Hoy'
  if (dias === 1) return 'Ayer'
  return new Intl.DateTimeFormat('es-CL', { day: 'numeric', month: 'short' }).format(d).replace('.', '')
}

/** Primer nombre para saludos («Hola, profe Nicol»). */
export const primerNombre = (nombre: string | undefined) => (nombre ?? '').split(' ')[0]


/** «paso:2» → «resultado del paso 2»; «precio» → «precio». Solo presentación. */
export function describirOperando(operando: string) {
  if (operando.startsWith('paso:')) return `resultado del paso ${operando.slice(5)}`
  return operando
}

/**
 * Lleva los errores por campo del backend («desafios[2].porcentaje») a React Hook Form
 * («desafios.2.porcentaje») para mostrarlos junto a cada input.
 * Devuelve el mensaje general para la notificación.
 */
export function aplicarErroresServidor<T extends FieldValues>(error: unknown, setError: UseFormSetError<T>): string {
  if (error instanceof ApiError) {
    Object.entries(error.errores).forEach(([campo, mensaje]) => {
      const nombre = campo.replace(/\[(\d+)\]/g, '.$1') as Path<T>
      setError(nombre, { type: 'server', message: mensaje })
    })
    return error.message
  }
  return 'Ocurrió un error inesperado.'
}
