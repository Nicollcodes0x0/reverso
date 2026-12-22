import type { EstadoIA } from '../api/tipos'

/** Cuántas consultas de IA quedan hoy. */
export function ConsumoIA({ estado, className = '' }: { estado: EstadoIA; className?: string }) {
  const quedan = Math.max(0, estado.limiteDiario - estado.usadasHoy)
  return (
    <p className={`text-[13px] text-oscuro-2 oscuro:text-texto-2 ${className}`}>
      {estado.plan === 'PREMIUM' ? '⭐ Plan premium' : '🌱 Plan gratis'} · te quedan <strong className="text-oscuro oscuro:text-white">{quedan}</strong> de {estado.limiteDiario} consultas hoy
    </p>
  )
}
