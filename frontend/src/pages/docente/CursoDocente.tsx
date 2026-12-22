import { docenteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando } from '../../components/ui'
import { useCarga } from '../../utils/useCarga'
import { CodigosCurso, IndicadorMetodologia, PatronesCurso } from './comunDocente'

/** D5: resumen del curso (patrones de error, indicador de la metodología y códigos). */
export default function CursoDocente() {
  const { datos, error, cargando, recargar } = useCarga(docenteApi.panel, [])
  if (cargando && !datos) return <Cargando />
  if (error || !datos) return <ErrorCarga error={error!} reintentar={recargar} />
  return (
    <div className="flex flex-col gap-6">
      <div>
        <p className="ceja text-violeta">Curso</p>
        <h1 className="text-[32px] font-bold leading-tight">Resumen del curso</h1>
        <p className="mt-1 text-oscuro-2">{datos.estudiantes} estudiantes · {datos.explicaciones} explicaciones a Robi · avance promedio {Math.round(datos.avancePromedio)}%</p>
      </div>
      <div className="grid items-start gap-5 lg:grid-cols-2">
        <PatronesCurso datos={datos} />
        <div className="flex flex-col gap-5">
          <IndicadorMetodologia datos={datos} />
          <CodigosCurso datos={datos} />
        </div>
      </div>
    </div>
  )
}
