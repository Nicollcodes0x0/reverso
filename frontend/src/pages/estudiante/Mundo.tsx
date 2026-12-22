import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { estudianteApi } from '../../api/servicios'
import type { MisionDisponible } from '../../api/tipos'
import mapa from '../../assets/arte/mundo-islas.webp'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio } from '../../components/ui'
import { LUGARES, guardarLugar, lugarDe, lugarGuardado, type ClaveLugar, type Lugar } from '../../mundo/lugares'
import { useCompanero } from '../../robi/companero'
import { RobotCuerpo } from '../../robi/Robi'
import { useCarga } from '../../utils/useCarga'
import { ESTADO_MISION, HudRobi } from './comun'
import { progresoRobi } from './progreso'

const DURACION_VIAJE = 1600

/** Pin de un lugar del mapa: el personaje que vive ahí, su nombre y cuántas misiones tiene. */
function PinLugar({ lugar, misiones, actual, alViajar }: { lugar: Lugar; misiones: MisionDisponible[]; actual: boolean; alViajar: () => void }) {
  const pendientes = misiones.filter((m) => m.miEstado !== 'COMPLETADA').length
  const izquierda = lugar.mapa.x > 60
  return (
    <button type="button" onClick={alViajar} aria-label={`Viajar a ${lugar.nombre}: ${lugar.personaje.nombre}, ${pendientes === 1 ? "1 misión pendiente" : `${pendientes} misiones pendientes`}`}
      style={{ left: `${lugar.mapa.x}%`, top: `${lugar.mapa.y}%` }}
      className={`group absolute z-10 flex -translate-x-1/2 -translate-y-1/2 items-center gap-2 ${izquierda ? 'flex-row-reverse' : ''}`}>
      <span className="flotando relative block" style={{ animationDelay: `${(lugar.mapa.x % 7) * 0.3}s` }}>
        <span className="grid size-12 place-items-center overflow-hidden rounded-full border-[3px] bg-noche transition group-hover:scale-110 sm:size-14"
          style={{ borderColor: lugar.personaje.color, boxShadow: `0 0 22px ${lugar.personaje.color}88` }}>
          <img src={lugar.personaje.imagen} alt="" className="mt-2 h-[115%] object-contain" />
        </span>
        {pendientes > 0 && <span className="absolute -right-1 -top-1 grid size-5 place-items-center rounded-full bg-amarillo font-titulo text-[11px] font-bold text-oscuro">{pendientes}</span>}
        {pendientes === 0 && misiones.length > 0 && <span className="absolute -right-1 -top-1 grid size-5 place-items-center rounded-full bg-verde text-[11px] text-oscuro">✓</span>}
      </span>
      <span className={`hidden whitespace-nowrap rounded-full border bg-noche/85 px-3 py-1.5 text-[13px] font-semibold backdrop-blur sm:block ${actual ? 'border-cian text-cian' : 'border-borde'}`}>
        {lugar.nombre}
      </span>
    </button>
  )
}

/**
 * E4: el mapa de islas de Chile. El robot del estudiante camina por el sendero de luz hasta el lugar
 * elegido; al llegar aparece el cartel del lugar y la cámara entra a la escena (W1–W4).
 */
export default function Mundo() {
  const navegar = useNavigate()
  const companero = useCompanero()
  const { datos, error, cargando, recargar } = useCarga(estudianteApi.misiones, [])
  const misiones = datos?.contenido ?? []
  const { nivel, energia } = progresoRobi(misiones)
  const [enLugar, setEnLugar] = useState<ClaveLugar>(lugarGuardado)
  const [viaje, setViaje] = useState<{ a: ClaveLugar; mirandoIzquierda: boolean } | null>(null)
  const [llegada, setLlegada] = useState<Lugar | null>(null)
  const [entrando, setEntrando] = useState(false)
  const temporizadores = useRef<number[]>([])
  useEffect(() => () => temporizadores.current.forEach(clearTimeout), [])

  const posicion = LUGARES.find((l) => l.clave === (viaje?.a ?? enLugar))!
  const porLugar = (l: Lugar) => misiones.filter((m) => lugarDe(m).clave === l.clave)

  const entrar = (lugar: Lugar) => {
    setEntrando(true)
    temporizadores.current.push(window.setTimeout(() => navegar(`/estudiante/lugar/${lugar.clave}`), 650))
  }

  const viajar = (destino: Lugar) => {
    if (viaje || entrando) return
    if (destino.clave === enLugar) { entrar(destino); return }
    const desde = LUGARES.find((l) => l.clave === enLugar)!
    setViaje({ a: destino.clave, mirandoIzquierda: destino.mapa.x < desde.mapa.x })
    temporizadores.current.push(window.setTimeout(() => {
      setEnLugar(destino.clave)
      guardarLugar(destino.clave)
      setViaje(null)
      setLlegada(destino)
      temporizadores.current.push(window.setTimeout(() => entrar(destino), 1500))
    }, DURACION_VIAJE))
  }

  return (
    <div className="lg:grid lg:h-dvh lg:grid-cols-[1fr_400px]">
      <section aria-label="Mapa del mundo" className="relative overflow-hidden pt-24 sm:pt-28 lg:h-dvh lg:pt-0">
        {/* Fondo: el mismo mapa difuminado para llenar la pantalla. */}
        <img src={mapa} alt="" aria-hidden className="absolute inset-0 size-full scale-110 object-cover opacity-50 blur-2xl" />
        <div className={`relative mx-auto aspect-[680/800] w-full max-w-[560px] lg:h-full lg:w-auto lg:max-w-none ${entrando ? 'entrando-lugar' : ''}`}
          style={entrando ? { transformOrigin: `${posicion.mapa.x}% ${posicion.mapa.y}%` } : undefined}>
          <img src={mapa} alt="Mapa de islas de Chile: Valparaíso, la Feria, la Araucanía y la Patagonia unidas por un sendero de luz"
            className="absolute inset-0 size-full object-cover" />
          {LUGARES.map((l) => (
            <PinLugar key={l.clave} lugar={l} misiones={porLugar(l)} actual={l.clave === enLugar} alViajar={() => viajar(l)} />
          ))}
          {/* El robot del estudiante camina entre lugares. */}
          <div aria-hidden className="pointer-events-none absolute z-20 h-[13%] -translate-x-1/2 -translate-y-[85%]"
            style={{
              left: `${posicion.mapa.x + (posicion.mapa.x > 60 ? -7 : 7)}%`, top: `${posicion.mapa.y + 3}%`,
              transition: `left ${DURACION_VIAJE}ms ease-in-out, top ${DURACION_VIAJE}ms ease-in-out`,
            }}>
            <div className="h-full" style={{ transform: viaje?.mirandoIzquierda ? 'scaleX(-1)' : undefined }}>
              <RobotCuerpo className="h-full" animacion={viaje ? 'caminando' : 'respirando'} />
            </div>
          </div>
          {llegada && (
            <div key={llegada.clave} role="status" className="cartel-llegada absolute left-1/2 top-[42%] z-30 w-[86%] max-w-sm rounded-[22px] border-2 border-cian bg-noche/90 px-5 py-4 text-center shadow-[0_0_40px_rgb(46_230_214/0.45)] backdrop-blur">
              <p className="ceja text-cian">¡Llegaste!</p>
              <p className="font-titulo text-2xl font-bold">{llegada.nombre}</p>
              <p className="text-sm text-texto-2">{llegada.personaje.nombre} te está esperando…</p>
            </div>
          )}
        </div>
        <HudRobi nivel={nivel} energia={energia} className="absolute left-3 right-3 top-3 z-30 sm:right-auto sm:w-[346px] lg:hidden" />
        <p className="absolute bottom-3 left-1/2 z-30 w-max max-w-[92%] -translate-x-1/2 rounded-full bg-noche/80 px-4 py-2 text-center text-[13px] text-texto-2 backdrop-blur">
          Toca un lugar y {companero.nombre} caminará hasta allá
        </p>
      </section>

      <aside aria-labelledby="titulo-panel" className="relative z-10 flex flex-col gap-3 px-4 pb-8 pt-5 lg:overflow-y-auto lg:border-l lg:border-borde/60 lg:bg-noche lg:px-6 lg:py-8">
        <div className="mb-2 hidden lg:block"><HudRobi nivel={nivel} energia={energia} /></div>
        <div>
          <h1 id="titulo-panel" className="text-[26px] font-bold lg:text-[28px]">Lugares del mundo</h1>
          <p className="mt-1 text-texto-2">Cada personaje necesita que le enseñes algo.</p>
        </div>
        {cargando ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : misiones.length === 0 ? (
          <EstadoVacio titulo="Aún no hay misiones">Tu profesor o profesora todavía no ha publicado misiones para tu curso.</EstadoVacio>
        ) : (
          <ul className="flex flex-col gap-3">
            {LUGARES.filter((l) => porLugar(l).length > 0).map((l) => (
              <li key={l.clave} className="rounded-[20px] border border-borde bg-superficie/80 p-4">
                <button type="button" onClick={() => viajar(l)} className="flex w-full items-center gap-3 text-left">
                  <span className="grid size-12 shrink-0 place-items-center overflow-hidden rounded-full border-2 bg-noche" style={{ borderColor: l.personaje.color }}>
                    <img src={l.personaje.imagen} alt="" className="mt-2 h-[115%] object-contain" />
                  </span>
                  <span className="min-w-0 flex-1">
                    <span className="ceja block text-cian">{l.region}</span>
                    <span className="block truncate font-titulo text-lg font-semibold">{l.nombre}</span>
                  </span>
                  <span aria-hidden className="text-xl">→</span>
                </button>
                <ul className="mt-3 flex flex-col gap-2">
                  {porLugar(l).map((m) => (
                    <li key={m.id}>
                      <Link to={`/estudiante/misiones/${m.id}`} className="flex items-center justify-between gap-2 rounded-[14px] bg-noche/60 px-3 py-2.5 text-sm hover:bg-superficie-2">
                        <span className="min-w-0 truncate"><span aria-hidden>{m.asignatura.icono}</span> {m.titulo}</span>
                        <span className={`shrink-0 rounded-full px-2 py-0.5 text-[11px] font-semibold ${ESTADO_MISION[m.miEstado].clase}`}>{ESTADO_MISION[m.miEstado].texto}</span>
                      </Link>
                    </li>
                  ))}
                </ul>
              </li>
            ))}
          </ul>
        )}
      </aside>
    </div>
  )
}
