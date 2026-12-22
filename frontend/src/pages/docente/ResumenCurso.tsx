import { docenteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio, Tarjeta } from '../../components/ui'
import { ETIQUETA_PATRON } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'

const ESTADO = { EN_PROGRESO: 'Enseñando', CORRECTA: 'Robi aprendió', COMPLETADA: 'Completada' }

function Dato({ etiqueta, valor }: { etiqueta: string; valor: string | number }) {
  return (
    <div className="rounded-[20px] bg-violeta-suave p-5">
      <p className="font-titulo text-[28px] font-bold leading-none text-violeta">{valor}</p>
      <p className="mt-2 text-sm font-medium text-oscuro-2">{etiqueta}</p>
    </div>
  )
}

/** D5: indicadores de la metodología y evidencia por estudiante (sin ranking). */
export function ResumenCurso({ misionId }: { misionId: number }) {
  const { datos: r, error, cargando, recargar } = useCarga(() => docenteApi.resumen(misionId), [misionId])
  if (cargando) return <Cargando />
  if (error || !r) return <ErrorCarga error={error!} reintentar={recargar} />
  if (r.iniciaron === 0) return <EstadoVacio titulo="Aún no hay estudiantes en esta misión">Cuando la publiques y tus estudiantes la empiecen, aquí verás su avance y sus errores más frecuentes.</EstadoVacio>

  const maxPatron = Math.max(1, ...r.patrones.map((p) => p.estudiantes))
  return (
    <div className="flex flex-col gap-5">
      <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <Dato etiqueta="Iniciaron" valor={`${r.iniciaron} de ${r.estudiantesDelCurso}`} />
        <Dato etiqueta="Completaron" valor={`${r.tasaCompletitud} %`} />
        <Dato etiqueta="Versiones promedio" valor={r.promedioVersiones} />
        <Dato etiqueta="Ganancia" valor={`${r.ganancia > 0 ? '+' : ''}${r.ganancia} pts.`} />
      </div>
      <div className="grid gap-5 lg:grid-cols-2">
        <Tarjeta>
          <h2 className="text-xl font-semibold">Antes y después de enseñar</h2>
          <p className="text-sm text-oscuro-2">Porcentaje de acierto en el caso inicial y en el caso de transferencia.</p>
          <div className="mt-4 flex items-end gap-6">
            {[['Inicial', r.aciertoInicial, 'bg-coral'], ['Transferencia', r.aciertoTransferencia, 'bg-verde']].map(([t, v, c]) => (
              <div key={t as string} className="flex flex-1 flex-col items-center gap-2">
                <span className="font-titulo text-xl font-bold">{v} %</span>
                <div className="flex h-32 w-full max-w-24 items-end rounded-[12px] bg-docente-fondo">
                  <div className={`w-full rounded-[12px] ${c}`} style={{ height: `${Math.max(2, v as number)}%` }} />
                </div>
                <span className="text-sm text-oscuro-2">{t}</span>
              </div>
            ))}
          </div>
        </Tarjeta>
        <Tarjeta>
          <h2 className="text-xl font-semibold">Errores más frecuentes</h2>
          <p className="text-sm text-oscuro-2">Estudiantes que cayeron al menos una vez en cada patrón.</p>
          {r.patrones.length === 0 ? <p className="mt-4 text-sm">Nadie ha caído en un patrón de error.</p> : (
            <ul className="mt-4 flex flex-col gap-3">
              {r.patrones.map((p) => (
                <li key={p.tipo}>
                  <div className="mb-1 flex justify-between gap-2 text-sm"><span>{p.descripcion}</span><strong>{p.estudiantes}</strong></div>
                  <div className="h-3 rounded-full bg-docente-fondo"><div className="h-full rounded-full bg-violeta" style={{ width: `${(p.estudiantes / maxPatron) * 100}%` }} /></div>
                </li>
              ))}
            </ul>
          )}
        </Tarjeta>
      </div>
      <Tarjeta>
        <h2 className="text-xl font-semibold">Evidencia por estudiante</h2>
        <p className="text-sm text-oscuro-2">Orden alfabético. Solo tú ves esta información.</p>
        <div className="mt-4 overflow-x-auto">
          <table className="w-full min-w-[640px] text-left text-sm">
            <thead className="text-oscuro-2">
              <tr>
                <th scope="col" className="py-2 pr-3 font-medium">Estudiante</th>
                <th scope="col" className="py-2 pr-3 font-medium">Estado</th>
                <th scope="col" className="py-2 pr-3 font-medium">Versiones</th>
                <th scope="col" className="py-2 pr-3 font-medium">Inicial</th>
                <th scope="col" className="py-2 pr-3 font-medium">Final</th>
                <th scope="col" className="py-2 font-medium">Último error</th>
              </tr>
            </thead>
            <tbody>
              {r.estudiantes.map((e, i) => (
                <tr key={`${e.nombre}-${i}`} className="border-t border-docente-borde align-top">
                  <td className="py-3 pr-3">
                    <p className="font-semibold">{e.nombre}</p>
                    <details className="text-oscuro-2">
                      <summary className="cursor-pointer text-xs text-violeta">Ver explicaciones</summary>
                      <p className="mt-1 text-xs"><strong>Al inicio:</strong> {e.explicacionInicial}</p>
                      {e.reflexion && <p className="mt-1 text-xs"><strong>Reflexión:</strong> {e.reflexion}</p>}
                    </details>
                  </td>
                  <td className="py-3 pr-3">{ESTADO[e.estado]}</td>
                  <td className="py-3 pr-3">{e.versiones}</td>
                  <td className="py-3 pr-3">{e.inicialCorrecta ? '✓ Correcta' : '✗ Incorrecta'}</td>
                  <td className="py-3 pr-3">{e.transferenciaCorrecta == null ? '—' : e.transferenciaCorrecta ? '✓ Correcta' : '✗ Incorrecta'}</td>
                  <td className="py-3">{e.ultimoPatron ? ETIQUETA_PATRON[e.ultimoPatron] : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Tarjeta>
    </div>
  )
}
