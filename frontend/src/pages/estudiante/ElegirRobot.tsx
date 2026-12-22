import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ApiError } from '../../api/cliente'
import { estudianteApi } from '../../api/servicios'
import type { Companero, Tratamiento } from '../../api/tipos'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Campo } from '../../components/ui'
import { useCompanero } from '../../robi/companero'
import { RobotCuerpo } from '../../robi/Robi'

const OPCIONES: { tipo: Companero; nombre: string; detalle: string; color: string }[] = [
  { tipo: 'ROBI', nombre: 'Robi', detalle: 'Robot chico', color: '#2EE6D6' },
  { tipo: 'RUBI', nombre: 'Rubí', detalle: 'Robot chica', color: '#FF7A93' },
]
const TRATOS: { valor: Tratamiento; texto: string }[] = [
  { valor: 'ELLA', texto: 'Ella' }, { valor: 'EL', texto: 'Él' }, { valor: 'NOMBRE', texto: 'Por su nombre' },
]

/** E29: elige a tu robot (Robi o Rubí), ponle nombre y di cómo le hablamos. Se guarda en el backend. */
export default function ElegirRobot() {
  const actual = useCompanero()
  const navegar = useNavigate()
  const notificar = useNotificar()
  const [tipo, setTipo] = useState<Companero>(actual.tipo)
  const [nombre, setNombre] = useState(actual.nombre === 'Robi' || actual.nombre === 'Rubí' ? '' : actual.nombre)
  const [trato, setTrato] = useState<Tratamiento>(actual.tratamiento)
  const [error, setError] = useState<string>()
  const [guardando, setGuardando] = useState(false)
  const [listo, setListo] = useState(false)
  const elegido = OPCIONES.find((o) => o.tipo === tipo)!

  const guardar = async () => {
    setGuardando(true)
    setError(undefined)
    try {
      await estudianteApi.elegirCompanero({ companero: tipo, nombre: nombre.trim(), tratamiento: trato })
      setListo(true)
      actual.recargar()
      window.setTimeout(() => navegar('/estudiante'), 1300)
    } catch (e) {
      if (e instanceof ApiError && e.errores.nombre) setError(e.errores.nombre)
      notificar('error', (e as Error).message)
      setGuardando(false)
    }
  }

  return (
    <div className="relative mx-auto max-w-3xl px-4 pb-10 pt-6 sm:px-6 lg:pt-10">
      <div aria-hidden className="pointer-events-none absolute left-1/2 top-24 size-[min(420px,90vw)] -translate-x-1/2 rounded-full bg-violeta/30 blur-3xl" />
      <div className="relative">
        <p className="ceja text-cian">Tu compañero</p>
        <h1 className="text-[30px] font-bold leading-tight">Elige a tu robot</h1>
        <p className="mt-1 text-texto-2">¿Con quién quieres aprender? Puedes cambiarlo cuando quieras.</p>

        <div role="radiogroup" aria-label="Robot" className="mt-6 grid grid-cols-2 gap-3 sm:gap-5">
          {OPCIONES.map((o) => {
            const activo = o.tipo === tipo
            return (
              <button key={o.tipo} type="button" role="radio" aria-checked={activo} onClick={() => setTipo(o.tipo)}
                className={`relative flex flex-col items-center rounded-[24px] border-2 p-3 pb-4 transition sm:p-5 ${activo ? 'bg-superficie-2' : 'border-borde bg-superficie hover:border-violeta-claro'}`}
                style={activo ? { borderColor: o.color, boxShadow: `0 0 36px -6px ${o.color}aa` } : undefined}>
                {activo && <span aria-hidden className="absolute right-3 top-3 grid size-8 place-items-center rounded-full font-bold text-oscuro" style={{ backgroundColor: o.color }}>✓</span>}
                <span className="grid h-44 w-full place-items-end overflow-hidden rounded-[18px] bg-[radial-gradient(circle_at_50%_35%,#3d3590,#0e0b2b_75%)] sm:h-64">
                  <RobotCuerpo tipo={o.tipo} className="mx-auto h-[92%]" animacion={activo ? (listo ? 'bailando' : 'respirando') : ''} />
                </span>
                <span className="mt-3 font-titulo text-xl font-bold" style={{ color: activo ? o.color : undefined }}>{o.nombre}</span>
                <span className="text-sm text-texto-2">{o.detalle}</span>
              </button>
            )
          })}
        </div>

        <div className="mt-6 grid gap-5 sm:grid-cols-2">
          <Campo etiqueta="Ponle un nombre (opcional)" placeholder={elegido.nombre} maxLength={20} value={nombre} error={error}
            ayuda={`Si lo dejas vacío se llamará ${elegido.nombre}.`} onChange={(e) => { setNombre(e.target.value); setError(undefined) }} />
          <fieldset>
            <legend className="ceja mb-2 text-texto-2">¿Cómo le hablamos?</legend>
            <div className="flex flex-wrap gap-2">
              {TRATOS.map((t) => (
                <label key={t.valor} className="cursor-pointer">
                  <input type="radio" name="trato" value={t.valor} checked={trato === t.valor} onChange={() => setTrato(t.valor)} className="peer sr-only" />
                  <span className="grid min-h-11 place-items-center rounded-full border-2 border-borde px-4 text-sm font-semibold text-texto-2 transition peer-checked:border-cian peer-checked:bg-cian/15 peer-checked:text-cian peer-focus-visible:outline peer-focus-visible:outline-cian">{t.texto}</span>
                </label>
              ))}
            </div>
          </fieldset>
        </div>
        <p className="mt-5 rounded-[16px] bg-superficie/80 p-4 text-sm text-texto-2">
          Robi y Rubí tienen las mismas habilidades. Todos los trajes, bailes y viajes son para los dos.
        </p>
        <Boton className="mt-6 w-full" cargando={guardando} onClick={guardar}>
          {listo ? `¡Hola, ${nombre.trim() || elegido.nombre}! 🎉` : `Aprender con ${nombre.trim() || elegido.nombre}`}
        </Boton>
      </div>
    </div>
  )
}
