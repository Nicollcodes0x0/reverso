import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { docenteApi, iaApi } from '../../api/servicios'
import { ConsumoIA } from '../../components/ConsumoIA'
import { ErrorCarga } from '../../components/ErrorCarga'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, BotonLink, Campo, Cargando, EstadoVacio, Paginacion, Tarjeta } from '../../components/ui'
import { Burbuja } from '../../components/Burbuja'
import { aplicarErroresServidor, formatearFecha } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { Encabezado } from './comunDocente'

function Plan() {
  const notificar = useNotificar()
  const { datos: estado, setDatos, error, recargar } = useCarga(iaApi.estado, [])
  const [ocupado, setOcupado] = useState(false)
  const { register, handleSubmit, setError, reset, formState: { errors, isSubmitting } } = useForm<{ codigo: string }>()
  if (error) return <ErrorCarga error={error} reintentar={recargar} />
  if (!estado) return <Cargando />
  const premium = estado.plan === 'PREMIUM'

  const activar = async ({ codigo }: { codigo: string }) => {
    try {
      setDatos(await docenteApi.activarPremium(codigo))
      reset()
      notificar('exito', 'Plan premium activo para ti y todos tus estudiantes.')
    } catch (e) {
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }
  const volver = async () => {
    setOcupado(true)
    try {
      setDatos(await docenteApi.volverAGratis())
      notificar('info', 'Volviste al plan gratis.')
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setOcupado(false)
    }
  }

  return (
    <div className="grid gap-5 md:grid-cols-2">
      <Tarjeta className={`flex flex-col gap-3 ${premium ? '' : 'border-2 border-violeta!'}`}>
        <p className="ceja text-violeta">🌱 Gratis{premium ? '' : ' · tu plan actual'}</p>
        <h2 className="text-xl font-semibold">IA abierta en el computador del colegio</h2>
        <ul className="flex flex-col gap-1.5 text-[15px] text-oscuro-2">
          <li>✓ Sin pago, sin tarjeta y sin cuenta</li>
          <li>✓ Lo que escriben tus estudiantes no sale del colegio</li>
          <li>✓ Un límite de consultas por persona al día</li>
        </ul>
        {!premium && <ConsumoIA estado={estado} className="mt-auto" />}
        {premium && <Boton variante="secundario" className="mt-auto" cargando={ocupado} onClick={volver}>Volver al plan gratis</Boton>}
      </Tarjeta>
      <Tarjeta className={`flex flex-col gap-3 ${premium ? 'border-2 border-violeta!' : ''}`}>
        <p className="ceja text-violeta">⭐ Premium{premium ? ' · tu plan actual' : ''}</p>
        <h2 className="text-xl font-semibold">Más consultas y respuestas más rápidas</h2>
        <ul className="flex flex-col gap-1.5 text-[15px] text-oscuro-2">
          <li>✓ Cuatro veces más consultas para cada estudiante</li>
          <li>✓ Lo activa el docente o el colegio: un estudiante nunca paga</li>
          <li>⚠️ Puede usar un servicio externo: los mensajes salen del colegio, así que el colegio debe autorizarlo</li>
        </ul>
        {premium ? <ConsumoIA estado={estado} className="mt-auto" /> : (
          <form onSubmit={handleSubmit(activar)} noValidate className="mt-auto flex flex-col gap-3">
            <Campo etiqueta="Código premium" autoComplete="off" error={errors.codigo?.message} {...register('codigo', { required: 'Escribe tu código.' })} />
            <Boton type="submit" cargando={isSubmitting}>Activar premium</Boton>
          </form>
        )}
      </Tarjeta>
    </div>
  )
}

/** D10: asistente del docente, plan de IA y conversaciones de los estudiantes con el tutor. */
export default function AsistenteIA() {
  const [pagina, setPagina] = useState(0)
  const { datos, error, recargar } = useCarga(() => docenteApi.conversaciones(pagina), [pagina])
  return (
    <div className="flex flex-col gap-7">
      <Encabezado ceja="Inteligencia artificial" titulo="Tu asistente y el tutor de tus estudiantes"
        texto="La IA propone; tú decides. Puede equivocarse, por eso siempre revisas antes de publicar.">
        <BotonLink to="/docente/misiones/nueva?ia=1">✨ Crear misión con IA</BotonLink>
      </Encabezado>
      <Plan />
      <section className="flex flex-col gap-4">
        <div>
          <h2 className="text-xl font-semibold">Conversaciones con el tutor</h2>
          <p className="text-sm text-oscuro-2">El tutor hace preguntas y no entrega la respuesta. Tus estudiantes saben que puedes leer esto.</p>
        </div>
        {error ? <ErrorCarga error={error} reintentar={recargar} /> : !datos ? <Cargando /> : datos.contenido.length === 0
          ? <EstadoVacio titulo="Todavía nadie conversa con el tutor" />
          : (
            <ul className="flex flex-col gap-3">
              {datos.contenido.map((c) => (
                <li key={c.id}>
                  <details className={`rounded-[20px] border bg-white p-4 shadow-suave sm:p-5 ${c.alerta ? 'border-2 border-coral' : 'border-docente-borde'}`}>
                    <summary className="cursor-pointer">
                      <span className="font-titulo text-lg font-semibold">{c.estudiante}</span>
                      <span className="text-sm text-oscuro-2"> · {c.mision} · {formatearFecha(c.actualizadaEn)}</span>
                      {c.alerta && <span className="mt-2 block rounded-[12px] bg-coral-suave px-3 py-2 text-sm font-semibold text-[#9E1736]">⚠️ Escribió algo que necesita tu atención. Conversa con el o la estudiante hoy y sigue el protocolo de tu colegio.</span>}
                    </summary>
                    <ul className="mt-4 flex flex-col gap-2.5">{c.mensajes.map((m, i) => <Burbuja key={i} mensaje={m} propio={false} />)}</ul>
                  </details>
                </li>
              ))}
            </ul>
          )}
        {datos && <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />}
      </section>
    </div>
  )
}
