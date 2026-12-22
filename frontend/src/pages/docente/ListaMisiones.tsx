import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import type { EstadoMision, MisionResumen } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { ModalConfirmar } from '../../components/ModalConfirmar'
import { useNotificar } from '../../components/Notificaciones'
import { BarraProgreso, BotonLink, Cargando, ChipEstado, EstadoVacio, Paginacion } from '../../components/ui'
import { fechaCorta } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { AsignaturaTexto } from './comunDocente'

const ORDENES = [
  { valor: 'actualizadoEn,desc', texto: 'Recientes' },
  { valor: 'titulo,asc', texto: 'Título (A–Z)' },
  { valor: 'creadoEn,desc', texto: 'Creadas recientemente' },
]
const FILTROS: { valor: EstadoMision | ''; texto: string }[] = [
  { valor: '', texto: 'Todas' }, { valor: 'PUBLICADA', texto: 'Publicadas' }, { valor: 'BORRADOR', texto: 'Borrador' }, { valor: 'ARCHIVADA', texto: 'Archivadas' },
]
const POR_PAGINA = 6

/** D2: listado con búsqueda, filtro por estado, orden y paginación (los filtros quedan en la URL). */
export default function ListaMisiones() {
  const notificar = useNotificar()
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? ''
  const estado = (params.get('estado') ?? '') as EstadoMision | ''
  const page = Number(params.get('page') ?? 0)
  const sort = params.get('sort') ?? ORDENES[0].valor
  const [texto, setTexto] = useState(q)
  const [aEliminar, setAEliminar] = useState<MisionResumen | null>(null)
  const [eliminando, setEliminando] = useState(false)

  const { datos, error, cargando, recargar } = useCarga(() => docenteApi.listar({ q, estado, page, sort, size: POR_PAGINA }), [q, estado, page, sort])
  const { datos: panel, recargar: recargarConteos } = useCarga(docenteApi.panel, [])
  const conteo = (e: EstadoMision | '') => panel ? (e ? panel.misionesPorEstado[e] : Object.values(panel.misionesPorEstado).reduce((a, b) => a + b, 0)) : null

  const cambiar = (cambios: Record<string, string | number>) => {
    const nuevos = new URLSearchParams(params)
    Object.entries(cambios).forEach(([k, v]) => (v === '' || v === 0 ? nuevos.delete(k) : nuevos.set(k, String(v))))
    setParams(nuevos, { replace: true })
  }

  // Búsqueda con espera de 300 ms para no consultar en cada tecla.
  useEffect(() => {
    const id = setTimeout(() => { if (texto !== q) cambiar({ q: texto, page: 0 }) }, 300)
    return () => clearTimeout(id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [texto])

  const confirmarEliminar = async () => {
    if (!aEliminar) return
    setEliminando(true)
    try {
      await docenteApi.eliminar(aEliminar.id)
      notificar('exito', `«${aEliminar.titulo}» se movió a la Papelera.`)
      setAEliminar(null)
      recargar()
      recargarConteos()
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setEliminando(false)
    }
  }

  const desde = datos ? datos.pagina * POR_PAGINA + 1 : 0
  const hasta = datos ? datos.pagina * POR_PAGINA + datos.contenido.length : 0

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="ceja text-violeta">Misiones</p>
          <h1 className="text-[32px] font-bold leading-tight">Todas tus misiones</h1>
        </div>
        <BotonLink to="/docente/misiones/nueva">+ Crear misión</BotonLink>
      </div>

      <div role="search" className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <label className="relative block lg:w-[340px]">
          <span className="sr-only">Buscar</span>
          <span aria-hidden className="pointer-events-none absolute left-4 top-1/2 -translate-y-1/2">🔍</span>
          <input type="search" placeholder="Buscar misión…" value={texto} onChange={(e) => setTexto(e.target.value)}
            className="h-[52px] w-full rounded-full border-2 border-docente-borde bg-white pl-11 pr-4 text-[15px] outline-none focus:border-violeta" />
        </label>
        <div className="flex flex-wrap items-center gap-2">
          {FILTROS.map((f) => {
            const activo = estado === f.valor
            const n = conteo(f.valor)
            return (
              <button key={f.texto} type="button" aria-pressed={activo} onClick={() => cambiar({ estado: f.valor, page: 0 })}
                className={`min-h-11 rounded-full px-4 text-sm font-semibold transition ${activo ? 'bg-violeta text-white shadow-brillo' : 'border border-docente-borde bg-white text-oscuro-2 hover:border-violeta'}`}>
                {f.texto}{n !== null && f.valor === '' ? ` (${n})` : ''}
              </button>
            )
          })}
          <label className="ml-auto lg:ml-2">
            <span className="sr-only">Ordenar por</span>
            <select value={sort} onChange={(e) => cambiar({ sort: e.target.value === ORDENES[0].valor ? '' : e.target.value, page: 0 })}
              className="min-h-11 rounded-full border border-docente-borde bg-white px-3 text-sm font-semibold text-oscuro-2">
              {ORDENES.map((o) => <option key={o.valor} value={o.valor}>{o.texto}</option>)}
            </select>
          </label>
        </div>
      </div>

      {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? (
          <EstadoVacio titulo="No hay misiones con esos filtros">
            Prueba con otra búsqueda o <Link className="font-semibold text-violeta underline" to="/docente/misiones/nueva">crea una misión nueva</Link>.
          </EstadoVacio>
        ) : (
          <>
            {/* Tabla en escritorio */}
            <div className="hidden overflow-hidden rounded-[20px] border border-docente-borde bg-white shadow-suave md:block">
              <table className="w-full text-left text-sm">
                <thead className="text-[12px] uppercase tracking-wider text-oscuro-2">
                  <tr className="border-b border-docente-borde">
                    <th scope="col" className="px-5 py-4 font-semibold">Título</th>
                    <th scope="col" className="hidden px-3 py-4 font-semibold lg:table-cell">Asignatura</th>
                    <th scope="col" className="px-3 py-4 font-semibold">Curso</th>
                    <th scope="col" className="px-3 py-4 font-semibold">Estado</th>
                    <th scope="col" className="px-3 py-4 font-semibold">Avance</th>
                    <th scope="col" className="hidden px-3 py-4 font-semibold xl:table-cell">Actualizada</th>
                    <th scope="col" className="px-5 py-4 text-right font-semibold">Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {datos.contenido.map((m) => (
                    <tr key={m.id} className="border-t border-docente-borde first:border-t-0 hover:bg-docente-fondo/60">
                      <td className="px-5 py-4">
                        <Link to={`/docente/misiones/${m.id}`} className="font-semibold text-oscuro hover:text-violeta">{m.titulo}</Link>
                        <p className="text-xs text-oscuro-2 lg:hidden">{m.asignatura.nombre}</p>
                      </td>
                      <td className="hidden px-3 py-4 text-oscuro-2 lg:table-cell"><AsignaturaTexto asignatura={m.asignatura} /></td>
                      <td className="whitespace-nowrap px-3 py-4">{m.curso}</td>
                      <td className="px-3 py-4"><ChipEstado estado={m.estado} /></td>
                      <td className="px-3 py-4">
                        <div className="flex items-center gap-2">
                          <BarraProgreso valor={m.avance} etiqueta={`Avance de ${m.titulo}`} className="w-16" />
                          <span className="text-[13px] font-semibold text-oscuro-2">{Math.round(m.avance)}%</span>
                        </div>
                      </td>
                      <td className="hidden px-3 py-4 text-oscuro-2 xl:table-cell">{fechaCorta(m.actualizadoEn)}</td>
                      <td className="whitespace-nowrap px-5 py-4 text-right">
                        <Link to={`/docente/misiones/${m.id}/editar`} className="rounded-full px-2 py-2 font-semibold text-violeta hover:underline">Editar</Link>
                        <span aria-hidden className="text-docente-borde">·</span>
                        <button onClick={() => setAEliminar(m)} className="rounded-full px-2 py-2 font-semibold text-[#C21F45] hover:underline">Eliminar</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {/* Tarjetas en móvil */}
            <ul className="flex flex-col gap-3 md:hidden">
              {datos.contenido.map((m) => (
                <li key={m.id} className="rounded-[20px] border border-docente-borde bg-white p-4 shadow-suave">
                  <div className="flex items-start justify-between gap-3">
                    <Link to={`/docente/misiones/${m.id}`} className="font-titulo text-lg font-semibold leading-tight">{m.titulo}</Link>
                    <ChipEstado estado={m.estado} />
                  </div>
                  <p className="mt-1 flex flex-wrap gap-x-2 text-sm text-oscuro-2"><AsignaturaTexto asignatura={m.asignatura} /> · {m.curso}</p>
                  <div className="mt-3 flex items-center gap-2">
                    <BarraProgreso valor={m.avance} etiqueta={`Avance de ${m.titulo}`} className="flex-1" />
                    <span className="text-[13px] font-semibold text-oscuro-2">{Math.round(m.avance)}%</span>
                  </div>
                  <div className="mt-3 grid grid-cols-3 gap-2 text-sm">
                    <Link to={`/docente/misiones/${m.id}`} className="grid min-h-11 place-items-center rounded-full bg-docente-fondo font-semibold text-violeta">Ver</Link>
                    <Link to={`/docente/misiones/${m.id}/editar`} className="grid min-h-11 place-items-center rounded-full bg-docente-fondo font-semibold text-violeta">Editar</Link>
                    <button onClick={() => setAEliminar(m)} className="min-h-11 rounded-full bg-coral-suave font-semibold text-[#C21F45]">Eliminar</button>
                  </div>
                </li>
              ))}
            </ul>
            <div className="flex flex-col items-center justify-between gap-3 sm:flex-row">
              <p className="text-sm text-oscuro-2" aria-live="polite">Mostrando {desde}–{hasta} de {datos.totalElementos} misiones{q && ` para «${q}»`}</p>
              <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={(p) => cambiar({ page: p })} />
            </div>
          </>
        )
      )}

      <ModalConfirmar abierto={!!aEliminar} titulo={`¿Eliminar «${aEliminar?.titulo ?? ''}»?`} textoConfirmar="Sí, mover a la Papelera"
        cargando={eliminando} alConfirmar={confirmarEliminar} alCancelar={() => setAEliminar(null)}>
        <p>Tus estudiantes ya no podrán verla. Podrás restaurarla desde la Papelera cuando quieras.</p>
      </ModalConfirmar>
    </div>
  )
}
