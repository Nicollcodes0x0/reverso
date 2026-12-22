import robiAvatar from '../assets/arte/robi-avatar.webp'
import robiChispa from '../assets/arte/robi-chispa.webp'
import robiDuda from '../assets/arte/personajes/robi-duda.webp'
import robiFeliz from '../assets/arte/personajes/robi-feliz.webp'
import robiOrgullo from '../assets/arte/personajes/robi-orgullo.webp'
import robiPena from '../assets/arte/personajes/robi-pena.webp'
import robiSorpresa from '../assets/arte/personajes/robi-sorpresa.webp'
import rubiRetrato from '../assets/arte/personajes/rubi-retrato.webp'
import { useCompanero } from './companero'
import { ALTO, MARIONETA } from './piezas'
import type { Animo } from './tipos'

const ANILLO: Record<Animo, string> = {
  normal: 'ring-violeta/50',
  pensando: 'ring-amarillo/80 animate-pulse',
  feliz: 'ring-verde/80',
  orgulloso: 'ring-amarillo',
  confundido: 'ring-coral/80',
  sorprendido: 'ring-cian/80',
  triste: 'ring-violeta-claro/70',
}

const TEXTO: Record<Animo, string> = {
  normal: 'tu compañero robot',
  pensando: 'está probando tus pasos',
  feliz: 'está feliz',
  orgulloso: 'está orgulloso de ti',
  confundido: 'está confundido',
  sorprendido: 'se sorprende',
  triste: 'está triste',
}

/** Caras de Robi del Figma (E16). */
const CARA_ROBI: Record<Animo, string> = {
  normal: robiAvatar, pensando: robiSorpresa, feliz: robiFeliz, orgulloso: robiOrgullo,
  confundido: robiDuda, sorprendido: robiSorpresa, triste: robiPena,
}

/** En el Figma, el ánimo de Rubí (E32) se muestra con su retrato y un emoji. */
const EMOJI: Record<Animo, string | null> = {
  normal: null, pensando: '🤔', feliz: '😊', orgulloso: '🌟', confundido: '❓', sorprendido: '😮', triste: '😢',
}

/** Animación según el ánimo: se sacude al confundirse y salta de alegría al aprender. */
const MOVIMIENTO: Partial<Record<Animo, string>> = { confundido: 'sacudiendo', feliz: 'saltando', orgulloso: 'saltando' }

/**
 * Retrato circular del robot del estudiante (Robi o Rubí, arte del Figma).
 * La cara y el color del anillo cambian con su ánimo.
 */
export function Robi({ animo = 'normal', className = 'size-24' }: { animo?: Animo; className?: string }) {
  const { tipo, nombre } = useCompanero()
  const src = tipo === 'RUBI' ? rubiRetrato : CARA_ROBI[animo]
  const emoji = tipo === 'RUBI' ? EMOJI[animo] : null
  return (
    <span key={animo} className={`relative inline-block shrink-0 rounded-full ${MOVIMIENTO[animo] ?? ''} ${className}`}>
      <img src={src} alt={`${nombre} ${TEXTO[animo]}`} width={240} height={240}
        className={`size-full rounded-full bg-noche object-cover ring-4 transition ${ANILLO[animo]}`} />
      {emoji && <span aria-hidden className="absolute -bottom-1 -right-1 grid size-[38%] place-items-center rounded-full bg-noche text-[clamp(12px,2.2vw,22px)] ring-2 ring-borde">{emoji}</span>}
    </span>
  )
}

export type AnimacionRobot = '' | 'respirando' | 'caminando' | 'bailando' | 'saltando' | 'saludando'

/**
 * El robot de cuerpo entero, armado con piezas del arte del Figma. Cada pieza gira en su
 * articulación con CSS (ver «Marioneta» en index.css): camina, baila, saluda y parpadea sin 3D.
 */
export function RobotCuerpo({ className = '', animacion = '', tipo }: { className?: string; animacion?: AnimacionRobot; tipo?: 'ROBI' | 'RUBI' }) {
  const companero = useCompanero()
  const t = tipo ?? companero.tipo
  const m = MARIONETA[t]
  return (
    <svg viewBox={`-10 -10 ${m.ancho + 20} ${ALTO + 14}`} role="img" aria-label={t === 'RUBI' ? 'Rubí' : 'Robi'}
      className={`marioneta marioneta-${t.toLowerCase()} pointer-events-none select-none ${animacion} ${className}`}>
      <ellipse className="sombra" cx={m.ancho / 2 - 14} cy={ALTO - 8} rx={m.ancho * 0.36} ry={11} fill="rgb(0 0 0 / 0.35)" />
      <g className="cuerpo">
        {m.piezas.map((p) => (
          <g key={p.clase} className={p.clase}>
            <image href={p.src} x={p.x} y={p.y} width={p.w} height={p.h} />
            {p.clase === 'cabeza' && (
              <g className="parpado">
                {m.ojos.map((o) => (
                  <g key={o.x} transform={`rotate(${o.giro} ${o.x} ${o.y})`}>
                    <ellipse cx={o.x} cy={o.y} rx={o.rx} ry={o.ry} fill={m.parpado} />
                    <path d={`M${o.x - o.rx * 0.8} ${o.y} q${o.rx * 0.8} ${o.ry * 0.55} ${o.rx * 1.6} 0`} fill="none" stroke={m.trazo} strokeWidth={6} strokeLinecap="round" />
                  </g>
                ))}
              </g>
            )}
          </g>
        ))}
      </g>
    </svg>
  )
}

/** El robot junto a Chispa, su mascota: ilustración para logros. */
export function RobiConChispa({ className = '' }: { className?: string }) {
  const { tipo, nombre } = useCompanero()
  if (tipo === 'RUBI') {
    return <div className={`grid place-items-center rounded-full bg-[radial-gradient(circle_at_50%_40%,#5a3fe0,#0e0b2b_70%)] ${className}`}><RobotCuerpo className="h-[88%]" animacion="respirando" /><span className="sr-only">{nombre}</span></div>
  }
  return <img src={robiChispa} alt="Robi y su mascota Chispa" width={500} height={500} className={`rounded-full ${className}`} />
}

/** Globo de diálogo del robot (como en el Figma: borde violeta, nombre en cian). */
export function GloboRobi({ children, className = '', tono = 'normal' }: { children: React.ReactNode; className?: string; tono?: 'normal' | 'error' }) {
  const { nombre } = useCompanero()
  return (
    <div className={`rounded-[18px] border-2 p-3.5 text-[15px] leading-snug text-white ${tono === 'error' ? 'border-coral bg-coral/10' : 'border-violeta bg-superficie-2'} ${className}`}>
      <p className="ceja text-cian">{nombre}</p>
      <div className="mt-1">{children}</div>
    </div>
  )
}
