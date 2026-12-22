import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import type { Apunte } from '../../api/tipos'
import { Buscador } from '../../components/Buscador'
import { ErrorCarga } from '../../components/ErrorCarga'
import { FormApunte, TIPO_APUNTE } from '../../components/FormApunte'
import { Modal } from '../../components/Modal'
import { ModalConfirmar } from '../../components/ModalConfirmar'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Cargando, EstadoVacio, Paginacion } from '../../components/ui'
import { fechaCorta } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { AsignaturaTexto, Encabezado } from './comunDocente'

/** D8: cuadernos de los estudiantes. El docente puede crear un apunte a nombre de un estudiante. */
export default function Cuadernos() {
  const notificar = useNotificar()
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? ''
  const cursoId = params.get('curso') ?? ''
  const page = Number(params.get('page') ?? 0)
  const [editando, setEditando] = useState<Apunte | 'nuevo' | null>(null)
  const [aEliminar, setAEliminar] = useState<Apunte | null>(null)
  const [ocupado, setOcupado] = useState(false)
  const { datos, error, cargando, recargar } = useCarga(() => docenteApi.apuntes({ q, cursoId, page }), [q, cursoId, page])
  const { datos: cursos } = useCarga(docenteApi.cursos, [])
  const { datos: asignaturas } = useCarga(docenteApi.asignaturas, [])
  const { datos: estudiantes } = useCarga(() => docenteApi.estudiantes({ size: 100 }), [])

  const cambiar = (cambios: Record<string, string | number>) => {
    const n = new URLSearchParams(params)
    Object.entries(cambios).forEach(([k, v]) => (v ? n.set(k, String(v)) : n.delete(k)))
    setParams(n, { replace: true })
  }

  const eliminar = async () => {
    if (!aEliminar) return
    setOcupado(true)
    try {
      await docenteApi.eliminarApunte(aEliminar.id)
      notificar('exito', 'El apunte se movió a la Papelera.')
      recargar()
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setOcupado(false)
      setAEliminar(null)
    }
  }

  // Un estudiante puede estar en dos cursos del mismo docente: se muestra una sola vez.
  const unicos = [...new Map((estudiantes?.contenido ?? []).map((e) => [e.id, e])).values()]

  return (
    <div className="flex flex-col gap-6">
      <Encabezado ceja="Cuadernos" titulo="Lo que anotan tus estudiantes" texto="Lee sus ideas y dudas, o déjales un apunte.">
        <Boton onClick={() => setEditando('nuevo')}>+ Crear apunte</Boton>
      </Encabezado>
      <div role="search" className="flex flex-col gap-3 sm:flex-row">
        <Buscador key={cursoId} etiqueta="Buscar por título o estudiante" valor={q} alBuscar={(t) => cambiar({ q: t, page: 0 })} />
        <label>
          <span className="sr-only">Filtrar por curso</span>
          <select value={cursoId} onChange={(e) => cambiar({ curso: e.target.value, page: 0 })}
            className="h-[52px] w-full rounded-full border-2 border-docente-borde bg-white px-4 text-sm font-semibold text-oscuro-2 sm:w-auto">
            <option value="">Todos los cursos</option>
            {cursos?.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        </label>
      </div>

      {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? <EstadoVacio titulo="No hay apuntes con esos filtros">Cuando tus estudiantes escriban en su cuaderno, aparecerá aquí.</EstadoVacio> : (
          <>
            <ul className="grid gap-4 md:grid-cols-2">
              {datos.contenido.map((a) => (
                <li key={a.id} className="aparece flex flex-col gap-3 rounded-[20px] border border-docente-borde bg-white p-5 shadow-suave">
                  <div className="flex flex-wrap items-center gap-2 text-[13px] text-oscuro-2">
                    <span className={`rounded-full px-2.5 py-1 font-semibold ${TIPO_APUNTE[a.tipo].clase}`}>{TIPO_APUNTE[a.tipo].icono} {TIPO_APUNTE[a.tipo].texto}</span>
                    <AsignaturaTexto asignatura={a.asignatura} />
                  </div>
                  <div>
                    <h2 className="font-titulo text-lg font-semibold leading-tight">{a.titulo}</h2>
                    <p className="text-sm text-oscuro-2">{a.estudiante} · {fechaCorta(a.actualizadoEn)}{a.creadoPorDocente ? ' · creado por docente' : ''}</p>
                  </div>
                  <p className="line-clamp-4 whitespace-pre-line break-words text-[15px]">{a.contenido}</p>
                  <div className="mt-auto flex gap-2 text-sm">
                    <button onClick={() => setEditando(a)} className="min-h-11 flex-1 rounded-full bg-docente-fondo font-semibold text-violeta hover:bg-violeta-suave">Editar</button>
                    <button onClick={() => setAEliminar(a)} className="min-h-11 flex-1 rounded-full bg-coral-suave font-semibold text-[#C21F45] hover:brightness-95">Eliminar</button>
                  </div>
                </li>
              ))}
            </ul>
            <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={(p) => cambiar({ page: p })} />
          </>
        )
      )}

      <Modal abierto={!!editando && !!asignaturas} titulo={editando === 'nuevo' ? 'Crear apunte para un estudiante' : 'Editar apunte'} alCerrar={() => setEditando(null)}>
        <FormApunte apunte={editando === 'nuevo' ? null : editando} asignaturas={asignaturas ?? []}
          estudiantes={editando === 'nuevo' ? unicos : undefined} alCancelar={() => setEditando(null)}
          alGuardar={async (form, estudianteId) => {
            if (editando === 'nuevo') await docenteApi.crearApunte(estudianteId, form)
            else if (editando) await docenteApi.actualizarApunte(editando.id, form)
            notificar('exito', editando === 'nuevo' ? 'Apunte creado. Tu estudiante ya lo ve en su cuaderno.' : 'Apunte actualizado.')
            setEditando(null)
            recargar()
          }} />
      </Modal>
      <ModalConfirmar abierto={!!aEliminar} titulo={`¿Eliminar «${aEliminar?.titulo ?? ''}»?`} textoConfirmar="Sí, mover a la Papelera"
        cargando={ocupado} alConfirmar={eliminar} alCancelar={() => setAEliminar(null)}>
        <p>{aEliminar?.estudiante} dejará de verlo en su cuaderno. Podrás restaurarlo desde la Papelera.</p>
      </ModalConfirmar>
    </div>
  )
}
