import { Link } from 'react-router-dom'
import { estudianteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { BotonLink, Cargando } from '../../components/ui'
import { useCompanero } from '../../robi/companero'
import { RobiConChispa } from '../../robi/Robi'
import { useCarga } from '../../utils/useCarga'
import { BarraEnergia } from './comun'
import { progresoRobi } from './progreso'

/** Logros del estudiante: misiones completadas, nivel y energía de su robot. */
export default function Logros() {
  const { nombre } = useCompanero()
  const { datos, error, cargando, recargar } = useCarga(estudianteApi.misiones, [])
  if (cargando) return <Cargando />
  if (error || !datos) return <ErrorCarga error={error!} reintentar={recargar} />
  const misiones = datos.contenido
  const { completadas, nivel, energia } = progresoRobi(misiones)
  const logradas = misiones.filter((m) => m.miEstado === 'COMPLETADA')

  return (
    <div className="mx-auto grid max-w-6xl items-start gap-8 px-4 py-8 sm:px-6 lg:grid-cols-[360px_1fr] lg:px-10">
      <section className="flex flex-col items-center rounded-[28px] border border-borde bg-superficie p-6 text-center">
        <RobiConChispa className="size-56" />
        <p className="ceja mt-4 text-amarillo">{nombre} · Nivel {nivel}</p>
        <h1 className="mt-1 text-[28px] font-bold">Tus logros</h1>
        <p className="text-texto-2">{completadas} de {misiones.length} misiones completadas</p>
        <BarraEnergia valor={energia} className="mt-4 w-full text-left" />
        <BotonLink to="/estudiante/robot" variante="secundario" className="mt-5 w-full">🤖 Cambiar mi robot</BotonLink>
      </section>
      <section aria-labelledby="titulo-logros">
        <h2 id="titulo-logros" className="text-2xl font-bold">Medallas</h2>
        {logradas.length === 0 ? (
          <div className="mt-4 rounded-[24px] border border-dashed border-borde p-8 text-center">
            <p className="font-titulo text-lg font-semibold">Todavía no tienes medallas</p>
            <p className="mt-1 text-texto-2">Completa tu primera misión para desbloquear una.</p>
            <BotonLink to="/estudiante" className="mt-4">Ir al mundo</BotonLink>
          </div>
        ) : (
          <ul className="mt-4 grid gap-3 sm:grid-cols-2">
            {logradas.map((m) => (
              <li key={m.id}>
                <Link to={`/estudiante/misiones/${m.id}`} className="flex items-center gap-4 rounded-[20px] border border-borde bg-superficie p-4 hover:border-amarillo">
                  <span aria-hidden className="grid size-14 shrink-0 place-items-center rounded-full bg-gradient-to-br from-amarillo to-coral text-2xl">🏆</span>
                  <div className="min-w-0">
                    <p className="ceja" style={{ color: m.asignatura.color }}>{m.asignatura.icono} {m.asignatura.nombre}</p>
                    <p className="truncate font-semibold">{m.titulo}</p>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}
