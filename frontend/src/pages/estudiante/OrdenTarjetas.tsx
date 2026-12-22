import type { TarjetaTraza } from '../../api/tipos'

interface Tarjeta { id: number; texto: string }

const ESTILO_ESTADO: Record<TarjetaTraza['estado'], string> = {
  CORRECTO: 'border-verde',
  FUERA_DE_ORDEN: 'border-coral',
  DISTRACTOR: 'border-coral',
  FALTA: 'border-amarillo',
}

/**
 * Editor de secuencias: el estudiante toma tarjetas del banco y las ordena (subir, bajar, quitar).
 * Solo maneja la interfaz; la corrección la hace el backend.
 */
export function OrdenTarjetas({ tarjetas, orden, alCambiar, bloqueado, error, etiquetas }: {
  tarjetas: Tarjeta[]
  orden: number[]
  alCambiar: (orden: number[]) => void
  bloqueado?: boolean
  error?: string
  /** Estado de cada tarjeta según la última prueba de Robi (para pintar el borde). */
  etiquetas?: Map<number, TarjetaTraza['estado']>
}) {
  const porId = new Map(tarjetas.map((t) => [t.id, t]))
  const disponibles = tarjetas.filter((t) => !orden.includes(t.id))
  const mover = (i: number, d: number) => {
    const copia = [...orden]
    ;[copia[i], copia[i + d]] = [copia[i + d], copia[i]]
    alCambiar(copia)
  }

  return (
    <div className="flex flex-col gap-4">
      <ol aria-label="Tu secuencia" className="flex flex-col gap-2.5">
        {orden.length === 0 && (
          <li className="rounded-[16px] border-2 border-dashed border-borde px-4 py-5 text-center text-sm text-texto-2">
            Toca las tarjetas de abajo en el orden en que se hacen.
          </li>
        )}
        {orden.map((id, i) => {
          const t = porId.get(id)
          if (!t) return null
          const estado = etiquetas?.get(id)
          return (
            <li key={id} className={`flex items-center gap-3 rounded-[16px] border-2 bg-superficie-2 px-3 py-2.5 ${estado ? ESTILO_ESTADO[estado] : 'border-borde'}`}>
              <span className="grid size-9 shrink-0 place-items-center rounded-full bg-violeta font-titulo text-lg font-semibold">{i + 1}</span>
              <div className="min-w-0 flex-1">
                <p className="ceja text-cian">Paso {i + 1}</p>
                <p className="text-[15px] font-medium leading-snug">{t.texto}</p>
              </div>
              {!bloqueado && (
                <div className="flex shrink-0">
                  <button type="button" aria-label={`Subir «${t.texto}»`} disabled={i === 0} onClick={() => mover(i, -1)}
                    className="grid size-10 place-items-center rounded-full text-texto-2 hover:bg-borde disabled:opacity-30">↑</button>
                  <button type="button" aria-label={`Bajar «${t.texto}»`} disabled={i === orden.length - 1} onClick={() => mover(i, 1)}
                    className="grid size-10 place-items-center rounded-full text-texto-2 hover:bg-borde disabled:opacity-30">↓</button>
                  <button type="button" aria-label={`Quitar «${t.texto}»`} onClick={() => alCambiar(orden.filter((x) => x !== id))}
                    className="grid size-10 place-items-center rounded-full text-coral hover:bg-borde">✕</button>
                </div>
              )}
            </li>
          )
        })}
      </ol>
      {error && <p role="alert" className="text-[13px] font-medium text-coral">{error}</p>}
      {!bloqueado && disponibles.length > 0 && (
        <div>
          <p className="ceja text-texto-2">Tarjetas disponibles · no todas van</p>
          <ul className="mt-2 flex flex-wrap gap-2">
            {disponibles.map((t) => (
              <li key={t.id}>
                <button type="button" onClick={() => alCambiar([...orden, t.id])}
                  className="min-h-11 rounded-full border-2 border-dashed border-violeta-claro/70 px-4 py-2 text-left text-sm font-medium text-white transition hover:border-violeta-claro hover:bg-superficie-2">
                  + {t.texto}
                </button>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  )
}
