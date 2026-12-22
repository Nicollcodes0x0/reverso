import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import type { CursoDetalle, CursoForm } from '../../api/tipos'
import { Buscador } from '../../components/Buscador'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Modal } from '../../components/Modal'
import { ModalConfirmar } from '../../components/ModalConfirmar'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Campo, Cargando, EstadoVacio, Paginacion } from '../../components/ui'
import { aplicarErroresServidor } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { BotonCodigo, Encabezado } from './comunDocente'

function FormCurso({ curso, alTerminar, alCancelar }: { curso: CursoDetalle | null; alTerminar: () => void; alCancelar: () => void }) {
  const notificar = useNotificar()
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<CursoForm>({
    defaultValues: { nombre: curso?.nombre ?? '', anio: curso?.anio ?? new Date().getFullYear() },
  })
  const enviar = async (v: CursoForm) => {
    try {
      const c = curso ? await docenteApi.actualizarCurso(curso.id, v) : await docenteApi.crearCurso(v)
      notificar('exito', curso ? 'Curso actualizado.' : `Curso creado. Su código es ${c.codigo}.`)
      alTerminar()
    } catch (e) {
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }
  return (
    <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-4">
      <Campo etiqueta="Nombre del curso" placeholder="Ej: 7° básico A" error={errors.nombre?.message}
        {...register('nombre', { required: 'Escribe el nombre.', minLength: { value: 2, message: 'Escribe al menos 2 caracteres.' }, maxLength: { value: 40, message: 'Máximo 40 caracteres.' } })} />
      <Campo etiqueta="Año escolar" type="number" inputMode="numeric" error={errors.anio?.message}
        {...register('anio', { required: 'Escribe el año.', min: { value: 2024, message: 'Debe ser 2024 o mayor.' }, max: { value: 2100, message: 'Debe ser 2100 o menor.' } })} />
      {!curso && <p className="text-sm text-oscuro-2">REVERSO crea el código para que tus estudiantes se inscriban.</p>}
      <div className="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
        <Boton type="button" variante="fantasma" onClick={alCancelar}>Cancelar</Boton>
        <Boton type="submit" cargando={isSubmitting}>{curso ? 'Guardar cambios' : 'Crear curso'}</Boton>
      </div>
    </form>
  )
}

/** D7: el docente crea, busca, edita y elimina sus cursos. */
export default function Cursos() {
  const notificar = useNotificar()
  const [q, setQ] = useState('')
  const [pagina, setPagina] = useState(0)
  const [editando, setEditando] = useState<CursoDetalle | 'nuevo' | null>(null)
  const [aEliminar, setAEliminar] = useState<CursoDetalle | null>(null)
  const [ocupado, setOcupado] = useState(false)
  const { datos, error, cargando, recargar } = useCarga(() => docenteApi.buscarCursos(q, pagina), [q, pagina])

  const eliminar = async () => {
    if (!aEliminar) return
    setOcupado(true)
    try {
      await docenteApi.eliminarCurso(aEliminar.id)
      notificar('exito', `«${aEliminar.nombre}» se movió a la Papelera.`)
      recargar()
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setOcupado(false)
      setAEliminar(null)
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <Encabezado ceja="Cursos" titulo="Tus cursos" texto="Comparte el código y tus estudiantes entran solos.">
        <Boton onClick={() => setEditando('nuevo')}>+ Crear curso</Boton>
      </Encabezado>
      <Buscador etiqueta="Buscar curso" valor={q} alBuscar={(t) => { setQ(t); setPagina(0) }} />

      {cargando && !datos ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? <EstadoVacio titulo={q ? 'Ningún curso coincide' : 'Aún no tienes cursos'}>{q ? 'Prueba con otro nombre.' : 'Crea el primero para empezar.'}</EstadoVacio> : (
          <>
            <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
              {datos.contenido.map((c) => (
                <li key={c.id} className="aparece flex flex-col gap-4 rounded-[20px] border border-docente-borde bg-white p-5 shadow-suave">
                  <div>
                    <Link to={`/docente/cursos/${c.id}`} className="font-titulo text-xl font-semibold leading-tight hover:text-violeta">{c.nombre}</Link>
                    <p className="text-sm text-oscuro-2">{c.anio} · {c.estudiantes} estudiante{c.estudiantes === 1 ? '' : 's'}</p>
                  </div>
                  <BotonCodigo codigo={c.codigo} />
                  <div className="mt-auto grid grid-cols-3 gap-2 text-sm">
                    <Link to={`/docente/cursos/${c.id}`} className="grid min-h-11 place-items-center rounded-full bg-docente-fondo font-semibold text-violeta hover:bg-violeta-suave">Ver</Link>
                    <button onClick={() => setEditando(c)} className="min-h-11 rounded-full bg-docente-fondo font-semibold text-violeta hover:bg-violeta-suave">Editar</button>
                    <button onClick={() => setAEliminar(c)} className="min-h-11 rounded-full bg-coral-suave font-semibold text-[#C21F45] hover:brightness-95">Eliminar</button>
                  </div>
                </li>
              ))}
            </ul>
            <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />
          </>
        )
      )}

      <Modal abierto={!!editando} titulo={editando === 'nuevo' ? 'Crear curso' : 'Editar curso'} alCerrar={() => setEditando(null)}>
        <FormCurso curso={editando === 'nuevo' ? null : editando} alCancelar={() => setEditando(null)} alTerminar={() => { setEditando(null); recargar() }} />
      </Modal>
      <ModalConfirmar abierto={!!aEliminar} titulo={`¿Eliminar «${aEliminar?.nombre ?? ''}»?`} textoConfirmar="Sí, mover a la Papelera"
        cargando={ocupado} alConfirmar={eliminar} alCancelar={() => setAEliminar(null)}>
        <p>Nadie más podrá inscribirse con su código. Podrás restaurarlo desde la Papelera.</p>
      </ModalConfirmar>
    </div>
  )
}
