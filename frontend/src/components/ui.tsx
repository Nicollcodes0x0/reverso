// Componentes de interfaz reutilizables. Se adaptan al tema claro (docente)
// y al oscuro (estudiante) con la variante «oscuro:».
import { forwardRef, useId, type ButtonHTMLAttributes, type InputHTMLAttributes, type ReactNode,
  type SelectHTMLAttributes, type TextareaHTMLAttributes } from 'react'
import { Link, type LinkProps } from 'react-router-dom'
import type { EstadoMision } from '../api/tipos'
import { ETIQUETA_ESTADO } from '../utils/formato'

type Variante = 'primario' | 'secundario' | 'exito' | 'fantasma' | 'peligro'

// Botones del Figma: píldora de 52 px; el primario brilla en el tema oscuro.
const VARIANTE: Record<Variante, string> = {
  primario: 'bg-violeta text-white hover:bg-violeta-oscuro shadow-brillo',
  secundario: 'bg-white text-violeta border-2 border-violeta hover:bg-violeta-suave oscuro:bg-transparent oscuro:text-violeta-claro oscuro:border-violeta-claro oscuro:hover:bg-superficie-2',
  exito: 'bg-verde text-oscuro hover:brightness-95',
  fantasma: 'bg-transparent text-violeta hover:bg-violeta-suave oscuro:text-violeta-claro oscuro:hover:bg-superficie-2',
  peligro: 'bg-coral text-white hover:bg-[#F2607D] shadow-[0_8px_28px_-6px_rgb(255_122_147/0.7)]',
}

const BASE_BOTON = 'inline-flex min-h-[52px] items-center justify-center gap-2 rounded-full px-6 font-titulo text-[17px] font-semibold transition disabled:cursor-not-allowed disabled:opacity-60'

interface BotonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variante?: Variante
  cargando?: boolean
}

export function Boton({ variante = 'primario', cargando, className = '', children, disabled, ...props }: BotonProps) {
  return (
    <button className={`${BASE_BOTON} ${VARIANTE[variante]} ${className}`} disabled={disabled || cargando} {...props}>
      {cargando && <span aria-hidden className="size-4 animate-spin rounded-full border-2 border-current border-t-transparent" />}
      {children}
    </button>
  )
}

export function BotonLink({ variante = 'primario', className = '', ...props }: LinkProps & { variante?: Variante }) {
  return <Link className={`${BASE_BOTON} ${VARIANTE[variante]} ${className}`} {...props} />
}

const BASE_INPUT = 'min-h-[52px] w-full rounded-[14px] border-2 bg-white px-4 py-3 text-[15px] text-oscuro placeholder:text-oscuro-2/70 transition focus:outline-none oscuro:bg-superficie-2 oscuro:text-white oscuro:placeholder:text-texto-2/70'
const borde = (error?: string) => (error
  ? 'border-coral'
  : 'border-docente-borde focus:border-violeta oscuro:border-borde oscuro:focus:border-violeta')

interface EnvolturaProps {
  etiqueta: string
  error?: string
  ayuda?: ReactNode
  id: string
  children: ReactNode
  className?: string
}

function Envoltura({ etiqueta, error, ayuda, id, children, className = '' }: EnvolturaProps) {
  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      <label htmlFor={id} className="text-[13px] font-semibold text-oscuro-2 oscuro:text-texto-2">{etiqueta}</label>
      {children}
      {error
        ? <p id={`${id}-error`} className="text-[13px] font-medium text-[#D6264F] oscuro:text-coral">{error}</p>
        : ayuda && <p id={`${id}-ayuda`} className="text-[13px] text-oscuro-2 oscuro:text-texto-2">{ayuda}</p>}
    </div>
  )
}

type CampoProps = InputHTMLAttributes<HTMLInputElement> & { etiqueta: string; error?: string; ayuda?: ReactNode; contenedor?: string }

/** Input con etiqueta y error junto al campo (caso 7 de la pauta). */
export const Campo = forwardRef<HTMLInputElement, CampoProps>(function Campo(
  { etiqueta, error, ayuda, contenedor, className = '', id, ...props }, ref) {
  const autoId = useId()
  const campoId = id ?? autoId
  return (
    <Envoltura etiqueta={etiqueta} error={error} ayuda={ayuda} id={campoId} className={contenedor}>
      <input ref={ref} id={campoId} aria-invalid={!!error}
        aria-describedby={error ? `${campoId}-error` : ayuda ? `${campoId}-ayuda` : undefined}
        className={`${BASE_INPUT} ${borde(error)} ${className}`} {...props} />
    </Envoltura>
  )
})

type AreaProps = TextareaHTMLAttributes<HTMLTextAreaElement> & { etiqueta: string; error?: string; ayuda?: ReactNode; contenedor?: string }

export const AreaTexto = forwardRef<HTMLTextAreaElement, AreaProps>(function AreaTexto(
  { etiqueta, error, ayuda, contenedor, className = '', id, ...props }, ref) {
  const autoId = useId()
  const campoId = id ?? autoId
  return (
    <Envoltura etiqueta={etiqueta} error={error} ayuda={ayuda} id={campoId} className={contenedor}>
      <textarea ref={ref} id={campoId} aria-invalid={!!error} rows={3}
        aria-describedby={error ? `${campoId}-error` : ayuda ? `${campoId}-ayuda` : undefined}
        className={`${BASE_INPUT} ${borde(error)} resize-y ${className}`} {...props} />
    </Envoltura>
  )
})

type SelectorProps = SelectHTMLAttributes<HTMLSelectElement> & { etiqueta: string; error?: string; ayuda?: ReactNode; contenedor?: string }

export const Selector = forwardRef<HTMLSelectElement, SelectorProps>(function Selector(
  { etiqueta, error, ayuda, contenedor, className = '', id, children, ...props }, ref) {
  const autoId = useId()
  const campoId = id ?? autoId
  return (
    <Envoltura etiqueta={etiqueta} error={error} ayuda={ayuda} id={campoId} className={contenedor}>
      <select ref={ref} id={campoId} aria-invalid={!!error}
        aria-describedby={error ? `${campoId}-error` : undefined}
        className={`${BASE_INPUT} ${borde(error)} ${className}`} {...props}>{children}</select>
    </Envoltura>
  )
})

// Chips de estado del Figma: fondo suave, punto de color y texto oscuro.
const ESTILO_CHIP: Record<EstadoMision, { fondo: string; punto: string }> = {
  BORRADOR: { fondo: 'bg-violeta-suave', punto: 'bg-violeta' },
  PUBLICADA: { fondo: 'bg-cian-suave', punto: 'bg-[#0FA89A]' },
  ARCHIVADA: { fondo: 'bg-coral-suave', punto: 'bg-[#D6264F]' },
}

export function ChipEstado({ estado }: { estado: EstadoMision }) {
  return (
    <span className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-semibold text-oscuro ${ESTILO_CHIP[estado].fondo}`}>
      <span aria-hidden className={`size-2 rounded-full ${ESTILO_CHIP[estado].punto}`} />
      {ETIQUETA_ESTADO[estado]}
    </span>
  )
}

export function Tarjeta({ className = '', children }: { className?: string; children: ReactNode }) {
  return (
    <section className={`rounded-[20px] border border-docente-borde bg-white p-5 shadow-suave oscuro:border-borde oscuro:bg-superficie oscuro:shadow-none sm:p-6 ${className}`}>
      {children}
    </section>
  )
}

export function Cargando({ texto = 'Cargando…' }: { texto?: string }) {
  return (
    <div role="status" className="flex items-center justify-center gap-3 py-16 text-oscuro-2 oscuro:text-texto-2">
      <span aria-hidden className="size-5 animate-spin rounded-full border-2 border-violeta border-t-transparent" />
      {texto}
    </div>
  )
}

export function EstadoVacio({ titulo, children }: { titulo: string; children?: ReactNode }) {
  return (
    <div className="flex flex-col items-center gap-3 rounded-lg border border-dashed border-docente-borde px-6 py-12 text-center oscuro:border-borde">
      <p className="font-titulo text-lg font-semibold text-oscuro oscuro:text-white">{titulo}</p>
      {children && <div className="text-sm text-oscuro-2 oscuro:text-texto-2">{children}</div>}
    </div>
  )
}

/** Paginación del Figma: flechas y números en cuadrados redondeados. */
export function Paginacion({ pagina, totalPaginas, alCambiar }: { pagina: number; totalPaginas: number; alCambiar: (p: number) => void }) {
  if (totalPaginas <= 1) return null
  const inicio = Math.max(0, Math.min(pagina - 1, totalPaginas - 3))
  const numeros = Array.from({ length: Math.min(3, totalPaginas) }, (_, k) => inicio + k)
  const cuadro = 'grid size-11 place-items-center rounded-[12px] border border-docente-borde bg-white text-sm font-semibold text-oscuro transition hover:border-violeta disabled:opacity-40'
  return (
    <nav aria-label="Paginación" className="flex items-center gap-2">
      <button type="button" className={cuadro} aria-label="Página anterior" onClick={() => alCambiar(pagina - 1)} disabled={pagina === 0}>‹</button>
      {numeros.map((n) => (
        <button key={n} type="button" onClick={() => alCambiar(n)} aria-current={n === pagina ? 'page' : undefined}
          aria-label={`Página ${n + 1}`}
          className={n === pagina ? 'grid size-11 place-items-center rounded-[12px] bg-violeta text-sm font-semibold text-white shadow-brillo' : cuadro}>
          {n + 1}
        </button>
      ))}
      <button type="button" className={cuadro} aria-label="Página siguiente" onClick={() => alCambiar(pagina + 1)} disabled={pagina + 1 >= totalPaginas}>›</button>
    </nav>
  )
}

/** Barra de progreso del Figma (violeta sobre lila). */
export function BarraProgreso({ valor, etiqueta, color = 'bg-violeta', fondo = 'bg-violeta-suave', className = '' }:
  { valor: number; etiqueta: string; color?: string; fondo?: string; className?: string }) {
  const v = Math.max(0, Math.min(100, valor))
  return (
    <div className={`h-2.5 overflow-hidden rounded-full ${fondo} ${className}`} role="meter" aria-valuemin={0} aria-valuemax={100} aria-valuenow={Math.round(v)} aria-label={etiqueta}>
      <div className={`h-full rounded-full ${color}`} style={{ width: `${v}%` }} />
    </div>
  )
}
