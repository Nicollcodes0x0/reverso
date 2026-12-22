import { useForm } from 'react-hook-form'
import type { Apunte, ApunteForm, Asignatura, TipoApunte } from '../api/tipos'
import { ApiError } from '../api/cliente'
import { useNotificar } from './Notificaciones'
import { AreaTexto, Boton, Campo, Selector } from './ui'

export const TIPO_APUNTE: Record<TipoApunte, { texto: string; icono: string; clase: string }> = {
  IDEA: { texto: 'Idea', icono: '💡', clase: 'bg-amarillo text-oscuro' },
  RESUMEN: { texto: 'Resumen', icono: '📝', clase: 'bg-cian text-oscuro' },
  PREGUNTA: { texto: 'Pregunta', icono: '❓', clase: 'bg-coral text-oscuro' },
}

type Valores = ApunteForm & { estudianteId: string }

/** Formulario de un apunte. Con `estudiantes`, el docente elige a nombre de quién lo crea. */
export function FormApunte({ apunte, asignaturas, estudiantes, alGuardar, alCancelar }: {
  apunte: Apunte | null
  asignaturas: Asignatura[]
  estudiantes?: { id: number; nombre: string }[]
  alGuardar: (form: ApunteForm, estudianteId: number) => Promise<void>
  alCancelar: () => void
}) {
  const notificar = useNotificar()
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<Valores>({
    defaultValues: {
      titulo: apunte?.titulo ?? '', contenido: apunte?.contenido ?? '', tipo: apunte?.tipo ?? 'IDEA',
      asignaturaId: String(apunte?.asignatura.id ?? asignaturas[0]?.id ?? ''), estudianteId: '',
    },
  })

  const enviar = async ({ estudianteId, ...form }: Valores) => {
    try {
      await alGuardar({ ...form, version: apunte?.version ?? null }, Number(estudianteId))
    } catch (e) {
      if (e instanceof ApiError) {
        Object.entries(e.errores).forEach(([campo, message]) => setError(campo.replace('apunte.', '') as keyof Valores, { type: 'server', message }))
      }
      notificar('error', (e as Error).message)
    }
  }

  return (
    <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-4">
      {estudiantes && (
        <Selector etiqueta="Estudiante" error={errors.estudianteId?.message} {...register('estudianteId', { required: 'Elige un estudiante.' })}>
          <option value="">Elige un estudiante</option>
          {estudiantes.map((e) => <option key={e.id} value={e.id}>{e.nombre}</option>)}
        </Selector>
      )}
      <Campo etiqueta="Título" placeholder="Ej: El 25 % es la cuarta parte" error={errors.titulo?.message}
        {...register('titulo', { required: 'Escribe un título.', minLength: { value: 3, message: 'Escribe al menos 3 caracteres.' }, maxLength: { value: 80, message: 'Máximo 80 caracteres.' } })} />
      <div className="grid gap-4 sm:grid-cols-2">
        <Selector etiqueta="Tipo" error={errors.tipo?.message} {...register('tipo')}>
          {Object.entries(TIPO_APUNTE).map(([v, t]) => <option key={v} value={v}>{t.icono} {t.texto}</option>)}
        </Selector>
        <Selector etiqueta="Asignatura" error={errors.asignaturaId?.message} {...register('asignaturaId', { required: 'Elige una asignatura.' })}>
          {asignaturas.map((a) => <option key={a.id} value={a.id}>{a.icono} {a.nombre}</option>)}
        </Selector>
      </div>
      <AreaTexto etiqueta="Contenido" rows={6} error={errors.contenido?.message}
        {...register('contenido', { required: 'Escribe el contenido.', minLength: { value: 5, message: 'Escribe al menos 5 caracteres.' }, maxLength: { value: 2000, message: 'Máximo 2000 caracteres.' } })} />
      <div className="flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
        <Boton type="button" variante="fantasma" onClick={alCancelar}>Cancelar</Boton>
        <Boton type="submit" cargando={isSubmitting}>{apunte ? 'Guardar cambios' : 'Crear apunte'}</Boton>
      </div>
    </form>
  )
}
