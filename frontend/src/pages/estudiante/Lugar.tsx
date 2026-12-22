import { useEffect, useRef, useState, type PointerEvent as EventoPuntero } from 'react'
import { Link, Navigate, useNavigate, useParams } from 'react-router-dom'
import { estudianteApi } from '../../api/servicios'
import type { MisionDisponible } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando } from '../../components/ui'
import { buscarLugar, guardarLugar, lugarDe, type Lugar } from '../../mundo/lugares'
import { useCompanero } from '../../robi/companero'
import { Robi, RobotCuerpo } from '../../robi/Robi'
import { useCarga } from '../../utils/useCarga'
import { Confeti } from './Confeti'
import { ESTADO_MISION, HudRobi } from './comun'
import { progresoRobi } from './progreso'

/** Zona caminable del escenario (en % del ancho y alto). */
const SUELO = { xMin: 6, xMax: 94, yMin: 58, yMax: 93 }
const VELOCIDAD = 26 // % del escenario por segundo
const CERCA = 15
/** Lugares de las banderas de misión dentro de la escena. */
const BANDERAS = [{ x: 22, y: 70 }, { x: 46, y: 64 }, { x: 36, y: 86 }, { x: 56, y: 80 }]

const limitar = (v: number, min: number, max: number) => Math.min(max, Math.max(min, v))
/** Más arriba en la pantalla = más lejos = más chico (perspectiva simple). */
const escalaPorProfundidad = (y: number) => 0.62 + ((y - SUELO.yMin) / (SUELO.yMax - SUELO.yMin)) * 0.38

type Interactivo = { tipo: 'personaje' } | { tipo: 'mision'; mision: MisionDisponible }

/** Joystick táctil (W1 del Figma): arrastra la perilla para caminar. */
function Joystick({ alMover }: { alMover: (dx: number, dy: number) => void }) {
  const base = useRef<HTMLDivElement>(null)
  const [perilla, setPerilla] = useState({ x: 0, y: 0 })
  const mover = (e: EventoPuntero<HTMLDivElement>) => {
    const r = base.current!.getBoundingClientRect()
    const radio = r.width / 2
    let dx = e.clientX - (r.left + radio)
    let dy = e.clientY - (r.top + radio)
    const largo = Math.hypot(dx, dy)
    if (largo > radio) { dx = (dx / largo) * radio; dy = (dy / largo) * radio }
    setPerilla({ x: dx, y: dy })
    alMover(dx / radio, dy / radio)
  }
  const soltar = () => { setPerilla({ x: 0, y: 0 }); alMover(0, 0) }
  return (
    <div ref={base} role="img" aria-label="Joystick: arrastra para caminar (también puedes usar las flechas del teclado)"
      className="relative size-24 touch-none rounded-full border-2 border-white/25 bg-noche/50 backdrop-blur sm:size-28"
      onPointerDown={(e) => { e.currentTarget.setPointerCapture(e.pointerId); mover(e) }}
      onPointerMove={(e) => { if (e.buttons) mover(e) }} onPointerUp={soltar} onPointerCancel={soltar}>
      <span className="absolute left-1/2 top-1/2 size-11 rounded-full bg-white/80 shadow-[0_0_18px_rgb(255_255_255/0.5)]"
        style={{ transform: `translate(calc(-50% + ${perilla.x}px), calc(-50% + ${perilla.y}px))` }} />
    </div>
  )
}

/** E17–E20: encuentro con el personaje del lugar, que pide ayuda con las misiones de aquí. */
function Encuentro({ lugar, misiones, foco, alCerrar }: { lugar: Lugar; misiones: MisionDisponible[]; foco?: MisionDisponible; alCerrar: () => void }) {
  const { nombre } = useCompanero()
  const p = lugar.personaje
  const ayudado = misiones.length > 0 && misiones.every((m) => m.miEstado === 'COMPLETADA')
  const lista = foco ? [foco, ...misiones.filter((m) => m.id !== foco.id)] : misiones
  const cerrar = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    cerrar.current?.focus()
    const tecla = (e: KeyboardEvent) => { if (e.key === 'Escape') alCerrar() }
    window.addEventListener('keydown', tecla)
    return () => window.removeEventListener('keydown', tecla)
  }, [alCerrar])

  return (
    <div role="dialog" aria-modal="true" aria-labelledby="titulo-encuentro" className="fixed inset-0 z-50 overflow-y-auto">
      <img src={lugar.escena} alt="" aria-hidden className="fixed inset-0 size-full object-cover" />
      <div aria-hidden className="fixed inset-0 bg-gradient-to-b from-noche/60 via-noche/70 to-noche/95" />
      {ayudado && <Confeti />}
      <div className="relative mx-auto flex min-h-full max-w-xl flex-col gap-4 px-4 pb-6 pt-6 sm:pt-10">
        <div className="flex items-center gap-3">
          <button ref={cerrar} type="button" onClick={alCerrar} aria-label="Seguir explorando"
            className="grid size-12 shrink-0 place-items-center rounded-full bg-noche/70 text-xl backdrop-blur hover:bg-superficie-2">←</button>
          <div>
            <p className="ceja text-cian">{lugar.nombre}</p>
            <h2 id="titulo-encuentro" className="text-2xl font-bold">¡Encuentro!</h2>
          </div>
        </div>

        <div className="relative mt-2 h-64 sm:h-72">
          <div className="aparece absolute right-0 top-0 flex flex-col items-center">
            <span className={`grid size-36 place-items-end overflow-hidden rounded-full border-4 bg-[radial-gradient(circle_at_50%_40%,#2a2366,#0e0b2b_75%)] sm:size-52 ${ayudado ? 'saltando' : 'sacudiendo'}`}
              style={{ borderColor: p.color, boxShadow: `0 0 50px ${p.color}77` }}>
              <img src={p.imagen} alt={`${p.nombre}, ${p.quien}`} className="mx-auto h-[92%] object-contain" />
            </span>
            <span className="-mt-3 rounded-full border border-borde bg-noche/90 px-3 py-1.5 text-[13px] font-semibold backdrop-blur">
              {ayudado ? p.animo.ayudado : p.animo.pendiente}
            </span>
          </div>
          <div className="aparece absolute bottom-0 left-0 flex flex-col items-center" style={{ animationDelay: '0.15s' }}>
            <Robi animo={ayudado ? 'orgulloso' : 'sorprendido'} className="size-20 sm:size-28" />
            <span className="mt-2 rounded-full border border-borde bg-noche/90 px-3 py-1.5 text-[13px] font-semibold backdrop-blur">
              {ayudado ? `🌟 ${nombre} está feliz` : `😮 ${nombre} se sorprende`}
            </span>
          </div>
        </div>

        <section className="aparece rounded-[24px] border-2 bg-noche/90 p-5 backdrop-blur" style={{ borderColor: p.color, animationDelay: '0.25s' }}>
          <p className="ceja" style={{ color: p.color }}>{p.nombre}, {p.quien}</p>
          <p className="mt-1.5 text-[17px] leading-snug">{ayudado ? p.gracias : foco ? `${p.saludo} ${`Necesito ayuda con esto: ${foco.objetivo.charAt(0).toLowerCase()}${foco.objetivo.slice(1)}`}` : p.saludo}</p>
          {misiones.length === 0 && <p className="mt-3 text-sm text-texto-2">Por ahora no hay misiones aquí. Tu profe puede publicar una nueva.</p>}
        </section>

        <ul className="flex flex-col gap-2.5">
          {lista.map((m) => (
            <li key={m.id} className="aparece" style={{ animationDelay: '0.35s' }}>
              <Link to={`/estudiante/misiones/${m.id}`}
                className="flex items-center gap-3 rounded-[20px] border border-borde bg-superficie/95 p-3.5 transition hover:border-cian">
                <span aria-hidden className="grid size-11 shrink-0 place-items-center rounded-full text-xl" style={{ backgroundColor: `${m.asignatura.color}33` }}>{m.asignatura.icono}</span>
                <span className="min-w-0 flex-1">
                  <span className="ceja block" style={{ color: m.asignatura.color }}>{m.asignatura.nombre}</span>
                  <span className="block truncate font-semibold">{m.titulo}</span>
                </span>
                <span className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-semibold ${ESTADO_MISION[m.miEstado].clase}`}>
                  {m.miEstado === 'NO_INICIADA' ? <>Ayudar<span className="hidden sm:inline"> a {p.nombre}</span></> : m.miEstado === 'COMPLETADA' ? 'Ver logro' : 'Seguir'}
                </span>
              </Link>
            </li>
          ))}
        </ul>
        <button type="button" onClick={alCerrar} className="mt-auto min-h-[52px] rounded-full border-2 border-violeta-claro font-titulo font-semibold text-violeta-claro hover:bg-superficie-2">
          Seguir explorando
        </button>
      </div>
    </div>
  )
}

/**
 * W1–W4 / E33: el lugar en tercera persona. El robot camina con el joystick, las flechas o tocando
 * el suelo; salta; y al acercarse al personaje o a una bandera puede hablar y empezar la misión.
 */
export default function LugarPagina() {
  const { clave } = useParams()
  const lugar = buscarLugar(clave)
  const navegar = useNavigate()
  const companero = useCompanero()
  const { datos, error, cargando, recargar } = useCarga(estudianteApi.misiones, [])
  const todas = datos?.contenido ?? []
  const misiones = lugar ? todas.filter((m) => lugarDe(m).clave === lugar.clave) : []
  const { nivel, energia } = progresoRobi(todas)

  // Posición del robot: entra caminando desde la izquierda.
  const [pos, setPos] = useState({ x: -6, y: 82 })
  const posRef = useRef(pos)
  const [mirandoIzquierda, setMirandoIzquierda] = useState(false)
  const [caminando, setCaminando] = useState(false)
  const [salto, setSalto] = useState(0)
  const [encuentro, setEncuentro] = useState<{ foco?: MisionDisponible } | null>(null)
  const destino = useRef<{ x: number; y: number } | null>({ x: 24, y: 82 })
  const direccion = useRef({ x: 0, y: 0 })
  const teclas = useRef(new Set<string>())
  const escenario = useRef<HTMLDivElement>(null)

  useEffect(() => { if (lugar) guardarLugar(lugar.clave) }, [lugar])

  // Bucle de movimiento (requestAnimationFrame).
  useEffect(() => {
    let anterior = performance.now()
    let id = 0
    const paso = (ahora: number) => {
      const dt = Math.min(0.05, (ahora - anterior) / 1000)
      anterior = ahora
      const k = teclas.current
      const ix = direccion.current.x + (k.has('ArrowRight') || k.has('d') ? 1 : 0) - (k.has('ArrowLeft') || k.has('a') ? 1 : 0)
      const iy = direccion.current.y + (k.has('ArrowDown') || k.has('s') ? 1 : 0) - (k.has('ArrowUp') || k.has('w') ? 1 : 0)
      if (ix !== 0 || iy !== 0) destino.current = null
      // Fuera del updater: React puede llamarlo más de una vez, así que debe ser puro.
      const p = posRef.current
      let dx = ix
      let dy = iy
      if (dx === 0 && dy === 0 && destino.current) {
        const vx = destino.current.x - p.x
        const vy = destino.current.y - p.y
        const d = Math.hypot(vx, vy)
        if (d < 0.8) destino.current = null
        else { dx = vx / d; dy = vy / d }
      }
      const moviendo = dx !== 0 || dy !== 0
      if (moviendo) {
        const largo = Math.hypot(dx, dy)
        const f = Math.min(1, largo)
        const nx = p.x + (dx / largo) * f * VELOCIDAD * dt
        const ny = p.y + (dy / largo) * f * VELOCIDAD * 0.7 * dt
        const nueva = {
          x: p.x >= SUELO.xMin ? limitar(nx, SUELO.xMin, SUELO.xMax) : nx,
          y: limitar(ny, SUELO.yMin, SUELO.yMax),
        }
        posRef.current = nueva
        setPos(nueva)
      }
      setCaminando(moviendo)
      if (dx < -0.1) setMirandoIzquierda(true)
      else if (dx > 0.1) setMirandoIzquierda(false)
      id = requestAnimationFrame(paso)
    }
    id = requestAnimationFrame(paso)
    return () => cancelAnimationFrame(id)
  }, [])

  // Lo más cercano con lo que se puede hablar.
  const personaje = lugar?.personaje
  const cercano: Interactivo | null = (() => {
    if (!lugar || !personaje) return null
    const dist = (x: number, y: number) => Math.hypot(x - pos.x, (y - pos.y) * 0.8)
    let mejor: { d: number; obj: Interactivo } | null = null
    const dp = dist(personaje.x, personaje.y)
    if (dp < CERCA + 8) mejor = { d: dp, obj: { tipo: 'personaje' } }
    misiones.slice(0, BANDERAS.length).forEach((m, i) => {
      const d = dist(BANDERAS[i].x, BANDERAS[i].y)
      if (d < CERCA && (!mejor || d < mejor.d)) mejor = { d, obj: { tipo: 'mision', mision: m } }
    })
    return (mejor as { obj: Interactivo } | null)?.obj ?? null
  })()

  const cercanoRef = useRef<Interactivo | null>(null)
  useEffect(() => { cercanoRef.current = cercano })
  const hablar = () => {
    const c = cercanoRef.current
    if (c) setEncuentro(c.tipo === 'mision' ? { foco: c.mision } : {})
  }
  const saltar = () => setSalto((s) => s + 1)

  // Teclado: flechas/WASD para caminar, espacio para saltar, E o Enter para hablar.
  useEffect(() => {
    const abajo = (e: KeyboardEvent) => {
      if (encuentro || (e.target as HTMLElement).closest('input, textarea, select')) return
      const t = e.key.length === 1 ? e.key.toLowerCase() : e.key
      if (['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight', 'w', 'a', 's', 'd'].includes(t)) { teclas.current.add(t); e.preventDefault() }
      if (t === ' ') { e.preventDefault(); saltar() }
      if (t === 'e' || (t === 'Enter' && (e.target as HTMLElement).tagName !== 'BUTTON' && (e.target as HTMLElement).tagName !== 'A')) hablar()
    }
    const arriba = (e: KeyboardEvent) => teclas.current.delete(e.key.length === 1 ? e.key.toLowerCase() : e.key)
    window.addEventListener('keydown', abajo)
    window.addEventListener('keyup', arriba)
    return () => { window.removeEventListener('keydown', abajo); window.removeEventListener('keyup', arriba) }
  }, [encuentro]) // eslint-disable-line react-hooks/exhaustive-deps

  if (!lugar || !personaje) return <Navigate to="/estudiante" replace />

  const tocarSuelo = (e: EventoPuntero<HTMLDivElement>) => {
    if ((e.target as HTMLElement).closest('button, a')) return
    const r = escenario.current!.getBoundingClientRect()
    destino.current = {
      x: limitar(((e.clientX - r.left) / r.width) * 100, SUELO.xMin, SUELO.xMax),
      y: limitar(((e.clientY - r.top) / r.height) * 100, SUELO.yMin, SUELO.yMax),
    }
  }

  const ayudado = misiones.length > 0 && misiones.every((m) => m.miEstado === 'COMPLETADA')
  const completadas = misiones.filter((m) => m.miEstado === 'COMPLETADA').length
  const escalaRobot = escalaPorProfundidad(limitar(pos.y, SUELO.yMin, SUELO.yMax))
  const textoAccion = cercano?.tipo === 'mision' ? cercano.mision.titulo : cercano ? `Hablar con ${personaje.nombre}` : 'Acércate a alguien'

  return (
    <div className="relative min-h-dvh overflow-hidden">
      <img src={lugar.escena} alt="" aria-hidden className="fixed inset-0 size-full scale-110 object-cover opacity-60 blur-2xl" />
      <div className="relative mx-auto flex min-h-dvh max-w-[1200px] flex-col gap-4 lg:flex-row lg:items-center lg:gap-8 lg:p-6">
        {/* Escenario */}
        <div ref={escenario} onPointerDown={tocarSuelo}
          className="relative aspect-[3/4] w-full shrink-0 touch-none select-none overflow-hidden bg-noche sm:mx-auto sm:max-w-[560px] lg:mx-0 lg:h-[min(860px,calc(100dvh-48px))] lg:w-auto lg:max-w-none lg:rounded-[28px] lg:shadow-[0_30px_80px_-20px_rgb(0_0_0/0.7)]">
          <img src={lugar.escena} alt={`${lugar.nombre}: escena del mundo`} className="absolute inset-0 size-full object-cover object-bottom" draggable={false} />
          <div aria-hidden className="absolute inset-x-0 top-0 h-1/3 bg-gradient-to-b from-noche/80 to-transparent" />
          <div aria-hidden className="absolute inset-x-0 bottom-0 h-1/4 bg-gradient-to-t from-noche/70 to-transparent" />

          {/* Encabezado y HUD (W1) */}
          <div className="absolute inset-x-3 top-3 z-30 flex items-start gap-3 sm:inset-x-5 sm:top-5">
            <Link to="/estudiante" aria-label="Volver al mapa" className="grid size-11 shrink-0 place-items-center rounded-full bg-noche/70 text-xl backdrop-blur hover:bg-superficie-2">←</Link>
            <div className="min-w-0">
              <p className="ceja text-cian">{lugar.region}</p>
              <h1 className="truncate text-[22px] font-bold leading-tight drop-shadow sm:text-[26px]">{lugar.nombre}</h1>
              <div className="mt-2 flex flex-wrap gap-1.5 text-[12px] font-semibold">
                <span className="rounded-full bg-noche/70 px-2.5 py-1 backdrop-blur">🔊 {lugar.sonido}</span>
                {misiones.length > 0 && <span className="rounded-full bg-noche/70 px-2.5 py-1 backdrop-blur">🎯 Ayuda a {personaje.nombre} · {completadas}/{misiones.length}</span>}
              </div>
            </div>
          </div>

          {/* Banderas de misión */}
          {misiones.slice(0, BANDERAS.length).map((m, i) => {
            const b = BANDERAS[i]
            const cerca = cercano?.tipo === 'mision' && cercano.mision.id === m.id
            return (
              <button key={m.id} type="button" onClick={() => setEncuentro({ foco: m })} aria-label={`Misión: ${m.titulo}`}
                className="absolute z-10 -translate-x-1/2 -translate-y-full" style={{ left: `${b.x}%`, top: `${b.y}%`, transform: `translate(-50%,-100%) scale(${escalaPorProfundidad(b.y)})` }}>
                <span className={`flotando flex flex-col items-center ${cerca ? 'scale-110' : ''}`} style={{ animationDelay: `${i * 0.4}s` }}>
                  <span className={`grid size-11 place-items-center rounded-full border-2 text-xl backdrop-blur ${m.miEstado === 'COMPLETADA' ? 'border-verde bg-verde/30' : 'border-amarillo bg-noche/70'}`}
                    style={{ boxShadow: cerca ? '0 0 24px rgb(255 210 63 / 0.9)' : undefined }}>
                    {m.miEstado === 'COMPLETADA' ? '✅' : m.asignatura.icono}
                  </span>
                  <span aria-hidden className="h-4 w-0.5 bg-amarillo/80" />
                  <span aria-hidden className="h-1.5 w-5 rounded-[50%] bg-black/40" />
                </span>
              </button>
            )
          })}

          {/* Personaje del lugar */}
          <button type="button" onClick={() => setEncuentro({})} aria-label={`Hablar con ${personaje.nombre}, ${personaje.quien}`}
            className="absolute z-10" style={{ left: `${personaje.x}%`, top: `${personaje.y}%`, height: `${personaje.alto}%`, transform: 'translate(-50%,-100%)' }}>
            <span className="relative block h-full">
              <span className={`absolute -top-9 left-1/2 w-max -translate-x-1/2 rounded-full border border-borde bg-noche/85 px-2.5 py-1 text-[12px] font-semibold backdrop-blur ${cercano?.tipo === 'personaje' ? 'aparece' : ''}`}>
                {cercano?.tipo === 'personaje' ? '💬 ¡Hola!' : ayudado ? personaje.animo.ayudado : personaje.animo.pendiente}
              </span>
              <img src={personaje.imagen} alt="" draggable={false} className={`h-full object-contain drop-shadow-[0_10px_14px_rgb(0_0_0/0.5)] ${ayudado ? 'meciendo' : 'flotando'}`} />
            </span>
          </button>

          {/* El robot del estudiante */}
          <div aria-hidden className="pointer-events-none absolute" style={{
            zIndex: pos.y >= personaje.y ? 20 : 5, left: `${pos.x}%`, top: `${pos.y}%`, height: `${26 * escalaRobot}%`,
            transform: `translate(-50%,-100%) scaleX(${mirandoIzquierda ? -1 : 1})`,
          }}>
            <span key={salto} className={`block h-full ${salto ? 'saltando' : ''}`}>
              <RobotCuerpo className="h-full" animacion={caminando ? 'caminando' : 'respirando'} />
            </span>
          </div>
          <span className="absolute z-20 rounded-full bg-noche/80 px-2 py-0.5 text-[11px] font-semibold backdrop-blur" aria-hidden
            style={{ left: `${pos.x}%`, top: `${pos.y - 27 * escalaRobot}%`, transform: 'translate(-50%,-100%)' }}>
            {companero.nombre} · Nv {nivel}
          </span>

          {/* Cartel de llegada */}
          <div role="status" className="pointer-events-none absolute inset-x-0 top-[38%] z-30 flex justify-center">
            <div className="cartel-llegada w-[80%] max-w-xs rounded-[20px] border-2 border-cian bg-noche/85 px-4 py-3 text-center backdrop-blur">
              <p className="ceja text-cian">¡Llegaste!</p>
              <p className="font-titulo text-xl font-bold">{lugar.nombre}</p>
            </div>
          </div>

          {/* Controles (W1): joystick, saltar y hablar */}
          <div className="absolute inset-x-3 bottom-3 z-30 flex items-end justify-between sm:inset-x-5 sm:bottom-5">
            <Joystick alMover={(x, y) => { direccion.current = { x, y } }} />
            <div className="flex items-end gap-2">
              <button type="button" onClick={saltar} aria-label="Saltar (barra espaciadora)"
                className="grid size-14 place-items-center rounded-full border-2 border-white/25 bg-noche/60 text-2xl backdrop-blur active:scale-95">🦘</button>
              <button type="button" onClick={hablar} disabled={!cercano} aria-label={`Hablar (tecla E): ${textoAccion}`}
                className={`grid size-20 place-items-center rounded-full border-2 font-titulo text-[12px] font-semibold backdrop-blur transition active:scale-95 ${cercano ? 'border-amarillo bg-violeta shadow-brillo' : 'border-white/20 bg-noche/60 text-texto-2'}`}>
                <span className="text-2xl leading-none">💬</span>Hablar
              </button>
            </div>
          </div>
        </div>

        {/* Panel lateral: estado y ayuda */}
        <aside className="flex flex-col gap-4 px-4 pb-8 lg:w-[360px] lg:px-0 lg:pb-0">
          <HudRobi nivel={nivel} energia={energia} />
          <div className="rounded-[22px] border border-borde bg-noche/80 p-4 backdrop-blur" aria-live="polite">
            <p className="ceja text-amarillo">{cercano ? 'Puedes hablar' : 'Explora'}</p>
            <p className="mt-1 font-semibold">{cercano ? textoAccion : `Camina hasta ${personaje.nombre} o una bandera 🎯`}</p>
            <p className="mt-2 text-sm text-texto-2">Usa el joystick, las flechas o toca el suelo para caminar. Espacio para saltar y E para hablar.</p>
          </div>
          {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : (
            <div className="rounded-[22px] border border-borde bg-noche/80 p-4 backdrop-blur">
              <p className="ceja text-cian">Misiones de este lugar</p>
              {misiones.length === 0 ? <p className="mt-2 text-sm text-texto-2">Aún no hay misiones aquí. ¡Vuelve pronto!</p> : (
                <ul className="mt-2 flex flex-col gap-2">
                  {misiones.map((m) => (
                    <li key={m.id}>
                      <button type="button" onClick={() => setEncuentro({ foco: m })} className="flex w-full items-center justify-between gap-2 rounded-[14px] bg-superficie/80 px-3 py-2.5 text-left text-sm hover:bg-superficie-2">
                        <span className="min-w-0 truncate"><span aria-hidden>{m.asignatura.icono}</span> {m.titulo}</span>
                        <span className={`shrink-0 rounded-full px-2 py-0.5 text-[11px] font-semibold ${ESTADO_MISION[m.miEstado].clase}`}>{ESTADO_MISION[m.miEstado].texto}</span>
                      </button>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          )}
          <button type="button" onClick={() => navegar('/estudiante')} className="min-h-[52px] rounded-full border-2 border-violeta-claro font-titulo font-semibold text-violeta-claro hover:bg-superficie-2">
            🗺️ Volver al mapa
          </button>
        </aside>
      </div>
      {encuentro && <Encuentro lugar={lugar} misiones={misiones} foco={encuentro.foco} alCerrar={() => setEncuentro(null)} />}
    </div>
  )
}
