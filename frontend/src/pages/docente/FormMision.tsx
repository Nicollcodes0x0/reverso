import { useEffect, useState } from 'react'
import { useFieldArray, useForm, useWatch, type Control, type FieldErrors, type FieldPath, type UseFormRegister } from 'react-hook-form'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { ApiError } from '../../api/cliente'
import { docenteApi } from '../../api/servicios'
import type {
  Asignatura, BorradorMision, Curso, DesafioDetalle, MisionDetalle, MisionForm, PatronCatalogo, TipoCalculo, TipoEnsenanza, TipoPatron, TipoRecurso,
} from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { useNotificar } from '../../components/Notificaciones'
import { AreaTexto, Boton, Campo, Cargando, Selector, Tarjeta } from '../../components/ui'
import { PreviaEstudiante } from './comunDocente'
import { PanelBorradorIA } from './PanelBorradorIA'

interface TarjetaValor { texto: string; distractor: boolean }
interface Caso { enunciado: string; precio: string; porcentaje: string; tarjetas: TarjetaValor[] }
interface Valores {
  titulo: string
  objetivo: string
  codigoOA: string
  contexto: string
  asignaturaId: string
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo
  cursoId: string
  inicial: Caso
  pruebas: Caso[]
  transferencia: Caso
  patrones: { tipo: TipoPatron; activo: boolean; preguntaGuia: string }[]
  recursos: { titulo: string; tipo: TipoRecurso; contenido: string }[]
}

type Prefijo = 'inicial' | 'transferencia' | `pruebas.${number}`

const MAX_PRUEBAS = 3
const MAX_TARJETAS = 11
const tarjetasVacias = (): TarjetaValor[] => [
  { texto: '', distractor: false }, { texto: '', distractor: false }, { texto: '', distractor: false }, { texto: '', distractor: true },
]
const casoVacio = (): Caso => ({ enunciado: '', precio: '', porcentaje: '', tarjetas: tarjetasVacias() })

function aValores(m: MisionDetalle | null, catalogo: PatronCatalogo[], cursos: Curso[], asignaturas: Asignatura[]): Valores {
  const caso = (d?: DesafioDetalle): Caso => d ? {
    enunciado: d.enunciado,
    precio: d.precio == null ? '' : String(d.precio),
    porcentaje: d.porcentaje == null ? '' : String(d.porcentaje),
    // El orden en que se crearon (id) es el orden del formulario; el estudiante las ve barajadas.
    tarjetas: d.tarjetas.length ? [...d.tarjetas].sort((a, b) => a.id - b.id).map((t) => ({ texto: t.texto, distractor: t.ordenCorrecto == null })) : tarjetasVacias(),
  } : casoVacio()
  const tipo = m?.tipoEnsenanza ?? 'CALCULO'
  return {
    titulo: m?.titulo ?? '',
    objetivo: m?.objetivo ?? '',
    codigoOA: m?.codigoOA ?? 'MA07 OA 04',
    contexto: m?.contexto ?? '',
    asignaturaId: String(m?.asignatura.id ?? asignaturas.find((a) => a.codigo === 'MA')?.id ?? asignaturas[0]?.id ?? ''),
    tipoEnsenanza: tipo,
    tipoCalculo: m?.tipoCalculo ?? 'DESCUENTO',
    cursoId: String(m?.cursoId ?? cursos[0]?.id ?? ''),
    inicial: caso(m?.desafios.find((d) => d.tipo === 'INICIAL')),
    pruebas: m ? m.desafios.filter((d) => d.tipo === 'PRUEBA').map((d) => caso(d)) : [casoVacio()],
    transferencia: caso(m?.desafios.find((d) => d.tipo === 'TRANSFERENCIA')),
    patrones: catalogo.map((p) => {
      const actual = m?.patrones.find((x) => x.tipo === p.tipo)
      return { tipo: p.tipo, activo: m ? !!actual : p.tipo !== 'OLVIDA_DIVIDIR_POR_CIEN' && p.tipo !== 'ORDEN_INCORRECTO', preguntaGuia: actual?.preguntaGuia ?? p.preguntaSugerida }
    }),
    recursos: m?.recursos ?? [],
  }
}

/** Pasa el borrador de la IA al formulario. El código OA queda vacío: un modelo puede inventarlo. */
function conBorrador(v: Valores, b: BorradorMision): Valores {
  const caso = (d?: BorradorMision['desafios'][number]): Caso => ({
    enunciado: d?.enunciado ?? '',
    precio: d?.precio == null ? '' : String(d.precio),
    porcentaje: d?.porcentaje == null ? '' : String(d.porcentaje),
    tarjetas: d?.tarjetas?.length ? d.tarjetas : tarjetasVacias(),
  })
  return {
    ...v,
    titulo: b.titulo, objetivo: b.objetivo, contexto: b.contexto, codigoOA: '',
    asignaturaId: String(b.asignaturaId), tipoEnsenanza: b.tipoEnsenanza, tipoCalculo: b.tipoCalculo ?? v.tipoCalculo,
    inicial: caso(b.desafios.find((d) => d.tipo === 'INICIAL')),
    pruebas: b.desafios.filter((d) => d.tipo === 'PRUEBA').map(caso),
    transferencia: caso(b.desafios.find((d) => d.tipo === 'TRANSFERENCIA')),
  }
}

function aFormulario(v: Valores, catalogo: PatronCatalogo[], version: number | null): MisionForm {
  const calculo = v.tipoEnsenanza === 'CALCULO'
  const caso = (tipo: 'INICIAL' | 'PRUEBA' | 'TRANSFERENCIA', c: Caso) => ({
    tipo,
    enunciado: c.enunciado,
    precio: calculo ? c.precio : null,
    porcentaje: calculo ? c.porcentaje : null,
    tarjetas: calculo ? [] : c.tarjetas.filter((t) => t.texto.trim()).map((t) => ({ texto: t.texto.trim(), distractor: t.distractor })),
  })
  const pruebas = calculo ? v.pruebas : v.pruebas.slice(0, 1)
  return {
    titulo: v.titulo, objetivo: v.objetivo, codigoOA: v.codigoOA, contexto: v.contexto,
    asignaturaId: v.asignaturaId, tipoEnsenanza: v.tipoEnsenanza, tipoCalculo: calculo ? v.tipoCalculo : null,
    cursoId: v.cursoId,
    desafios: [caso('INICIAL', v.inicial), ...pruebas.map((p) => caso('PRUEBA', p)), caso('TRANSFERENCIA', v.transferencia)],
    patrones: v.patrones
      .filter((p, i) => p.activo && catalogo[i]?.tipoEnsenanza === v.tipoEnsenanza)
      .map(({ tipo, preguntaGuia }) => ({ tipo, preguntaGuia })),
    recursos: v.recursos,
    version,
  }
}

/** Editor de tarjetas de un caso de secuencia: las válidas en orden correcto y, aparte, los distractores. */
function EditorTarjetas({ prefijo, control, register, error, bloqueado }: {
  prefijo: Prefijo
  control: Control<Valores>
  register: UseFormRegister<Valores>
  error?: FieldErrors<Caso>
  bloqueado: boolean
}) {
  const { fields, append, remove, move } = useFieldArray({ control, name: `${prefijo}.tarjetas` as 'inicial.tarjetas' })
  const valoresTarjetas = useWatch({ control, name: `${prefijo}.tarjetas` as 'inicial.tarjetas' }) ?? []
  const numeros = valoresTarjetas.reduce<string[]>((acc, t) => [...acc, t?.distractor ? 'D' : String(acc.filter((x) => x !== 'D').length + 1)], [])
  return (
    <div className="flex flex-col gap-2">
      <p className="text-[13px] font-semibold text-oscuro-2">Tarjetas (escribe los pasos en el orden correcto; REVERSO las baraja para el estudiante)</p>
      <ol className="flex flex-col gap-2">
        {fields.map((f, j) => {
          const distractor = valoresTarjetas[j]?.distractor ?? false
          const etiqueta = numeros[j] ?? String(j + 1)
          const err = error?.tarjetas?.[j]?.texto?.message
          return (
            <li key={f.id} className="flex flex-col gap-1">
              <div className="flex items-center gap-2">
                <span aria-hidden className={`grid size-9 shrink-0 place-items-center rounded-full font-titulo text-sm font-bold ${distractor ? 'bg-coral-suave text-[#C21F45]' : 'bg-violeta-suave text-violeta'}`}>{etiqueta}</span>
                <input aria-label={`Tarjeta ${j + 1}`} placeholder={distractor ? 'Paso que NO corresponde (distractor)' : 'Ej: Trotar suave 3 minutos'}
                  className={`h-11 min-w-0 flex-1 rounded-[12px] border-2 bg-white px-3 text-[15px] outline-none focus:border-violeta ${err ? 'border-coral' : 'border-docente-borde'}`}
                  {...register(`${prefijo}.tarjetas.${j}.texto` as 'inicial.tarjetas.0.texto', {
                    validate: (v) => !v.trim() || (v.trim().length >= 2 && v.length <= 120) || 'Entre 2 y 120 caracteres.',
                  })} />
                {!bloqueado && (
                  <>
                    <label className="flex min-h-11 cursor-pointer items-center gap-1.5 text-[13px] text-oscuro-2" title="Marca si este paso no debe ir">
                      <input type="checkbox" className="size-4 accent-coral" {...register(`${prefijo}.tarjetas.${j}.distractor` as 'inicial.tarjetas.0.distractor')} />
                      <span className="hidden sm:inline">Distractor</span>
                    </label>
                    <button type="button" aria-label="Subir" disabled={j === 0} onClick={() => move(j, j - 1)} className="grid size-9 place-items-center rounded-full hover:bg-violeta-suave disabled:opacity-30">↑</button>
                    <button type="button" aria-label="Quitar tarjeta" disabled={fields.length <= 3} onClick={() => remove(j)} className="grid size-9 place-items-center rounded-full text-[#C21F45] hover:bg-coral-suave disabled:opacity-30">✕</button>
                  </>
                )}
              </div>
              {err && <p className="pl-11 text-[13px] text-[#C21F45]">{err}</p>}
            </li>
          )
        })}
      </ol>
      {error?.tarjetas?.message && <p role="alert" className="text-[13px] font-medium text-[#C21F45]">{error.tarjetas.message}</p>}
      {(error?.tarjetas as { root?: { message?: string } } | undefined)?.root?.message && <p role="alert" className="text-[13px] font-medium text-[#C21F45]">{(error!.tarjetas as { root: { message: string } }).root.message}</p>}
      {!bloqueado && fields.length < MAX_TARJETAS && (
        <button type="button" onClick={() => append({ texto: '', distractor: false })}
          className="min-h-11 self-start rounded-full border-2 border-dashed border-docente-borde px-4 text-sm font-semibold text-violeta hover:border-violeta">+ Agregar tarjeta</button>
      )}
    </div>
  )
}

/** Vista previa con los datos que el docente va escribiendo. */
function VistaPrevia({ v, asignatura }: { v: Valores; asignatura?: Asignatura }) {
  return (
    <PreviaEstudiante titulo={v.titulo} contexto={v.contexto} asignatura={asignatura}>
      {v.tipoEnsenanza === 'CALCULO' ? (
        <div className="grid grid-cols-2 gap-2 text-sm">
          <div className="rounded-[14px] bg-noche/60 p-3"><p className="ceja text-texto-2">Precio</p><p className="font-titulo text-lg font-bold text-amarillo">${v.inicial?.precio || '—'}</p></div>
          <div className="rounded-[14px] bg-noche/60 p-3"><p className="ceja text-texto-2">{v.tipoCalculo === 'DESCUENTO' ? 'Descuento' : 'Recargo'}</p><p className="font-titulo text-lg font-bold text-coral">{v.inicial?.porcentaje || '—'}%</p></div>
        </div>
      ) : (
        <ul className="flex flex-wrap gap-1.5">
          {(v.pruebas?.[0]?.tarjetas ?? []).filter((t) => t.texto.trim()).map((t, i) => (
            <li key={i} className="rounded-full border border-borde bg-superficie-2 px-3 py-1 text-[13px]">{t.texto}</li>
          ))}
        </ul>
      )}
    </PreviaEstudiante>
  )
}

/** D3 / D3b: crear y editar una misión de cualquier asignatura. Valida en el cliente y muestra junto a cada campo los errores del servidor. */
export default function FormMision() {
  const { id } = useParams()
  const edicion = id !== undefined
  const navegar = useNavigate()
  const notificar = useNotificar()
  const [cursos, setCursos] = useState<Curso[]>([])
  const [asignaturas, setAsignaturas] = useState<Asignatura[]>([])
  const [catalogo, setCatalogo] = useState<PatronCatalogo[]>([])
  const [version, setVersion] = useState<number | null>(null)
  const [bloquea, setBloquea] = useState(false)
  const [errorCarga, setErrorCarga] = useState<ApiError | null>(null)
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null)
  const [listo, setListo] = useState(false)
  const [params] = useSearchParams()
  const [borradorDe, setBorradorDe] = useState<string | null>(null)

  const { register, handleSubmit, reset, control, setError, watch, setValue, getValues, formState: { errors, isSubmitting } } = useForm<Valores>()
  const pruebas = useFieldArray({ control, name: 'pruebas' })
  const recursos = useFieldArray({ control, name: 'recursos' })
  const valores = watch()
  const tipo = valores.tipoEnsenanza ?? 'CALCULO'
  const calculo = tipo === 'CALCULO'

  useEffect(() => {
    Promise.all([docenteApi.cursos(), docenteApi.patrones(), docenteApi.asignaturas(), edicion ? docenteApi.obtener(Number(id)) : Promise.resolve(null)])
      .then(([c, p, a, m]) => {
        setCursos(c)
        setCatalogo(p)
        setAsignaturas(a)
        setVersion(m?.version ?? null)
        setBloquea(!!m?.tieneEnsenanzas)
        reset(aValores(m, p, c, a))
        setListo(true)
      })
      .catch((e) => setErrorCarga(e instanceof ApiError ? e : new ApiError(500, 'Error inesperado')))
  }, [id, edicion, reset])

  /** Traduce «desafios[i]…» y «patrones[i]» del backend a los campos de este formulario. */
  const mostrarErroresServidor = (e: ApiError, v: Valores) => {
    const totalCasos = (v.tipoEnsenanza === 'CALCULO' ? v.pruebas.length : 1) + 2
    const activos = v.patrones.map((p, i) => (p.activo && catalogo[i]?.tipoEnsenanza === v.tipoEnsenanza ? i : -1)).filter((i) => i >= 0)
    Object.entries(e.errores).forEach(([campo, mensaje]) => {
      let nombre: string | null = campo
      const caso = campo.match(/^desafios\[(\d+)\]\.(.+)$/)
      const patron = campo.match(/^patrones\[(\d+)\]\.(\w+)$/)
      if (caso) {
        const i = Number(caso[1])
        const resto = caso[2].replace(/\[(\d+)\]/g, '.$1')
        const base = i === 0 ? 'inicial' : i === totalCasos - 1 ? 'transferencia' : `pruebas.${i - 1}`
        nombre = resto === 'tarjetas' ? `${base}.tarjetas.root` : `${base}.${resto}`
      } else if (patron) {
        nombre = `patrones.${activos[Number(patron[1])]}.preguntaGuia`
      } else if (campo === 'desafios' || campo === 'patrones' || campo === 'recursos') {
        setErrorGeneral(mensaje)
        nombre = null
      }
      if (nombre) setError(nombre as FieldPath<Valores>, { type: 'server', message: mensaje })
    })
    if (Object.keys(e.errores).length === 0) setErrorGeneral(e.message)
  }

  const enviar = async (v: Valores) => {
    setErrorGeneral(null)
    try {
      const form = aFormulario(v, catalogo, version)
      const m = edicion ? await docenteApi.actualizar(Number(id), form) : await docenteApi.crear(form)
      notificar('exito', edicion ? 'Cambios guardados.' : 'Misión creada en borrador.')
      navegar(`/docente/misiones/${m.id}`)
    } catch (e) {
      if (e instanceof ApiError) {
        mostrarErroresServidor(e, v)
        notificar('error', e.message)
      } else {
        notificar('error', 'Ocurrió un error inesperado.')
      }
    }
  }

  if (errorCarga) return <ErrorCarga error={errorCarga} />
  if (!listo) return <Cargando />

  const requerido = { required: 'Este campo es obligatorio.' }
  const soloCalculo = <T,>(regla: T) => (calculo ? regla : undefined)
  const reglasCaso = {
    enunciado: { ...requerido, minLength: { value: 10, message: 'Escribe al menos 10 caracteres.' }, maxLength: { value: 300, message: 'Máximo 300 caracteres.' } },
    precio: { validate: (x: string, t: Valores) => t.tipoEnsenanza !== 'CALCULO' || (x !== '' && Number(x) >= 1) || 'El precio debe ser de al menos $1.' },
    porcentaje: { validate: (x: string, t: Valores) => t.tipoEnsenanza !== 'CALCULO' || (x !== '' && Number(x) > 0 && Number(x) <= 1000) || 'Entre 0,01 y 1000.' },
  }
  const asignatura = asignaturas.find((a) => String(a.id) === String(valores.asignaturaId))

  const bloqueCaso = (prefijo: Prefijo, titulo: string, ayuda: string, quitar?: () => void) => {
    const err = prefijo.startsWith('pruebas.')
      ? errors.pruebas?.[Number(prefijo.split('.')[1])]
      : errors[prefijo as 'inicial' | 'transferencia']
    return (
      <div className="rounded-[18px] border border-docente-borde p-4">
        <div className="mb-3 flex items-start justify-between gap-2">
          <div>
            <h3 className="font-titulo text-lg font-semibold">{titulo}</h3>
            <p className="text-sm text-oscuro-2">{ayuda}</p>
          </div>
          {quitar && <button type="button" onClick={quitar} className="min-h-12 rounded-full px-3 text-sm font-medium text-[#C21F45] hover:bg-coral-suave">Quitar</button>}
        </div>
        {calculo ? (
          <div className="grid gap-3 sm:grid-cols-[1fr_9rem_8rem]">
            <AreaTexto etiqueta="Enunciado" rows={2} error={err?.enunciado?.message} {...register(`${prefijo}.enunciado` as const, reglasCaso.enunciado)} />
            <Campo etiqueta="Precio ($)" type="number" inputMode="decimal" step="any" readOnly={bloquea} error={err?.precio?.message} {...register(`${prefijo}.precio` as const, soloCalculo(reglasCaso.precio))} />
            <Campo etiqueta="Porcentaje (%)" type="number" inputMode="decimal" step="any" readOnly={bloquea} error={err?.porcentaje?.message} {...register(`${prefijo}.porcentaje` as const, soloCalculo(reglasCaso.porcentaje))} />
          </div>
        ) : (
          <div className="flex flex-col gap-3">
            <AreaTexto etiqueta="Enunciado" rows={2} error={err?.enunciado?.message} {...register(`${prefijo}.enunciado` as const, reglasCaso.enunciado)} />
            <EditorTarjetas prefijo={prefijo} control={control} register={register} error={err as FieldErrors<Caso> | undefined} bloqueado={bloquea} />
          </div>
        )}
      </div>
    )
  }

  return (
    <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-6">
      <div>
        <Link to={edicion ? `/docente/misiones/${id}` : '/docente/misiones'} className="text-sm font-semibold text-violeta">← Volver</Link>
        <p className="ceja mt-3 text-violeta">{edicion ? 'Editar' : 'Nueva misión'}</p>
        <h1 className="text-[32px] font-bold leading-tight">{edicion ? valores.titulo || 'Editar misión' : 'Crea una misión para Robi'}</h1>
        <p className="mt-1 text-oscuro-2">El estudiante le enseña a Robi y REVERSO revisa cada paso. Tú solo defines la historia y los casos.</p>
      </div>

      {errorGeneral && <p role="alert" className="rounded-[14px] bg-coral-suave px-4 py-3 text-sm font-medium text-[#9E1736]">{errorGeneral}</p>}

      {cursos.length === 0 && (
        <p role="alert" className="rounded-[14px] bg-coral-suave px-4 py-3 text-sm font-medium text-[#9E1736]">Necesitas un curso para guardar la misión. <Link className="underline" to="/docente/cursos">Crea uno aquí</Link>.</p>
      )}

      <div className="grid items-start gap-6 xl:grid-cols-[1fr_340px]">
        <div className="flex min-w-0 flex-col gap-6">
          {!edicion && (
            <PanelBorradorIA asignaturas={asignaturas} abiertoAlInicio={params.get('ia') === '1'}
              alRecibir={(b) => { reset(conBorrador(getValues(), b)); setBorradorDe(b.proveedor) }} />
          )}
          {borradorDe && (
            <p role="status" className="aparece rounded-[14px] border-2 border-amarillo bg-white px-4 py-3 text-sm"><strong>Borrador escrito por {borradorDe}.</strong> Puede tener errores: revisa el contenido, el orden de los pasos y los textos, y escribe el código OA antes de guardar.</p>
          )}
          <Tarjeta className="flex flex-col gap-4">
            <h2 className="text-xl font-semibold">Datos generales</h2>
            <Campo etiqueta="Título de la misión" error={errors.titulo?.message} placeholder="Ej: Calentamiento antes de correr"
              {...register('titulo', { ...requerido, minLength: { value: 4, message: 'Escribe al menos 4 caracteres.' }, maxLength: { value: 80, message: 'Máximo 80 caracteres.' } })} />
            <div className="grid gap-4 sm:grid-cols-2">
              <Selector etiqueta="Asignatura" error={errors.asignaturaId?.message} {...register('asignaturaId', requerido)}>
                {asignaturas.map((a) => <option key={a.id} value={a.id}>{a.icono} {a.nombre}</option>)}
              </Selector>
              <Selector etiqueta="Curso" error={errors.cursoId?.message} {...register('cursoId', requerido)}>
                {cursos.map((c) => <option key={c.id} value={c.id}>{c.nombre} ({c.codigo})</option>)}
              </Selector>
            </div>
            <AreaTexto etiqueta="Objetivo de aprendizaje" rows={2} error={errors.objetivo?.message}
              placeholder="Qué podrá hacer el estudiante al terminar"
              {...register('objetivo', { ...requerido, minLength: { value: 10, message: 'Escribe al menos 10 caracteres.' }, maxLength: { value: 200, message: 'Máximo 200 caracteres.' } })} />
            <Campo etiqueta="Código OA" error={errors.codigoOA?.message} ayuda="Formato: EF07 OA 01"
              {...register('codigoOA', { ...requerido, pattern: { value: /^[A-Za-z]{2,3}\d{2} OA \d{1,2}$/, message: 'Usa el formato MA07 OA 04.' } })} />

            {/* Un input deshabilitado no se envía en React Hook Form: si hay estudiantes trabajando se muestra como texto. */}
            {bloquea ? (
              <p className="text-sm"><span className="font-semibold">Cómo enseña el estudiante:</span> {calculo ? `Cálculo paso a paso (${valores.tipoCalculo === 'DESCUENTO' ? 'descuento' : 'aumento'})` : 'Ordenar pasos'}</p>
            ) : (
              <>
                <fieldset>
                  <legend className="mb-2 text-[13px] font-semibold text-oscuro-2">¿Cómo le enseña el estudiante a Robi?</legend>
                  <div className="grid gap-3 sm:grid-cols-2">
                    {([['CALCULO', '🧮 Cálculo paso a paso', 'Arma operaciones (precios, porcentajes).'], ['SECUENCIA', '🧩 Ordenar pasos', 'Elige y ordena tarjetas: arte, deporte, baile, ciencias…']] as const).map(([t, titulo, ayuda]) => (
                      <label key={t} className="flex min-h-14 cursor-pointer items-start gap-3 rounded-[16px] border-2 border-docente-borde p-3 has-[:checked]:border-violeta has-[:checked]:bg-violeta-suave">
                        <input type="radio" value={t} className="mt-1 accent-violeta" {...register('tipoEnsenanza', {
                          onChange: () => { if (t === 'SECUENCIA' && pruebas.fields.length > 1) setValue('pruebas', [valores.pruebas[0]]) },
                        })} />
                        <span><span className="block font-semibold">{titulo}</span><span className="text-[13px] text-oscuro-2">{ayuda}</span></span>
                      </label>
                    ))}
                  </div>
                </fieldset>
                {calculo && (
                  <fieldset>
                    <legend className="mb-2 text-[13px] font-semibold text-oscuro-2">Tipo de cálculo</legend>
                    <div className="grid grid-cols-2 gap-3">
                      {(['DESCUENTO', 'AUMENTO'] as const).map((t) => (
                        <label key={t} className="flex min-h-12 cursor-pointer items-center gap-2 rounded-[14px] border-2 border-docente-borde px-3 has-[:checked]:border-violeta has-[:checked]:bg-violeta-suave">
                          <input type="radio" value={t} className="accent-violeta" {...register('tipoCalculo')} />
                          <span className="text-sm font-medium">{t === 'DESCUENTO' ? 'Descuento (precio baja)' : 'Aumento (IVA, propina)'}</span>
                        </label>
                      ))}
                    </div>
                  </fieldset>
                )}
              </>
            )}
            <AreaTexto etiqueta="Historia de la misión" rows={4} error={errors.contexto?.message}
              ayuda="Dónde está Robi y qué necesita. Entre 20 y 600 caracteres."
              {...register('contexto', { ...requerido, minLength: { value: 20, message: 'Escribe al menos 20 caracteres.' }, maxLength: { value: 600, message: 'Máximo 600 caracteres.' } })} />
          </Tarjeta>

          <Tarjeta className="flex flex-col gap-4">
            <div>
              <h2 className="text-xl font-semibold">Casos de la misión</h2>
              <p className="text-sm text-oscuro-2">
                {bloquea
                  ? 'Hay estudiantes trabajando en esta misión: puedes corregir los textos, pero no los números ni las tarjetas.'
                  : calculo ? 'Usa números distintos en cada caso para comprobar que el procedimiento se entendió.'
                  : 'Cada caso tiene entre 3 y 8 pasos válidos y hasta 3 distractores. Cambia el contexto en cada caso.'}
              </p>
            </div>
            {bloqueCaso('inicial', '1 · Caso inicial', 'El estudiante lo responde antes de enseñar (diagnóstico).')}
            {(calculo ? pruebas.fields : pruebas.fields.slice(0, 1)).map((f, i) => (
              <div key={f.id}>
                {bloqueCaso(`pruebas.${i}`, `2 · Caso de prueba ${calculo && pruebas.fields.length > 1 ? i + 1 : ''}`, 'Robi sigue la enseñanza del estudiante en este caso.',
                  calculo && pruebas.fields.length > 1 && !bloquea ? () => pruebas.remove(i) : undefined)}
              </div>
            ))}
            {calculo && pruebas.fields.length < MAX_PRUEBAS && !bloquea && (
              <Boton type="button" variante="secundario" className="self-start" onClick={() => pruebas.append(casoVacio())}>+ Agregar caso de prueba</Boton>
            )}
            {bloqueCaso('transferencia', '3 · Caso de transferencia', 'El estudiante lo resuelve solo al final.')}
          </Tarjeta>

          <Tarjeta className="flex flex-col gap-4">
            <div>
              <h2 className="text-xl font-semibold">Patrones de error</h2>
              <p className="text-sm text-oscuro-2">Cuando Robi caiga en uno, el estudiante verá tu pregunta guía en vez de la solución.</p>
            </div>
            {catalogo.map((p, i) => p.tipoEnsenanza !== tipo ? null : (
              <div key={p.tipo} className="rounded-[16px] border border-docente-borde p-3">
                <label className="flex min-h-10 cursor-pointer items-center gap-3">
                  <input type="checkbox" className="size-5 accent-violeta" {...register(`patrones.${i}.activo`)} />
                  <span className="font-medium">{p.descripcion}</span>
                </label>
                {valores.patrones?.[i]?.activo && (
                  <Campo etiqueta="Pregunta guía" contenedor="mt-2" error={errors.patrones?.[i]?.preguntaGuia?.message}
                    {...register(`patrones.${i}.preguntaGuia`, { validate: (v, todo) => !todo.patrones[i]?.activo || catalogo[i]?.tipoEnsenanza !== todo.tipoEnsenanza || (v.trim().length >= 10 && v.length <= 250) || 'Entre 10 y 250 caracteres.' })} />
                )}
              </div>
            ))}
          </Tarjeta>

          <Tarjeta className="flex flex-col gap-4">
            <div>
              <h2 className="text-xl font-semibold">Pistas para el estudiante <span className="text-base font-normal text-oscuro-2">(opcional)</span></h2>
              <p className="text-sm text-oscuro-2">Material breve que verá al pulsar «Ver una pista». Máximo 3.</p>
            </div>
            {recursos.fields.map((f, i) => (
              <div key={f.id} className="grid gap-3 rounded-[16px] border border-docente-borde p-4 sm:grid-cols-[1fr_10rem]">
                <Campo etiqueta="Título" error={errors.recursos?.[i]?.titulo?.message} {...register(`recursos.${i}.titulo`, { ...requerido, maxLength: { value: 80, message: 'Máximo 80 caracteres.' } })} />
                <Selector etiqueta="Tipo" {...register(`recursos.${i}.tipo`)}>
                  <option value="TEXTO">Texto</option>
                  <option value="VIDEO">Video (URL)</option>
                  <option value="ENLACE">Enlace</option>
                </Selector>
                <AreaTexto etiqueta="Contenido o URL" contenedor="sm:col-span-2" error={errors.recursos?.[i]?.contenido?.message}
                  {...register(`recursos.${i}.contenido`, { ...requerido, maxLength: { value: 1000, message: 'Máximo 1000 caracteres.' } })} />
                <button type="button" onClick={() => recursos.remove(i)} className="min-h-12 justify-self-start rounded-full px-3 text-sm font-medium text-[#C21F45] hover:bg-coral-suave">Quitar pista</button>
              </div>
            ))}
            {recursos.fields.length < 3 && (
              <Boton type="button" variante="secundario" className="self-start" onClick={() => recursos.append({ titulo: '', tipo: 'TEXTO', contenido: '' })}>+ Agregar pista</Boton>
            )}
          </Tarjeta>
        </div>

        <aside className="xl:sticky xl:top-8"><VistaPrevia v={valores} asignatura={asignatura} /></aside>
      </div>

      <div className="sticky bottom-0 z-10 -mx-4 flex flex-col-reverse gap-2 border-t border-docente-borde bg-docente-fondo/95 px-4 py-3 backdrop-blur sm:mx-0 sm:flex-row sm:justify-end sm:rounded-[18px] sm:border">
        <Link to={edicion ? `/docente/misiones/${id}` : '/docente/misiones'} className="grid min-h-[52px] place-items-center rounded-full px-6 font-titulo font-semibold text-violeta hover:bg-violeta-suave">Cancelar</Link>
        <Boton type="submit" cargando={isSubmitting}>{edicion ? 'Guardar cambios' : 'Crear misión'}</Boton>
      </div>
    </form>
  )
}
