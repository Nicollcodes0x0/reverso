import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { docenteApi, iaApi } from '../../api/servicios'
import type { Asignatura, BorradorMision, BorradorMisionRequest } from '../../api/tipos'
import { ConsumoIA } from '../../components/ConsumoIA'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Campo, Selector } from '../../components/ui'
import { aplicarErroresServidor } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'

type Valores = Omit<BorradorMisionRequest, 'tipoEnsenanza' | 'tipoCalculo'> & { clase: 'SECUENCIA' | 'DESCUENTO' | 'AUMENTO' }

/** Pide un borrador a la IA y lo entrega al formulario. Nunca guarda ni publica por su cuenta. */
export function PanelBorradorIA({ asignaturas, abiertoAlInicio, alRecibir }: {
  asignaturas: Asignatura[]
  abiertoAlInicio: boolean
  alRecibir: (b: BorradorMision) => void
}) {
  const notificar = useNotificar()
  const [abierto, setAbierto] = useState(abiertoAlInicio)
  const { datos: estado, recargar } = useCarga(iaApi.estado, [])
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<Valores>({
    defaultValues: { tema: '', asignaturaId: String(asignaturas[0]?.id ?? ''), clase: 'SECUENCIA' },
  })

  // Va dentro del formulario de la misión, así que no puede ser otro <form>: se envía con el botón.
  const pedir = handleSubmit(async ({ clase, ...v }) => {
    try {
      const calculo = clase !== 'SECUENCIA'
      alRecibir(await docenteApi.borradorConIA({ ...v, tipoEnsenanza: calculo ? 'CALCULO' : 'SECUENCIA', tipoCalculo: calculo ? clase : null }))
      setAbierto(false)
    } catch (e) {
      notificar('error', aplicarErroresServidor(e, setError))
    } finally {
      recargar()
    }
  })

  return (
    <section className="rounded-[20px] border-2 border-violeta bg-violeta-suave p-5">
      <button type="button" aria-expanded={abierto} onClick={() => setAbierto((v) => !v)} className="flex min-h-11 w-full items-center justify-between gap-3 text-left">
        <span><span className="block font-titulo text-lg font-semibold">✨ Parte con un borrador de la IA</span>
          <span className="text-sm text-oscuro-2">Escribe el tema y completa el formulario por ti. Tú lo revisas y lo guardas.</span></span>
        <span aria-hidden className="text-xl text-violeta">{abierto ? '▴' : '▾'}</span>
      </button>
      {abierto && (
        <div className="mt-4 flex flex-col gap-4">
          <Campo etiqueta="Tema de la misión" placeholder="Ej: calentamiento antes de correr" error={errors.tema?.message} disabled={isSubmitting}
            {...register('tema', { required: 'Escribe el tema.', minLength: { value: 5, message: 'Escribe al menos 5 caracteres.' }, maxLength: { value: 200, message: 'Máximo 200 caracteres.' } })} />
          <div className="grid gap-4 sm:grid-cols-2">
            <Selector etiqueta="Asignatura" error={errors.asignaturaId?.message} {...register('asignaturaId')}>
              {asignaturas.map((a) => <option key={a.id} value={a.id}>{a.icono} {a.nombre}</option>)}
            </Selector>
            <Selector etiqueta="Cómo enseña el estudiante" {...register('clase')}>
              <option value="SECUENCIA">🧩 Ordenar pasos</option>
              <option value="DESCUENTO">🧮 Cálculo con descuento</option>
              <option value="AUMENTO">🧮 Cálculo con aumento</option>
            </Selector>
          </div>
          <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            {estado ? <ConsumoIA estado={estado} /> : <span />}
            <Boton type="button" onClick={pedir} cargando={isSubmitting}>{isSubmitting ? 'Escribiendo el borrador…' : 'Crear borrador'}</Boton>
          </div>
          {isSubmitting && <p role="status" className="text-sm text-oscuro-2">Con la IA gratis puede tardar uno o dos minutos. No cierres esta página.</p>}
        </div>
      )}
    </section>
  )
}
