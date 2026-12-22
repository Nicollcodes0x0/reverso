import { useState } from 'react'
import { docenteApi } from '../../api/servicios'
import type { AccionCambio, TipoRecursoAuditado } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio, Paginacion, Tarjeta } from '../../components/ui'
import { formatearFecha } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { Encabezado, Pestanas } from './comunDocente'

const ACCION: Record<AccionCambio, { texto: string; icono: string; fondo: string }> = {
  CREAR: { texto: 'creó', icono: '＋', fondo: 'bg-cian-suave text-[#0B6B63]' },
  EDITAR: { texto: 'editó', icono: '✎', fondo: 'bg-violeta-suave text-violeta' },
  ELIMINAR: { texto: 'eliminó', icono: '✕', fondo: 'bg-coral-suave text-[#C21F45]' },
  RESTAURAR: { texto: 'restauró', icono: '↺', fondo: 'bg-cian-suave text-[#0B6B63]' },
  PUBLICAR: { texto: 'publicó', icono: '▲', fondo: 'bg-cian-suave text-[#0B6B63]' },
  ARCHIVAR: { texto: 'archivó', icono: '▽', fondo: 'bg-coral-suave text-[#C21F45]' },
  VOLVER_A_BORRADOR: { texto: 'volvió a borrador', icono: '←', fondo: 'bg-violeta-suave text-violeta' },
}
const RECURSO: Record<TipoRecursoAuditado, string> = { MISION: 'la misión', CURSO: 'el curso', APUNTE: 'el apunte' }
const FILTROS = [{ valor: '', texto: 'Todo' }, { valor: 'MISION', texto: 'Misiones' }, { valor: 'CURSO', texto: 'Cursos' }, { valor: 'APUNTE', texto: 'Apuntes' }] as const

/** D9: historial de cambios. Muestra quién hizo cada cambio, qué cambió y cuándo. */
export default function Historial() {
  const [tipo, setTipo] = useState<TipoRecursoAuditado | ''>('')
  const [pagina, setPagina] = useState(0)
  const { datos, error, cargando, recargar } = useCarga(() => docenteApi.historial(tipo, pagina), [tipo, pagina])
  return (
    <div className="flex flex-col gap-6">
      <Encabezado ceja="Historial" titulo="Historial de cambios" texto="Quién cambió qué y cuándo, en tus misiones, cursos y cuadernos." />
      <Pestanas opciones={FILTROS} valor={tipo} alCambiar={(t) => { setTipo(t); setPagina(0) }} etiqueta="Filtrar historial" />
      {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? <EstadoVacio titulo="Aún no hay cambios registrados" /> : (
          <>
            <Tarjeta>
              <ol className="flex flex-col">
                {datos.contenido.map((r) => (
                  <li key={r.id} className="flex gap-3 border-t border-docente-borde py-4 first:border-t-0 first:pt-0 last:pb-0 sm:gap-4">
                    <span aria-hidden className={`grid size-10 shrink-0 place-items-center rounded-full font-bold ${ACCION[r.accion].fondo}`}>{ACCION[r.accion].icono}</span>
                    <div className="min-w-0">
                      <p className="break-words"><strong>{r.usuario}</strong> {ACCION[r.accion].texto} {RECURSO[r.tipoRecurso]} <strong>«{r.nombreRecurso}»</strong></p>
                      {r.detalle && <p className="mt-1 whitespace-pre-line break-words rounded-[12px] bg-docente-fondo px-3 py-2 text-sm text-oscuro-2">{r.detalle}</p>}
                      <p className="mt-1 text-[13px] text-oscuro-2">{formatearFecha(r.fecha)}</p>
                    </div>
                  </li>
                ))}
              </ol>
            </Tarjeta>
            <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />
          </>
        )
      )}
    </div>
  )
}
