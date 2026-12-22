import { useState, type ReactNode } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import type { DesafioDetalle, MisionDetalle } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { ModalConfirmar } from '../../components/ModalConfirmar'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, BotonLink, Cargando, ChipEstado, Tarjeta } from '../../components/ui'
import { formatearFecha, formatearNumero, formatearPesos } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { AsignaturaTexto, PreviaEstudiante } from './comunDocente'
import { ResumenCurso } from './ResumenCurso'
import { TrazasMision } from './TrazasMision'

const ETIQUETA_CASO = { INICIAL: 'Caso inicial', PRUEBA: 'Caso de prueba', TRANSFERENCIA: 'Caso de transferencia' }

const Fila = ({ etiqueta, children }: { etiqueta: string; children: ReactNode }) => (
  <div className="grid gap-1 border-t border-docente-borde py-3.5 first:border-t-0 sm:grid-cols-[180px_1fr] sm:gap-4">
    <dt className="ceja pt-0.5 text-oscuro-2">{etiqueta}</dt>
    <dd className="text-[15px]">{children}</dd>
  </div>
)

/** Solución de un caso: el resultado (cálculo) o el orden correcto de las tarjetas (secuencia). */
function SolucionCaso({ d }: { d: DesafioDetalle }) {
  if (d.tarjetas.length === 0) {
    return (
      <div className="grid gap-2 sm:grid-cols-[1fr_auto] sm:items-center">
        <p className="text-sm text-oscuro-2">{formatearPesos(d.precio)} · {formatearNumero(d.porcentaje)} %</p>
        <div className="rounded-[12px] bg-white px-3 py-2 sm:text-right">
          <p className="text-xs text-oscuro-2">Resultado esperado</p>
          <p className="font-titulo text-xl font-bold text-[#0B6B63]">{formatearPesos(d.resultadoEsperado)}</p>
        </div>
      </div>
    )
  }
  const validas = d.tarjetas.filter((t) => t.ordenCorrecto != null).sort((a, b) => a.ordenCorrecto! - b.ordenCorrecto!)
  const distractores = d.tarjetas.filter((t) => t.ordenCorrecto == null)
  return (
    <div className="flex flex-col gap-2">
      <ol className="flex flex-col gap-1.5">
        {validas.map((t) => (
          <li key={t.id} className="flex items-center gap-2.5 text-sm">
            <span className="grid size-7 shrink-0 place-items-center rounded-full bg-violeta-suave font-titulo text-xs font-bold text-violeta">{t.ordenCorrecto}</span>{t.texto}
          </li>
        ))}
      </ol>
      {distractores.length > 0 && (
        <p className="flex flex-wrap items-center gap-1.5 text-sm text-oscuro-2">
          <span className="ceja text-[#C21F45]">Distractores:</span>
          {distractores.map((t) => <span key={t.id} className="rounded-full bg-coral-suave px-2.5 py-0.5 text-[13px] text-[#9E1736]">{t.texto}</span>)}
        </p>
      )}
    </div>
  )
}

/** D4: detalle completo de la misión, acciones de estado, eliminación con confirmación y resumen del curso. */
export default function DetalleMision() {
  const id = Number(useParams().id)
  const navegar = useNavigate()
  const notificar = useNotificar()
  const { datos: m, setDatos, error, cargando, recargar } = useCarga(() => docenteApi.obtener(id), [id])
  const [pestana, setPestana] = useState<'detalle' | 'resumen' | 'pruebas'>('detalle')
  const [confirmar, setConfirmar] = useState(false)
  const [ocupado, setOcupado] = useState<string | null>(null)

  if (cargando && !m) return <Cargando />
  if (error || !m) return <ErrorCarga error={error!} reintentar={recargar} />

  const accion = async (nombre: string, fn: () => Promise<MisionDetalle>, mensaje: string) => {
    setOcupado(nombre)
    try {
      setDatos(await fn())
      notificar('exito', mensaje)
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setOcupado(null)
    }
  }

  const eliminar = async () => {
    setOcupado('eliminar')
    try {
      await docenteApi.eliminar(id)
      notificar('exito', `«${m.titulo}» se movió a la Papelera.`)
      navegar('/docente/misiones')
    } catch (e) {
      notificar('error', (e as Error).message)
      setOcupado(null)
    }
  }

  const secuencia = m.tipoEnsenanza === 'SECUENCIA'
  const inicial = m.desafios.find((d) => d.tipo === 'INICIAL')

  return (
    <div className="flex flex-col gap-6">
      <div>
        <Link to="/docente/misiones" className="text-sm font-semibold text-violeta">← Misiones</Link>
        <div className="mt-3 flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <p className="ceja text-violeta">Detalle de misión</p>
            <h1 className="text-[32px] font-bold leading-tight">{m.titulo}</h1>
          </div>
          <div className="flex flex-wrap gap-2">
            <Boton variante="secundario" className="border-coral! text-[#C21F45]! hover:bg-coral-suave!" onClick={() => setConfirmar(true)}>Eliminar</Boton>
            <BotonLink to={`/docente/misiones/${id}/editar`}>Editar misión</BotonLink>
          </div>
        </div>
      </div>

      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div role="tablist" aria-label="Secciones de la misión" className="flex gap-1 rounded-full border border-docente-borde bg-white p-1 sm:self-start">
          {(['detalle', 'resumen', 'pruebas'] as const).map((p) => (
            <button key={p} role="tab" aria-selected={pestana === p} onClick={() => setPestana(p)}
              className={`min-h-11 flex-1 rounded-full px-5 text-sm font-semibold sm:flex-none ${pestana === p ? 'bg-violeta text-white' : 'text-oscuro-2 hover:bg-docente-fondo'}`}>
              {{ detalle: 'Detalle', resumen: 'Avance', pruebas: 'Pruebas' }[p]}
            </button>
          ))}
        </div>
        <div className="flex flex-wrap gap-2">
          {m.estado !== 'PUBLICADA' && (
            <Boton variante="exito" cargando={ocupado === 'publicar'} onClick={() => accion('publicar', () => docenteApi.publicar(id), 'Misión publicada: tus estudiantes ya la ven.')}>Publicar</Boton>
          )}
          {m.estado === 'PUBLICADA' && (
            <Boton variante="secundario" cargando={ocupado === 'archivar'} onClick={() => accion('archivar', () => docenteApi.archivar(id), 'Misión archivada.')}>Archivar</Boton>
          )}
          {m.estado !== 'BORRADOR' && !m.tieneEnsenanzas && (
            <Boton variante="fantasma" cargando={ocupado === 'borrador'} onClick={() => accion('borrador', () => docenteApi.borrador(id), 'La misión volvió a borrador.')}>Volver a borrador</Boton>
          )}
        </div>
      </div>

      {pestana === 'resumen' ? <ResumenCurso misionId={id} /> : pestana === 'pruebas' ? <TrazasMision misionId={id} /> : (
        <div className="grid items-start gap-6 xl:grid-cols-[1fr_340px]">
          <div className="flex min-w-0 flex-col gap-6">
            <Tarjeta>
              <dl>
                <Fila etiqueta="Estado"><ChipEstado estado={m.estado} /></Fila>
                <Fila etiqueta="Curso">{m.curso} · {m.estudiantesCurso} estudiantes</Fila>
                <Fila etiqueta="Asignatura"><AsignaturaTexto asignatura={m.asignatura} /> <span className="text-oscuro-2">· {m.codigoOA}</span></Fila>
                <Fila etiqueta="Cómo enseña">{secuencia ? '🧩 Ordenar pasos' : `🧮 Cálculo paso a paso (${m.tipoCalculo === 'DESCUENTO' ? 'descuento' : 'aumento'})`}</Fila>
                <Fila etiqueta="Objetivo">{m.objetivo}</Fila>
                <Fila etiqueta="Desafíos">{m.desafios.length} casos · {m.desafios.filter((d) => d.tipo === 'PRUEBA').length} de prueba</Fila>
                <Fila etiqueta="Patrones de error">
                  {m.patrones.length === 0 ? <span className="text-oscuro-2">Sin patrones. Agrega al menos uno para poder publicar.</span> : (
                    <ul className="flex flex-col gap-2">
                      {m.patrones.map((p) => (
                        <li key={p.tipo}><p className="font-semibold">{p.descripcion}</p><p className="text-sm text-oscuro-2">«{p.preguntaGuia}»</p></li>
                      ))}
                    </ul>
                  )}
                </Fila>
                <Fila etiqueta="Creada">{formatearFecha(m.creadoEn)} <span className="text-oscuro-2">· {m.creadoPor}</span></Fila>
                <Fila etiqueta="Última edición">{formatearFecha(m.actualizadoEn)} <span className="text-oscuro-2">· {m.actualizadoPor}</span></Fila>
              </dl>
              <div className="mt-3 rounded-[16px] bg-docente-fondo p-4">
                <p className="ceja text-violeta">Contexto de la misión</p>
                <p className="mt-1 whitespace-pre-line text-[15px]">{m.contexto}</p>
              </div>
            </Tarjeta>

            <Tarjeta>
              <h2 className="text-xl font-semibold">{secuencia ? 'Casos y orden correcto' : 'Casos y solución validada'}</h2>
              <p className="text-sm text-oscuro-2">
                {secuencia ? 'El estudiante ve las tarjetas barajadas; el orden correcto nunca se le envía antes de terminar.'
                  : 'El resultado esperado lo calcula el sistema y nunca se envía al estudiante antes de terminar.'}
              </p>
              <ul className="mt-4 flex flex-col gap-3">
                {m.desafios.map((d) => (
                  <li key={d.id} className="flex flex-col gap-2 rounded-[16px] bg-docente-fondo p-4">
                    <p className="ceja text-violeta">{ETIQUETA_CASO[d.tipo]}</p>
                    <p>{d.enunciado}</p>
                    <SolucionCaso d={d} />
                  </li>
                ))}
              </ul>
            </Tarjeta>

            {m.recursos.length > 0 && (
              <Tarjeta>
                <h2 className="text-xl font-semibold">Pistas para el estudiante</h2>
                <ul className="mt-3 flex flex-col gap-3">
                  {m.recursos.map((r, i) => (
                    <li key={i}><p className="text-sm font-semibold">{r.titulo}</p><p className="break-words text-sm text-oscuro-2">{r.contenido}</p></li>
                  ))}
                </ul>
              </Tarjeta>
            )}
          </div>

          <aside className="xl:sticky xl:top-8">
            <PreviaEstudiante titulo={m.titulo} contexto={m.contexto} asignatura={m.asignatura}>
              {!secuencia && inicial && (
                <div className="grid grid-cols-2 gap-2 text-sm">
                  <div className="rounded-[14px] bg-noche/60 p-3"><p className="ceja text-texto-2">Precio</p><p className="font-titulo text-lg font-bold text-amarillo">{formatearPesos(inicial.precio)}</p></div>
                  <div className="rounded-[14px] bg-noche/60 p-3"><p className="ceja text-texto-2">{m.tipoCalculo === 'DESCUENTO' ? 'Descuento' : 'Recargo'}</p><p className="font-titulo text-lg font-bold text-coral">{formatearNumero(inicial.porcentaje)}%</p></div>
                </div>
              )}
            </PreviaEstudiante>
          </aside>
        </div>
      )}

      <ModalConfirmar abierto={confirmar} titulo={`¿Eliminar «${m.titulo}»?`} textoConfirmar="Sí, mover a la Papelera"
        cargando={ocupado === 'eliminar'} alConfirmar={eliminar} alCancelar={() => setConfirmar(false)}>
        <p>Tus estudiantes ya no podrán verla. Podrás restaurarla desde la Papelera cuando quieras.</p>
      </ModalConfirmar>
    </div>
  )
}
