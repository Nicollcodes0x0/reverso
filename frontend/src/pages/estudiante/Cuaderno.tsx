import { useState } from 'react'
import { estudianteApi } from '../../api/servicios'
import type { Apunte, TipoApunte } from '../../api/tipos'
import { Buscador } from '../../components/Buscador'
import { ErrorCarga } from '../../components/ErrorCarga'
import { FormApunte, TIPO_APUNTE } from '../../components/FormApunte'
import { Modal } from '../../components/Modal'
import { ModalConfirmar } from '../../components/ModalConfirmar'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Cargando, EstadoVacio, Paginacion } from '../../components/ui'
import { useCompanero } from '../../robi/companero'
import { GloboRobi, RobotCuerpo } from '../../robi/Robi'
import { fechaCorta } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'

const FILTROS: { valor: TipoApunte | ''; texto: string }[] = [
  { valor: '', texto: 'Todos' },
  ...(Object.entries(TIPO_APUNTE) as [TipoApunte, { texto: string; icono: string }][]).map(([valor, t]) => ({ valor, texto: `${t.icono} ${t.texto}` })),
]

/** E35: cuaderno del estudiante. Crea, busca, edita y elimina sus propios apuntes. */
export default function Cuaderno() {
  const notificar = useNotificar()
  const { nombre } = useCompanero()
  const [q, setQ] = useState('')
  const [tipo, setTipo] = useState<TipoApunte | ''>('')
  const [pagina, setPagina] = useState(0)
  const [editando, setEditando] = useState<Apunte | 'nuevo' | null>(null)
  const [aEliminar, setAEliminar] = useState<Apunte | null>(null)
  const [ocupado, setOcupado] = useState(false)
  const { datos, error, cargando, recargar } = useCarga(() => estudianteApi.apuntes({ q, tipo, page: pagina }), [q, tipo, pagina])
  const { datos: asignaturas } = useCarga(estudianteApi.asignaturas, [])

  const eliminar = async () => {
    if (!aEliminar) return
    setOcupado(true)
    try {
      await estudianteApi.eliminarApunte(aEliminar.id)
      notificar('exito', 'Apunte eliminado.')
      recargar()
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setOcupado(false)
      setAEliminar(null)
    }
  }

  return (
    <div className="mx-auto flex max-w-[1100px] flex-col gap-6 px-4 py-8 sm:px-6 lg:px-10">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div className="flex items-end gap-4">
          <RobotCuerpo className="h-28 shrink-0 sm:h-32" animacion="saludando" />
          <div className="min-w-0">
            <p className="ceja text-cian">Mi cuaderno</p>
            <GloboRobi className="mt-1">Anota lo que descubras. ¡Así me enseñas mejor!</GloboRobi>
          </div>
        </div>
        <Boton onClick={() => setEditando('nuevo')}>+ Nuevo apunte</Boton>
      </div>

      <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <Buscador etiqueta="Buscar en mi cuaderno" valor={q} alBuscar={(t) => { setQ(t); setPagina(0) }} />
        <div role="group" aria-label="Filtrar por tipo" className="flex flex-wrap gap-2">
          {FILTROS.map((f) => (
            <button key={f.texto} type="button" aria-pressed={tipo === f.valor} onClick={() => { setTipo(f.valor); setPagina(0) }}
              className={`min-h-11 rounded-full px-4 text-sm font-semibold transition ${tipo === f.valor ? 'bg-violeta text-white shadow-brillo' : 'border border-borde bg-superficie text-texto-2 hover:text-white'}`}>{f.texto}</button>
          ))}
        </div>
      </div>

      {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? <EstadoVacio titulo={q || tipo ? 'No encontré apuntes así' : 'Tu cuaderno está en blanco'}>{q || tipo ? 'Prueba con otra búsqueda.' : `Escribe la primera idea que le contarías a ${nombre}.`}</EstadoVacio> : (
          <>
            <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {datos.contenido.map((a, i) => (
                <li key={a.id} className="aparece flex flex-col gap-3 rounded-[24px] border border-borde bg-superficie p-5 transition hover:-translate-y-1 hover:border-violeta" style={{ animationDelay: `${i * 50}ms` }}>
                  <div className="flex flex-wrap items-center justify-between gap-2 text-[13px]">
                    <span className={`rounded-full px-2.5 py-1 font-semibold ${TIPO_APUNTE[a.tipo].clase}`}>{TIPO_APUNTE[a.tipo].icono} {TIPO_APUNTE[a.tipo].texto}</span>
                    <span className="text-texto-2">{a.asignatura.icono} {a.asignatura.nombre}</span>
                  </div>
                  <h2 className="break-words text-xl font-bold leading-tight">{a.titulo}</h2>
                  <p className="line-clamp-6 whitespace-pre-line break-words text-[15px] text-texto-2">{a.contenido}</p>
                  <p className="mt-auto text-[13px] text-texto-2">{fechaCorta(a.actualizadoEn)}{a.creadoPorDocente ? ' · te lo dejó tu profe' : ''}</p>
                  <div className="flex gap-2 text-sm font-semibold">
                    <button onClick={() => setEditando(a)} className="min-h-11 flex-1 rounded-full bg-superficie-2 hover:bg-borde">Editar</button>
                    <button onClick={() => setAEliminar(a)} className="min-h-11 flex-1 rounded-full border border-coral text-coral hover:bg-coral/10">Eliminar</button>
                  </div>
                </li>
              ))}
            </ul>
            <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />
          </>
        )
      )}
      <p className="text-[13px] text-texto-2">Tu profe puede leer tu cuaderno para ayudarte. No escribas RUT, teléfonos ni correos.</p>

      <Modal oscuro abierto={!!editando && !!asignaturas} titulo={editando === 'nuevo' ? 'Nuevo apunte' : 'Editar apunte'} alCerrar={() => setEditando(null)}>
        <FormApunte apunte={editando === 'nuevo' ? null : editando} asignaturas={asignaturas ?? []} alCancelar={() => setEditando(null)}
          alGuardar={async (form) => {
            if (editando === 'nuevo') await estudianteApi.crearApunte(form)
            else if (editando) await estudianteApi.actualizarApunte(editando.id, form)
            notificar('exito', editando === 'nuevo' ? 'Apunte guardado en tu cuaderno.' : 'Apunte actualizado.')
            setEditando(null)
            recargar()
          }} />
      </Modal>
      <ModalConfirmar abierto={!!aEliminar} titulo={`¿Eliminar «${aEliminar?.titulo ?? ''}»?`} textoConfirmar="Sí, eliminar"
        cargando={ocupado} alConfirmar={eliminar} alCancelar={() => setAEliminar(null)}>
        <p>Desaparece de tu cuaderno. Si te arrepientes, tu profe puede restaurarlo.</p>
      </ModalConfirmar>
    </div>
  )
}
