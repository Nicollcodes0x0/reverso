import { Link } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { BarraProgreso, BotonLink, Cargando, ChipEstado } from '../../components/ui'
import { primerNombre } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { AsignaturaTexto, CodigosCurso, IndicadorMetodologia, PatronesCurso } from './comunDocente'

/** D1: panel del docente como en el Figma (indicadores, misiones recientes y patrones de error). */
export default function PanelDocente() {
  const { datos, error, cargando, recargar } = useCarga(
    () => Promise.all([docenteApi.panel(), docenteApi.listar({ size: 3 })]), [])

  if (cargando && !datos) return <Cargando />
  if (error || !datos) return <ErrorCarga error={error!} reintentar={recargar} />
  const [panel, recientes] = datos

  const tiles = [
    { texto: 'Misiones activas', valor: panel.misionesPorEstado.PUBLICADA, fondo: 'bg-violeta-suave', color: 'text-violeta' },
    { texto: 'Estudiantes', valor: panel.estudiantes, fondo: 'bg-cian-suave', color: 'text-[#0B6B63]' },
    { texto: 'Avance promedio', valor: `${Math.round(panel.avancePromedio)}%`, fondo: 'bg-coral-suave', color: 'text-[#C21F45]' },
    { texto: 'Explicaciones a Robi', valor: panel.explicaciones, fondo: 'bg-violeta-suave', color: 'text-violeta' },
  ]

  return (
    <div className="flex flex-col gap-7">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="ceja text-violeta">Hola, profe {primerNombre(panel.nombre)}</p>
          <h1 className="text-[32px] font-bold leading-tight">Así va tu curso esta semana</h1>
        </div>
        <BotonLink to="/docente/misiones/nueva">+ Crear misión</BotonLink>
      </div>

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        {tiles.map((t) => (
          <div key={t.texto} className={`rounded-[20px] p-5 ${t.fondo}`}>
            <p className={`font-titulo text-[34px] font-bold leading-none ${t.color}`}>{t.valor}</p>
            <p className="mt-2 text-sm font-medium text-oscuro-2">{t.texto}</p>
          </div>
        ))}
      </div>

      <section className="flex flex-col gap-4">
        <div className="flex items-center justify-between">
          <h2 className="text-xl font-semibold">Misiones recientes</h2>
          <Link to="/docente/misiones" className="text-sm font-semibold text-violeta">Ver todas →</Link>
        </div>
        <div className="grid gap-4 md:grid-cols-3">
          {recientes.contenido.map((m) => (
            <Link key={m.id} to={`/docente/misiones/${m.id}`} className="group rounded-[20px] border border-docente-borde bg-white p-5 shadow-suave transition hover:-translate-y-0.5 hover:border-violeta">
              <div className="flex items-center justify-between gap-2 text-[13px] text-oscuro-2">
                <AsignaturaTexto asignatura={m.asignatura} />
                <ChipEstado estado={m.estado} />
              </div>
              <h3 className="mt-3 font-titulo text-lg font-semibold leading-tight group-hover:text-violeta">{m.titulo}</h3>
              <p className="mt-1 text-sm text-oscuro-2">{m.curso} · {m.completaron} de {m.estudiantes} completaron</p>
              <BarraProgreso valor={m.avance} etiqueta={`Avance de ${m.titulo}`} className="mt-4" />
              <p className="mt-1.5 text-right text-[13px] font-semibold text-violeta">{Math.round(m.avance)}%</p>
            </Link>
          ))}
        </div>
      </section>

      <div className="grid items-start gap-5 lg:grid-cols-2">
        <PatronesCurso datos={panel} />
        <div className="flex flex-col gap-5">
          <IndicadorMetodologia datos={panel} />
          <CodigosCurso datos={panel} />
        </div>
      </div>
    </div>
  )
}
