import { useEffect, useRef, useState, type FormEvent } from 'react'
import { ApiError } from '../../api/cliente'
import { estudianteApi, iaApi } from '../../api/servicios'
import { Burbuja } from '../../components/Burbuja'
import { ConsumoIA } from '../../components/ConsumoIA'
import { Boton } from '../../components/ui'
import { useCarga } from '../../utils/useCarga'

const SUGERENCIAS = ['No entiendo el caso', '¿En qué paso me equivoqué?', '¿Cómo reviso si está bien?']
const MAXIMO = 400

/** E36: tutor con IA. Hace preguntas para pensar; nunca entrega la solución. */
export function ChatTutor({ misionId }: { misionId: number }) {
  const { datos, setDatos, error, cargando, recargar } = useCarga(() => estudianteApi.tutor(misionId), [misionId])
  const { datos: estado, recargar: recargarEstado } = useCarga(iaApi.estado, [])
  const [texto, setTexto] = useState('')
  const [pendiente, setPendiente] = useState<string | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)
  const lista = useRef<HTMLUListElement>(null)
  const total = datos?.mensajes.length ?? 0

  // Solo se desplaza la lista del chat, no la página completa.
  useEffect(() => { lista.current?.scrollTo?.({ top: lista.current.scrollHeight, behavior: 'smooth' }) }, [total, pendiente])

  const enviar = async (mensaje: string) => {
    const limpio = mensaje.trim()
    if (limpio.length < 2 || pendiente) return
    setPendiente(limpio)
    setTexto('')
    setAviso(null)
    try {
      setDatos(await estudianteApi.escribirTutor(misionId, limpio))
    } catch (e) {
      setTexto(limpio)
      setAviso(e instanceof ApiError ? e.errores.mensaje ?? e.message : 'Ocurrió un error inesperado.')
    } finally {
      setPendiente(null)
      recargarEstado()
    }
  }

  return (
    <section aria-label="Tutor con inteligencia artificial" className="aparece flex flex-col gap-3 rounded-[20px] border border-cian/60 bg-noche/60 p-4">
      <div>
        <p className="font-titulo text-lg font-semibold">✨ Tutor IA</p>
        <p className="text-[13px] text-texto-2">Es una inteligencia artificial y puede equivocarse. Te ayuda con preguntas, no con la respuesta. Tu profe puede leer esta conversación.</p>
      </div>
      {cargando && !datos ? <p role="status" className="py-4 text-sm text-texto-2">Abriendo la conversación…</p> : error ? (
        <div className="flex flex-col items-start gap-2 text-sm"><p role="alert" className="text-coral">{error.message}</p>
          <button type="button" onClick={recargar} className="min-h-11 rounded-full bg-superficie-2 px-4 font-semibold">Reintentar</button></div>
      ) : (
        <>
          <ul ref={lista} aria-live="polite" className="flex max-h-80 flex-col gap-2.5 overflow-y-auto pr-1">
            {total === 0 && !pendiente && <li className="text-[15px] text-texto-2">Cuéntame qué parte te cuesta y la pensamos juntos.</li>}
            {datos?.mensajes.map((m, i) => <Burbuja key={`${m.fecha}-${i}`} mensaje={m} />)}
            {pendiente && <Burbuja mensaje={{ autor: 'ESTUDIANTE', texto: pendiente, origen: null, fecha: '' }} />}
            {pendiente && (
              <li role="status" className="flex items-center gap-2 self-start rounded-[18px] bg-superficie-2 px-4 py-3 text-sm text-texto-2">
                <span aria-hidden className="puntos"><i /><i /><i /></span> Pensando una buena pregunta…
              </li>
            )}
          </ul>
          {total === 0 && (
            <div className="flex flex-wrap gap-2">
              {SUGERENCIAS.map((s) => (
                <button key={s} type="button" disabled={!!pendiente} onClick={() => enviar(s)} className="min-h-11 rounded-full border border-borde bg-superficie px-3.5 text-sm hover:border-cian disabled:opacity-50">{s}</button>
              ))}
            </div>
          )}
          <form onSubmit={(e: FormEvent) => { e.preventDefault(); enviar(texto) }} className="flex gap-2">
            <label className="min-w-0 flex-1">
              <span className="sr-only">Tu mensaje para el tutor</span>
              <input value={texto} onChange={(e) => setTexto(e.target.value)} maxLength={MAXIMO} placeholder="Escribe tu duda" aria-invalid={!!aviso}
                aria-describedby={aviso ? 'aviso-tutor' : undefined}
                className="h-[52px] w-full rounded-full border-2 border-borde bg-superficie-2 px-4 text-[15px] outline-none placeholder:text-texto-2 focus:border-cian" />
            </label>
            <Boton type="submit" disabled={texto.trim().length < 2} cargando={!!pendiente} className="px-5!">Enviar</Boton>
          </form>
          {aviso && <p id="aviso-tutor" role="alert" className="text-sm font-medium text-coral">{aviso}</p>}
        </>
      )}
      {estado && <ConsumoIA estado={estado} />}
    </section>
  )
}
