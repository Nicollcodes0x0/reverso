import { useFieldArray, type Control, type FieldErrors, type UseFormRegister, type UseFormSetValue, type UseFormWatch } from 'react-hook-form'
import type { Operacion } from '../../api/tipos'
import { ETIQUETA_OPERACION, SIMBOLO, describirOperando } from '../../utils/formato'
import { MAX_PASOS, operando, pasoVacio, type ValoresTaller } from './pasos'

interface Props {
  control: Control<ValoresTaller>
  register: UseFormRegister<ValoresTaller>
  watch: UseFormWatch<ValoresTaller>
  setValue: UseFormSetValue<ValoresTaller>
  errors: FieldErrors<ValoresTaller>
  bloqueado?: boolean
  /** Paso donde Robi se confundió en la última prueba (se marca en coral). */
  pasoConError?: number | null
}

const VERBO: Record<Operacion, string> = { SUMAR: 'Suma', RESTAR: 'Resta', MULTIPLICAR: 'Multiplica', DIVIDIR: 'Divide' }

const CLASE_SELECT = 'min-h-11 w-full rounded-[12px] border-2 border-borde bg-noche px-2 text-[15px] text-white focus:border-violeta focus:outline-none'
const reglaNumero = (tipo: string) => ({
  validate: (v: string) => tipo !== 'numero' || /^\d{1,9}([.,]\d{1,2})?$/.test(v.trim()) || 'Escribe un número (ej: 100).',
})

/** E6: editor de los pasos que el estudiante le enseña a Robi. */
export function EditorPasos({ control, register, watch, setValue, errors, bloqueado, pasoConError }: Props) {
  const { fields, append, remove, move } = useFieldArray({ control, name: 'pasos' })
  const pasos = watch('pasos')

  const opcionesOperando = (indice: number) => (
    <>
      <option value="precio">Precio</option>
      <option value="porcentaje">Porcentaje</option>
      {Array.from({ length: indice }, (_, k) => <option key={k} value={`paso:${k + 1}`}>Resultado del paso {k + 1}</option>)}
      <option value="numero">Un número…</option>
    </>
  )

  const quitar = (i: number) => {
    remove(i)
    // Si un paso posterior usaba el resultado de un paso que ya no existe, lo vuelve a «precio».
    pasos.forEach((p, j) => {
      if (j <= i) return
      for (const lado of ['tipoA', 'tipoB'] as const) {
        const ref = p[lado].startsWith('paso:') ? Number(p[lado].slice(5)) : 0
        if (ref === i + 1) setValue(`pasos.${j - 1}.${lado}`, 'precio')
        else if (ref > i + 1) setValue(`pasos.${j - 1}.${lado}`, `paso:${ref - 1}`)
      }
    })
  }

  return (
    <div className="flex flex-col gap-3">
      <ol className="flex flex-col gap-3">
        {fields.map((f, i) => {
          const p = pasos[i] ?? pasoVacio()
          const err = errors.pasos?.[i]
          const frase = p.operacion
            ? `${describirOperando(operando(p.tipoA, p.numeroA) || '?')} ${SIMBOLO[p.operacion]} ${describirOperando(operando(p.tipoB, p.numeroB) || '?')}`
            : 'Elige qué operación hará Robi'
          return (
            <li key={f.id} className={`rounded-[16px] border-2 bg-superficie-2 p-3 ${pasoConError === i + 1 ? 'border-coral' : 'border-borde'}`}>
              <div className="flex items-center gap-3">
                <span className="grid size-9 shrink-0 place-items-center rounded-full bg-violeta font-titulo text-lg font-semibold">{i + 1}</span>
                <div className="min-w-0 flex-1">
                  <p className="ceja text-cian">Paso {i + 1}{p.operacion ? ` · ${VERBO[p.operacion]}` : ''}</p>
                  <p className="text-[15px] font-medium leading-snug">{frase}</p>
                </div>
                {!bloqueado && (
                  <div className="flex shrink-0">
                    <button type="button" aria-label={`Subir paso ${i + 1}`} disabled={i === 0} onClick={() => move(i, i - 1)}
                      className="grid size-10 place-items-center rounded-full text-texto-2 hover:bg-borde disabled:opacity-30">↑</button>
                    <button type="button" aria-label={`Bajar paso ${i + 1}`} disabled={i === fields.length - 1} onClick={() => move(i, i + 1)}
                      className="grid size-10 place-items-center rounded-full text-texto-2 hover:bg-borde disabled:opacity-30">↓</button>
                    <button type="button" aria-label={`Quitar paso ${i + 1}`} disabled={fields.length === 1} onClick={() => quitar(i)}
                      className="grid size-10 place-items-center rounded-full text-coral hover:bg-borde disabled:opacity-30">✕</button>
                  </div>
                )}
              </div>
              <fieldset disabled={bloqueado} className="mt-3 grid gap-2 sm:grid-cols-[1fr_8.5rem_1fr]">
                <legend className="sr-only">Paso {i + 1}</legend>
                <div>
                  <label className="sr-only" htmlFor={`a-${f.id}`}>Primer dato del paso {i + 1}</label>
                  <select id={`a-${f.id}`} className={CLASE_SELECT} {...register(`pasos.${i}.tipoA`)}>{opcionesOperando(i)}</select>
                  {p.tipoA === 'numero' && (
                    <input aria-label={`Número del primer dato del paso ${i + 1}`} inputMode="decimal" placeholder="Ej: 100"
                      className={`${CLASE_SELECT} mt-2 px-3`} {...register(`pasos.${i}.numeroA`, reglaNumero(p.tipoA))} />
                  )}
                  {(err?.numeroA || err?.tipoA) && <p className="mt-1 text-[13px] text-coral">{err?.numeroA?.message ?? err?.tipoA?.message}</p>}
                </div>
                <div>
                  <label className="sr-only" htmlFor={`op-${f.id}`}>Operación del paso {i + 1}</label>
                  <select id={`op-${f.id}`} className={`${CLASE_SELECT} font-semibold`} aria-invalid={!!err?.operacion}
                    {...register(`pasos.${i}.operacion`, { required: 'Elige una operación.' })}>
                    <option value="">Operación…</option>
                    {(Object.keys(ETIQUETA_OPERACION) as Operacion[]).map((o) => <option key={o} value={o}>{SIMBOLO[o]} {ETIQUETA_OPERACION[o]}</option>)}
                  </select>
                  {err?.operacion && <p className="mt-1 text-[13px] text-coral">{err.operacion.message}</p>}
                </div>
                <div>
                  <label className="sr-only" htmlFor={`b-${f.id}`}>Segundo dato del paso {i + 1}</label>
                  <select id={`b-${f.id}`} className={CLASE_SELECT} {...register(`pasos.${i}.tipoB`)}>{opcionesOperando(i)}</select>
                  {p.tipoB === 'numero' && (
                    <input aria-label={`Número del segundo dato del paso ${i + 1}`} inputMode="decimal" placeholder="Ej: 100"
                      className={`${CLASE_SELECT} mt-2 px-3`} {...register(`pasos.${i}.numeroB`, reglaNumero(p.tipoB))} />
                  )}
                  {(err?.numeroB || err?.tipoB) && <p className="mt-1 text-[13px] text-coral">{err?.numeroB?.message ?? err?.tipoB?.message}</p>}
                </div>
              </fieldset>
            </li>
          )
        })}
      </ol>
      {!bloqueado && fields.length < MAX_PASOS && (
        <button type="button" onClick={() => append(pasoVacio())}
          className="min-h-[52px] rounded-[16px] border-2 border-dashed border-violeta-claro/70 font-titulo font-semibold text-violeta-claro hover:border-violeta-claro hover:text-white">
          + Agregar paso
        </button>
      )}
    </div>
  )
}
