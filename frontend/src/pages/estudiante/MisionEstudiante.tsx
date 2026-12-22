import { useState, type ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useParams } from 'react-router-dom'
import { ApiError } from '../../api/cliente'
import { estudianteApi, type RespuestaCaso } from '../../api/servicios'
import type { Caso, MisionEstudiante as Mision, ResultadoFinal, ResultadoPrueba, TarjetaTraza } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { useNotificar } from '../../components/Notificaciones'
import { AreaTexto, Boton, BotonLink, Campo, Cargando } from '../../components/ui'
import { lugarDe } from '../../mundo/lugares'
import { personalizar, useCompanero } from '../../robi/companero'
import { GloboRobi, Robi, RobotCuerpo } from '../../robi/Robi'
import type { Animo } from '../../robi/tipos'
import { ETIQUETA_PATRON, SIMBOLO, aplicarErroresServidor, formatearNumero, formatearPesos } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { ArteMision, BarraEnergia } from './comun'
import { ChatTutor } from './ChatTutor'
import { Confeti } from './Confeti'
import { EditorPasos } from './EditorPasos'
import { OrdenTarjetas } from './OrdenTarjetas'
import { aEditable, operando, pasoVacio, type ValoresTaller } from './pasos'

const etapas = (robot: string) => ['El caso', 'Enseña', `${robot} prueba`, 'Desafío final', 'Logro']

/** Barra superior del Figma: volver, ceja con la asignatura, título y progreso por etapas. */
function BarraSuperior({ mision, etapa }: { mision: Mision; etapa: number }) {
  const ETAPAS = etapas(useCompanero().nombre)
  const lugar = lugarDe(mision)
  return (
    <header className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div className="flex items-center gap-4">
        <Link to={`/estudiante/lugar/${lugar.clave}`} aria-label={`Volver a ${lugar.nombre}`}
          className="grid size-12 shrink-0 place-items-center rounded-full bg-superficie-2 text-xl hover:bg-borde">←</Link>
        <div className="min-w-0">
          <p className="ceja text-cian">{mision.asignatura.icono} {mision.asignatura.nombre}</p>
          <h1 className="text-2xl font-bold leading-tight sm:text-[26px]">{mision.titulo}</h1>
        </div>
      </div>
      <div className="sm:w-[380px]">
        <ol className="grid grid-cols-5 gap-1.5" aria-label="Etapas de la misión">
          {ETAPAS.map((e, i) => (
            <li key={e} aria-current={i === etapa ? 'step' : undefined} aria-label={`${e}${i < etapa ? ' (lista)' : ''}`}
              className={`h-1.5 rounded-full ${i < etapa ? 'bg-cian' : i === etapa ? 'bg-amarillo' : 'bg-superficie-2'}`} />
          ))}
        </ol>
        <p className="ceja mt-2 text-texto-2">Etapa {etapa + 1} de {ETAPAS.length} · {ETAPAS[etapa]}</p>
      </div>
    </header>
  )
}

const Panel = ({ children, className = '' }: { children: ReactNode; className?: string }) => (
  <section className={`min-w-0 rounded-[24px] border border-borde bg-superficie p-5 sm:p-6 ${className}`}>{children}</section>
)

/** Datos del caso: en cálculo, precio y porcentaje en grande (como E5 del Figma). */
function DatosCaso({ mision, caso }: { mision: Mision; caso: Caso }) {
  return (
    <div className="flex flex-col gap-3">
      <p className="text-[17px] leading-snug">{caso.enunciado}</p>
      {mision.tipoEnsenanza === 'CALCULO' && (
        <div className="grid grid-cols-2 gap-3">
          <div className="rounded-[16px] border border-borde bg-noche/60 p-3.5">
            <p className="ceja text-texto-2">Precio</p>
            <p className="font-titulo text-2xl font-bold text-amarillo">{formatearPesos(caso.precio)}</p>
          </div>
          <div className="rounded-[16px] border border-borde bg-noche/60 p-3.5">
            <p className="ceja text-texto-2">{mision.tipoCalculo === 'DESCUENTO' ? 'Descuento' : 'Recargo'}</p>
            <p className="font-titulo text-2xl font-bold text-coral">{formatearNumero(caso.porcentaje)}%</p>
          </div>
        </div>
      )}
    </div>
  )
}

/**
 * Formulario de respuesta a un caso (inicial o final): un número en cálculo
 * o una secuencia de tarjetas, más un texto (explicación o reflexión).
 */
function FormRespuesta({ mision, caso, textoEtiqueta, textoAyuda, minTexto, maxTexto, boton, alEnviar }: {
  mision: Mision
  caso: Caso
  textoEtiqueta: string
  textoAyuda?: string
  minTexto: number
  maxTexto: number
  boton: string
  alEnviar: (r: RespuestaCaso, texto: string) => Promise<void>
}) {
  const notificar = useNotificar()
  const [orden, setOrden] = useState<number[]>([])
  const [errorOrden, setErrorOrden] = useState<string>()
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<{ respuesta: string; texto: string }>()
  const secuencia = mision.tipoEnsenanza === 'SECUENCIA'

  const enviar = async (d: { respuesta: string; texto: string }) => {
    if (secuencia && orden.length === 0) { setErrorOrden('Elige y ordena al menos una tarjeta.'); return }
    try {
      await alEnviar(secuencia ? { orden } : { respuesta: Number(d.respuesta.replace(',', '.')) }, d.texto)
    } catch (e) {
      if (e instanceof ApiError && e.errores.orden) setErrorOrden(e.errores.orden)
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }

  return (
    <form onSubmit={handleSubmit(enviar)} noValidate className="flex flex-col gap-4">
      {secuencia ? (
        <OrdenTarjetas tarjetas={caso.tarjetas} orden={orden} error={errorOrden}
          alCambiar={(o) => { setOrden(o); setErrorOrden(undefined) }} />
      ) : (
        <Campo etiqueta="Tu respuesta ($)" inputMode="decimal" placeholder="Ej: 9000" error={errors.respuesta?.message}
          {...register('respuesta', { required: 'Escribe tu respuesta.', pattern: { value: /^\d+([.,]\d{1,2})?$/, message: 'Escribe solo números.' } })} />
      )}
      <AreaTexto etiqueta={textoEtiqueta} rows={2} error={errors.texto?.message} ayuda={textoAyuda}
        {...register('texto', {
          required: 'Escribe tu respuesta en palabras.',
          minLength: { value: minTexto, message: `Escribe al menos ${minTexto} caracteres.` },
          maxLength: { value: maxTexto, message: `Máximo ${maxTexto} caracteres.` },
        })} />
      <Boton type="submit" cargando={isSubmitting} className="mt-1 w-full">{boton}</Boton>
    </form>
  )
}

// ------------------------------------------------------------------ Etapa 1 (E5)

function EtapaInicial({ mision, alGuardar }: { mision: Mision; alGuardar: (m: Mision) => void }) {
  const notificar = useNotificar()
  const { nombre } = useCompanero()
  return (
    <div className="grid gap-5 lg:grid-cols-2">
      <Panel className="overflow-hidden p-0 sm:p-0">
        <ArteMision asignatura={mision.asignatura} className="h-48 w-full sm:h-56" />
        <div className="flex flex-col gap-4 p-5 sm:p-6">
          <div className="flex items-start gap-3">
            <Robi animo="sorprendido" className="size-20" />
            <GloboRobi className="flex-1">{personalizar(mision.contexto, nombre)}</GloboRobi>
          </div>
          <DatosCaso mision={mision} caso={mision.casoInicial} />
        </div>
      </Panel>
      <Panel>
        <h2 className="text-2xl font-bold">Antes de enseñar, ¿cómo lo harías tú?</h2>
        <p className="mt-1 text-texto-2">No hay nota: es para que después veas cuánto avanzaste. Solo tu profe puede leer tu respuesta.</p>
        <div className="mt-5">
          <FormRespuesta mision={mision} caso={mision.casoInicial} textoEtiqueta="¿Cómo lo pensaste?" minTexto={5} maxTexto={500}
            boton={`Enseñarle a ${nombre}`}
            alEnviar={async (r, texto) => {
              alGuardar(await estudianteApi.inicial(mision.id, r, texto))
              notificar('exito', `Respuesta guardada. ¡Ahora a enseñarle a ${nombre}!`)
            }} />
        </div>
      </Panel>
    </div>
  )
}

// ------------------------------------------------------------------ Etapas 2 y 3 (E6 + E7)

/** Lo que hizo Robi en el primer caso, como tarjetas verdes (bien) y coral (se confundió). */
function TrazaRobi({ resultado }: { resultado: ResultadoPrueba }) {
  const { nombre } = useCompanero()
  const caso = resultado.casos[0]
  if (!caso) return null
  if (caso.tarjetas.length > 0) {
    return (
      <ol className="flex flex-col gap-2.5">
        {caso.tarjetas.map((t, i) => <TarjetaResultado key={`${t.tarjetaId}-${i}`} t={t} />)}
      </ol>
    )
  }
  return (
    <ol className="flex flex-col gap-2.5">
      {caso.pasos.map((p) => {
        const mal = resultado.pasoConError === p.orden
        return (
          <li key={p.orden} className={`flex items-center gap-3 rounded-[16px] border-2 bg-superficie-2 px-3 py-2.5 ${mal ? 'border-coral' : 'border-borde'}`}>
            <span className={`grid size-8 shrink-0 place-items-center rounded-full font-bold ${mal ? 'bg-coral text-white' : 'bg-violeta'}`}>{mal ? '!' : p.orden}</span>
            <div>
              <p className="ceja text-cian">Paso {p.orden}</p>
              <p className="font-mono text-[15px]">{formatearNumero(p.valorA)} {SIMBOLO[p.operacion]} {formatearNumero(p.valorB)} = {formatearNumero(p.resultado)}</p>
            </div>
          </li>
        )
      })}
      <li className={`flex items-center gap-3 rounded-[16px] border-2 px-3 py-2.5 ${caso.correcto ? 'border-verde bg-verde/10' : 'border-coral bg-coral/10'}`}>
        <span className={`grid size-8 shrink-0 place-items-center rounded-full font-bold ${caso.correcto ? 'bg-verde text-oscuro' : 'bg-coral text-white'}`}>{caso.correcto ? '✓' : '!'}</span>
        <p className="text-[15px]">{caso.error ?? `${nombre} pagaría ${formatearPesos(caso.resultado)}`}</p>
      </li>
    </ol>
  )
}

function TarjetaResultado({ t }: { t: TarjetaTraza }) {
  const ok = t.estado === 'CORRECTO'
  const falta = t.estado === 'FALTA'
  const texto = { CORRECTO: '', FUERA_DE_ORDEN: 'No va aquí', DISTRACTOR: 'Este paso no corresponde', FALTA: 'Me faltó este paso' }[t.estado]
  return (
    <li className={`flex items-center gap-3 rounded-[16px] border-2 px-3 py-2.5 ${ok ? 'border-verde bg-superficie-2' : falta ? 'border-dashed border-amarillo bg-amarillo/5' : 'border-coral bg-coral/10'}`}>
      <span className={`grid size-8 shrink-0 place-items-center rounded-full font-bold ${ok ? 'bg-verde text-oscuro' : falta ? 'bg-amarillo text-oscuro' : 'bg-coral text-white'}`}>{ok ? '✓' : falta ? '?' : '!'}</span>
      <div>
        <p className={`ceja ${ok ? 'text-cian' : falta ? 'text-amarillo' : 'text-coral'}`}>{t.orden ? `Paso ${t.orden}` : 'Falta'}{texto ? ` · ${texto}` : ''}</p>
        <p className="text-[15px]">{t.texto}</p>
      </div>
    </li>
  )
}

function EtapaTaller({ mision, alProbar, alIrAlFinal }: { mision: Mision; alProbar: () => void; alIrAlFinal: () => void }) {
  const notificar = useNotificar()
  const versiones = mision.ensenanza?.versiones ?? []
  const ultima = versiones[versiones.length - 1]
  const secuencia = mision.tipoEnsenanza === 'SECUENCIA'
  const casoPrueba = mision.casosPrueba[0]
  const [resultado, setResultado] = useState<ResultadoPrueba | null>(null)
  const [animo, setAnimo] = useState<Animo>(mision.ensenanza?.estado === 'CORRECTA' ? 'feliz' : 'normal')
  const [verPista, setVerPista] = useState(false)
  const [verTutor, setVerTutor] = useState(false)
  const [orden, setOrden] = useState<number[]>(secuencia && ultima ? ultima.pasos.map((p) => p.tarjetaId!).filter(Boolean) : [])
  const [errorOrden, setErrorOrden] = useState<string>()
  const aprendio = mision.ensenanza?.estado === 'CORRECTA'
  const { nombre } = useCompanero()

  const { control, register, handleSubmit, watch, setValue, setError, reset, formState: { errors, isSubmitting } } = useForm<ValoresTaller>({
    defaultValues: {
      pasos: !secuencia && ultima ? ultima.pasos.map((p) => aEditable(p.operacion!, p.operandoA!, p.operandoB!)) : [pasoVacio()],
      justificacion: '',
    },
  })

  const probar = async (v: ValoresTaller) => {
    if (secuencia && orden.length === 0) { setErrorOrden('Elige y ordena al menos una tarjeta.'); return }
    setAnimo('pensando')
    try {
      const r = await estudianteApi.probar(mision.id, secuencia ? { tarjetas: orden } : {
        pasos: v.pasos.map((p) => ({
          operacion: p.operacion as Exclude<typeof p.operacion, ''>,
          operandoA: operando(p.tipoA, p.numeroA),
          operandoB: operando(p.tipoB, p.numeroB),
        })),
      }, v.justificacion)
      setResultado(r)
      setVerPista(false)
      setAnimo(r.correcta ? 'feliz' : 'confundido')
      notificar(r.correcta ? 'exito' : 'info', r.correcta ? `¡${nombre} lo logró!` : `Versión ${r.version} guardada. Mira lo que hizo ${nombre}.`)
      alProbar()
    } catch (e) {
      setAnimo('confundido')
      if (e instanceof ApiError) {
        if (e.errores.tarjetas) setErrorOrden(e.errores.tarjetas)
        Object.entries(e.errores).forEach(([campo, mensaje]) => {
          const m = campo.match(/^pasos\[(\d+)\]\.operando([AB])$/)
          if (m) setError(`pasos.${Number(m[1])}.tipo${m[2] as 'A' | 'B'}`, { type: 'server', message: mensaje })
        })
      }
      notificar('error', aplicarErroresServidor(e, setError))
    }
  }

  const etiquetas = new Map<number, TarjetaTraza['estado']>()
  resultado?.casos[0]?.tarjetas.forEach((t) => { if (t.orden) etiquetas.set(t.tarjetaId, t.estado) })

  return (
    <div className="grid items-start gap-5 lg:grid-cols-2">
      <Panel>
        <h2 className="text-[22px] font-bold">Tu explicación</h2>
        <p className="mt-1 text-sm text-texto-2">
          {secuencia ? `Elige las tarjetas y ordénalas. ${nombre} las seguirá al pie de la letra.` : `Arma los pasos. ${nombre} sabe sumar, restar, multiplicar y dividir: tú decides con qué datos.`}
        </p>
        <div className="mt-4 rounded-[16px] bg-noche/50 p-4"><DatosCaso mision={mision} caso={casoPrueba} /></div>
        {mision.casosPrueba.length > 1 && (
          <p className="mt-2 text-[13px] text-texto-2">{nombre} también probará tus pasos con {mision.casosPrueba.length - 1} caso{mision.casosPrueba.length > 2 ? 's' : ''} más.</p>
        )}
        <form onSubmit={handleSubmit(probar)} noValidate className="mt-5 flex flex-col gap-4">
          {secuencia
            ? <OrdenTarjetas tarjetas={casoPrueba.tarjetas} orden={orden} error={errorOrden} etiquetas={resultado ? etiquetas : undefined}
                alCambiar={(o) => { setOrden(o); setErrorOrden(undefined) }} />
            : <EditorPasos control={control} register={register} watch={watch} setValue={setValue} errors={errors} pasoConError={resultado?.pasoConError} />}
          <AreaTexto etiqueta="¿Por qué elegiste estos pasos? (opcional)" rows={2} error={errors.justificacion?.message}
            {...register('justificacion', { maxLength: { value: 500, message: 'Máximo 500 caracteres.' } })} />
          <Boton type="submit" cargando={isSubmitting} className="w-full">
            {versiones.length === 0 ? `Probar con ${nombre} ▶️` : 'Corregir y volver a probar'}
          </Boton>
        </form>
      </Panel>

      <div className="flex min-w-0 flex-col gap-5">
        <Panel>
          <div className="flex items-start gap-3" aria-live="polite">
            <Robi animo={animo} className="size-20 sm:size-24" />
            <GloboRobi className="flex-1">
              {resultado ? personalizar(resultado.mensajeRobi, nombre)
                : aprendio ? '¡Ya aprendí! Gracias por enseñarme.'
                : versiones.length > 0 ? 'Te escucho… vuelve a enseñarme cuando quieras.'
                : 'Te escucho… anoto cada paso.'}
            </GloboRobi>
          </div>
          {resultado && <div className="mt-4"><TrazaRobi resultado={resultado} /></div>}
          {resultado && !resultado.correcta && (
            <div className="mt-4 rounded-[18px] border-2 border-coral bg-coral/10 p-4">
              <p className="ceja text-coral">🤔 Me confundí{resultado.pasoConError ? ` en el paso ${resultado.pasoConError}` : ''}</p>
              <p className="mt-1 text-[17px] font-semibold leading-snug">{resultado.preguntaGuia}</p>
              {resultado.patronDetectado && (
                <p className="mt-2 text-[13px] text-texto-2">Patrón: {ETIQUETA_PATRON[resultado.patronDetectado].toLowerCase()} · Solo tu profe lo ve, para ayudarte.</p>
              )}
            </div>
          )}
          <div className="mt-5">
            {verTutor ? <ChatTutor misionId={mision.id} />
              : <Boton className="w-full" onClick={() => setVerTutor(true)}>✨ Pedir ayuda al tutor IA</Boton>}
          </div>
          {mision.recursos.length > 0 && (
            <>
              <Boton variante="secundario" className="mt-3 w-full" onClick={() => setVerPista((v) => !v)} aria-expanded={verPista}>
                {verPista ? 'Ocultar pista' : 'Ver una pista'}
              </Boton>
              {verPista && (
                <ul className="mt-3 flex flex-col gap-3 rounded-[16px] bg-noche/50 p-4">
                  {mision.recursos.map((r, i) => (
                    <li key={i}>
                      <p className="font-semibold text-cian">📘 {r.titulo}</p>
                      {r.tipo === 'TEXTO'
                        ? <p className="text-sm text-texto-2">{r.contenido}</p>
                        : <a href={r.contenido} target="_blank" rel="noopener noreferrer" className="break-all text-sm text-cian underline">{r.contenido}</a>}
                    </li>
                  ))}
                </ul>
              )}
            </>
          )}
        </Panel>

        {aprendio && (
          <Panel className="border-2 border-verde">
            <div className="flex items-center gap-4">
              <RobotCuerpo className="h-28 shrink-0" animacion="bailando" />
              <div>
                <h3 className="text-xl font-bold text-verde">¡{nombre} aprendió gracias a ti!</h3>
                <p className="mt-1 text-texto-2">Ahora demuestra que tú también puedes: resuelve un caso nuevo, sin {nombre}.</p>
              </div>
            </div>
            <Boton variante="exito" className="mt-4 w-full" onClick={alIrAlFinal}>Ir al desafío final →</Boton>
          </Panel>
        )}

        {versiones.length > 0 && (
          <Panel>
            <details>
              <summary className="cursor-pointer font-titulo text-lg font-semibold">Tus versiones ({versiones.length})</summary>
              <p className="mt-1 text-sm text-texto-2">Cada prueba queda guardada. Puedes volver a cualquiera.</p>
              <ul className="mt-3 flex flex-col gap-2">
                {[...versiones].reverse().map((v) => (
                  <li key={v.numero} className="flex items-center justify-between gap-3 rounded-[14px] bg-superficie-2/70 px-3 py-2">
                    <div className="text-sm">
                      <p className="font-semibold">Versión {v.numero} {v.correcta ? <span className="text-verde">✓</span> : <span className="text-coral">✗</span>}</p>
                      <p className="text-texto-2">{v.pasos.length} paso{v.pasos.length === 1 ? '' : 's'}{v.patronDetectado ? ` · ${ETIQUETA_PATRON[v.patronDetectado]}` : ''}</p>
                    </div>
                    <button type="button" className="min-h-11 rounded-full px-3 text-sm font-semibold text-violeta-claro hover:bg-borde"
                      onClick={() => secuencia
                        ? setOrden(v.pasos.map((p) => p.tarjetaId!).filter(Boolean))
                        : reset({ pasos: v.pasos.map((p) => aEditable(p.operacion!, p.operandoA!, p.operandoB!)), justificacion: v.justificacion ?? '' })}>
                      Cargar pasos
                    </button>
                  </li>
                ))}
              </ul>
            </details>
          </Panel>
        )}
      </div>
    </div>
  )
}

// ------------------------------------------------------------------ Etapa 4

function EtapaFinal({ mision, alTerminar }: { mision: Mision; alTerminar: (r: ResultadoFinal) => void }) {
  const notificar = useNotificar()
  const { nombre } = useCompanero()
  return (
    <div className="grid gap-5 lg:grid-cols-2">
      <Panel>
        <p className="ceja text-amarillo">Desafío final</p>
        <h2 className="mt-1 text-2xl font-bold">Ahora sin {nombre}</h2>
        <p className="mt-1 text-texto-2">Resuelve este caso nuevo tú solo o sola. Después de enviarlo ya no se puede cambiar.</p>
        <div className="mt-4 flex items-start gap-3">
          <Robi animo="feliz" className="size-16" />
          <GloboRobi className="flex-1">¡Te toca! Yo miro y aprendo.</GloboRobi>
        </div>
        <div className="mt-4 rounded-[16px] bg-noche/50 p-4"><DatosCaso mision={mision} caso={mision.casoTransferencia} /></div>
      </Panel>
      <Panel>
        <FormRespuesta mision={mision} caso={mision.casoTransferencia} textoEtiqueta={`Reflexión: ¿qué aprendiste al enseñarle a ${nombre}?`}
          textoAyuda={`Por ejemplo: qué error cometía ${nombre} y cómo lo corregiste.`} minTexto={20} maxTexto={800}
          boton="Enviar respuesta final"
          alEnviar={async (r, texto) => {
            const fin = await estudianteApi.transferencia(mision.id, r, texto)
            notificar('exito', 'Misión completada.')
            alTerminar(fin)
          }} />
      </Panel>
    </div>
  )
}

// ------------------------------------------------------------------ Logro (E8)

function Completada({ mision, resultado }: { mision: Mision; resultado: ResultadoFinal | null }) {
  const e = mision.ensenanza!
  const correcta = resultado?.transferenciaCorrecta ?? e.transferenciaCorrecta
  const secuencia = mision.tipoEnsenanza === 'SECUENCIA'
  const textos = new Map(mision.casoTransferencia.tarjetas.map((t) => [t.id, t.texto]))
  const { nombre, tratamiento } = useCompanero()
  const lugar = lugarDe(mision)
  return (
    <div className="mx-auto flex max-w-xl flex-col items-center text-center">
      <Confeti />
      <div className="relative flex items-end justify-center gap-2">
        <span aria-hidden className="absolute bottom-0 h-6 w-48 rounded-[50%] bg-amarillo/20 blur-md" />
        <RobotCuerpo className="relative h-40 sm:h-48" animacion="bailando" />
        <div aria-hidden className="aparece relative mb-6 grid size-20 place-items-center rounded-full bg-gradient-to-br from-amarillo to-coral text-4xl shadow-[0_0_60px_rgb(255_210_63/0.45)]">🏆</div>
      </div>
      <p className="ceja mt-4 text-amarillo">¡Logro desbloqueado!</p>
      <h2 className="mt-1 text-[32px] font-bold leading-tight">{correcta ? `Maestro de ${mision.titulo.toLowerCase()}` : `${nombre} aprendió gracias a ti`}</h2>
      {resultado && <p className="mt-2 text-texto-2">{resultado.mensaje}</p>}

      <div className="mt-6 w-full rounded-[24px] border border-borde bg-superficie p-5 text-left">
        <div className="flex items-center justify-between">
          <p className="font-semibold">Desafío final</p>
          <p className={`font-titulo text-xl font-bold ${correcta ? 'text-verde' : 'text-coral'}`}>{correcta ? 'Correcto ✓' : 'Por mejorar'}</p>
        </div>
        <BarraEnergia valor={correcta ? 100 : 70} className="mt-3" />
        <dl className="mt-4 grid grid-cols-2 gap-3 text-sm">
          <div className="rounded-[14px] bg-superficie-2 p-3"><dt className="text-texto-2">Versiones hasta que {nombre} aprendió</dt><dd className="font-titulo text-xl font-bold">{e.versiones.length}</dd></div>
          <div className="rounded-[14px] bg-superficie-2 p-3"><dt className="text-texto-2">Al inicio</dt><dd className="font-titulo text-xl font-bold">{(resultado?.inicialCorrecta ?? false) ? 'Bien ✓' : 'Aún no ✗'}</dd></div>
        </dl>
        {!secuencia ? (
          <p className="mt-3 text-sm text-texto-2">Respondiste <strong className="text-white">{formatearPesos(e.respuestaTransferencia)}</strong> · Respuesta correcta <strong className="text-white">{formatearPesos(resultado?.resultadoCorrecto ?? e.resultadoTransferencia)}</strong></p>
        ) : (
          <div className="mt-3 grid gap-3 text-sm sm:grid-cols-2">
            <div><p className="ceja text-texto-2">Tu orden</p><ol className="mt-1 list-decimal pl-5">{e.ordenTransferencia.map((id) => <li key={id}>{textos.get(id)}</li>)}</ol></div>
            {e.ordenCorrectoTransferencia && <div><p className="ceja text-texto-2">Orden correcto</p><ol className="mt-1 list-decimal pl-5">{e.ordenCorrectoTransferencia.map((t) => <li key={t}>{t}</li>)}</ol></div>}
          </div>
        )}
      </div>

      {e.reflexion && (
        <div className="mt-4 w-full text-left">
          <p className="text-[13px] font-semibold text-texto-2">Tu reflexión</p>
          <p className="mt-1 rounded-[14px] border-2 border-violeta bg-superficie-2 px-4 py-3">{e.reflexion}</p>
        </div>
      )}
      <div className="mt-5 flex w-full items-start gap-3 text-left">
        <Robi animo="orgulloso" className="size-16" />
        <GloboRobi className="flex-1">¡Gracias por enseñarme! Ahora lo puedo hacer {tratamiento === 'ELLA' ? 'sola' : 'solo'}.</GloboRobi>
      </div>
      <BotonLink to={`/estudiante/lugar/${lugar.clave}`} variante="exito" className="mt-8 w-full">Volver a {lugar.nombre}</BotonLink>
      <BotonLink to="/estudiante" variante="secundario" className="mt-3 w-full">🗺️ Ir al mapa</BotonLink>
    </div>
  )
}

/** E5–E8: la misión de punta a punta para el estudiante. */
export default function MisionEstudiante() {
  const id = Number(useParams().id)
  const { datos: mision, setDatos, error, cargando, recargar } = useCarga(() => estudianteApi.mision(id), [id])
  const [enFinal, setEnFinal] = useState(false)
  const [resultadoFinal, setResultadoFinal] = useState<ResultadoFinal | null>(null)

  if (cargando && !mision) return <Cargando />
  if (error || !mision) return <ErrorCarga error={error!} reintentar={recargar} />

  const estado = mision.ensenanza?.estado
  const versiones = mision.ensenanza?.versiones.length ?? 0
  const fase = !mision.ensenanza ? 'inicial' : estado === 'COMPLETADA' ? 'logro' : enFinal && estado === 'CORRECTA' ? 'final' : 'taller'
  const etapa = { inicial: 0, taller: versiones === 0 ? 1 : 2, final: 3, logro: 4 }[fase]

  return (
    <div className="mx-auto flex max-w-[1200px] flex-col gap-6 px-4 py-6 sm:px-6 lg:px-10 lg:py-8">
      <BarraSuperior mision={mision} etapa={etapa} />
      {fase === 'inicial' && <EtapaInicial mision={mision} alGuardar={setDatos} />}
      {fase === 'taller' && <EtapaTaller mision={mision} alProbar={recargar} alIrAlFinal={() => setEnFinal(true)} />}
      {fase === 'final' && <EtapaFinal mision={mision} alTerminar={(r) => { setResultadoFinal(r); recargar() }} />}
      {fase === 'logro' && <Completada mision={mision} resultado={resultadoFinal} />}
    </div>
  )
}
