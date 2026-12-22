import { useState } from 'react'
import { docenteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio, Paginacion, Tarjeta } from '../../components/ui'
import { ETIQUETA_PATRON, SIMBOLO, formatearFecha, formatearNumero } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'

const ESTADO = { CORRECTO: '✓', FUERA_DE_ORDEN: '↕ fuera de orden', DISTRACTOR: '✕ no corresponde', FALTA: '? faltó' }

/** Lo que hizo Robi en cada prueba, paso a paso (documentos guardados en MongoDB). */
export function TrazasMision({ misionId }: { misionId: number }) {
  const [pagina, setPagina] = useState(0)
  const { datos, error, recargar } = useCarga(() => docenteApi.trazas(misionId, pagina), [misionId, pagina])
  if (error) return <ErrorCarga error={error} reintentar={recargar} />
  if (!datos) return <Cargando />
  if (datos.contenido.length === 0) return <EstadoVacio titulo="Todavía nadie prueba sus pasos con Robi" />
  return (
    <div className="flex flex-col gap-4">
      <ul className="flex flex-col gap-3">
        {datos.contenido.map((t) => (
          <li key={t.id}>
            <Tarjeta className="flex flex-col gap-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p><strong>{t.estudiante}</strong> <span className="text-sm text-oscuro-2">· versión {t.version} · {formatearFecha(t.fecha)}</span></p>
                <span className={`rounded-full px-3 py-1 text-[13px] font-semibold ${t.correcta ? 'bg-cian-suave text-[#0B6B63]' : 'bg-coral-suave text-[#9E1736]'}`}>{t.correcta ? 'Robi lo logró' : t.patron ? ETIQUETA_PATRON[t.patron] : 'Se confundió'}</span>
              </div>
              <ol className="flex flex-wrap gap-2 text-sm">
                {t.casos[0]?.pasos?.map((p) => (
                  <li key={p.orden} className="rounded-[12px] bg-docente-fondo px-3 py-2 font-mono">{formatearNumero(p.valorA)} {SIMBOLO[p.operacion]} {formatearNumero(p.valorB)} = {formatearNumero(p.resultado)}</li>
                ))}
                {t.casos[0]?.tarjetas?.map((x, i) => (
                  <li key={i} className="rounded-[12px] bg-docente-fondo px-3 py-2">{x.texto} <span className="font-semibold text-violeta">{ESTADO[x.estado]}</span></li>
                ))}
              </ol>
            </Tarjeta>
          </li>
        ))}
      </ul>
      <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />
    </div>
  )
}
