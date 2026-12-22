// Piezas visuales compartidas por las pantallas del estudiante (E4–E8 del Figma).
import type { Asignatura, MisionDisponible } from '../../api/tipos'
import mercado from '../../assets/arte/mision-mercado.webp'
import { useCompanero } from '../../robi/companero'
import { Robi } from '../../robi/Robi'

export const ESTADO_MISION: Record<MisionDisponible['miEstado'], { texto: string; clase: string }> = {
  NO_INICIADA: { texto: 'Nueva', clase: 'bg-amarillo text-oscuro' },
  EN_PROGRESO: { texto: 'Enseñando', clase: 'bg-violeta text-white' },
  CORRECTA: { texto: '¡Aprendió!', clase: 'bg-cian text-oscuro' },
  COMPLETADA: { texto: 'Completada ✓', clase: 'bg-verde text-oscuro' },
}

/** Barra de energía de Robi (degradado amarillo → cian, como en el Figma). */
export function BarraEnergia({ valor, className = '' }: { valor: number; className?: string }) {
  const { nombre } = useCompanero()
  const v = Math.max(0, Math.min(100, Math.round(valor)))
  return (
    <div className={className}>
      <div className="flex items-center justify-between text-[13px] font-semibold">
        <span className="text-amarillo">⚡ Energía de {nombre}</span>
        <span>{v}%</span>
      </div>
      <div className="mt-1.5 h-2.5 overflow-hidden rounded-full bg-superficie-2" role="meter" aria-valuemin={0} aria-valuemax={100} aria-valuenow={v} aria-label={`Energía de ${nombre}`}>
        <div className="h-full rounded-full bg-gradient-to-r from-amarillo via-verde to-cian" style={{ width: `${v}%` }} />
      </div>
    </div>
  )
}

/** HUD del mapa: avatar de Robi, nivel y energía. */
export function HudRobi({ nivel, energia, className = '' }: { nivel: number; energia: number; className?: string }) {
  const { nombre } = useCompanero()
  return (
    <div className={`flex items-center gap-3 rounded-[24px] border border-borde bg-noche/85 p-2.5 pr-5 backdrop-blur ${className}`}>
      <Robi className="size-12 ring-2" />
      <div className="min-w-0 flex-1">
        <p className="font-titulo text-sm font-semibold">{nombre} · Nivel {nivel}</p>
        <BarraEnergia valor={energia} />
      </div>
    </div>
  )
}

/** Chip con el ícono y el nombre de la asignatura, en su color. */
export function ChipAsignatura({ asignatura, className = '' }: { asignatura: Asignatura; className?: string }) {
  return (
    <span className={`ceja inline-flex items-center gap-1.5 ${className}`} style={{ color: asignatura.color }}>
      <span aria-hidden>{asignatura.icono}</span>{asignatura.nombre}
    </span>
  )
}

/**
 * Arte de la misión: la ilustración del mercado (Figma) para las misiones de Matemática y,
 * para el resto, un degradado con el color y el ícono de su asignatura.
 */
export function ArteMision({ asignatura, className = '' }: { asignatura: Asignatura; className?: string }) {
  if (asignatura.codigo === 'MA') {
    return <img src={mercado} alt="" className={`object-cover ${className}`} />
  }
  return (
    <div aria-hidden className={`relative grid place-items-center overflow-hidden ${className}`}
      style={{ background: `radial-gradient(120% 140% at 20% 0%, ${asignatura.color}cc, #2A2366 55%, #0E0B2B)` }}>
      <span className="text-6xl drop-shadow-[0_6px_20px_rgb(0_0_0/0.4)]">{asignatura.icono}</span>
      <span className="absolute left-[12%] top-[20%] size-1.5 rounded-full bg-white/70" />
      <span className="absolute right-[18%] top-[30%] size-1 rounded-full bg-white/60" />
      <span className="absolute bottom-[22%] right-[30%] size-1 rounded-full bg-amarillo/80" />
    </div>
  )
}
