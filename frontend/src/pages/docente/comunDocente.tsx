import type { ReactNode } from 'react'
import type { Asignatura, PanelDocente } from '../../api/tipos'
import { useNotificar } from '../../components/Notificaciones'
import { BarraProgreso, Tarjeta } from '../../components/ui'
import { GloboRobi, Robi } from '../../robi/Robi'
import { ArteMision } from '../estudiante/comun'

const COLORES = ['bg-coral', 'bg-violeta', 'bg-cian', 'bg-amarillo', 'bg-violeta-claro']

/** Chip de asignatura para las vistas claras del docente (punto con el color de la asignatura). */
export function AsignaturaTexto({ asignatura }: { asignatura: { nombre: string; color: string; icono: string } }) {
  return (
    <span className="inline-flex items-center gap-1.5 whitespace-nowrap">
      <span aria-hidden className="size-2.5 rounded-full" style={{ backgroundColor: asignatura.color }} />
      {asignatura.nombre}
    </span>
  )
}

/** «Patrones de error del curso» del Figma: barras por patrón más los que no se equivocaron. */
export function PatronesCurso({ datos }: { datos: PanelDocente }) {
  const total = Math.max(1, datos.patrones.reduce((s, p) => s + p.estudiantes, 0) + datos.estudiantesSinErrores)
  const mayor = datos.patrones[0]
  return (
    <Tarjeta className="flex flex-col gap-4">
      <div>
        <h2 className="text-xl font-semibold">Patrones de error del curso</h2>
        <p className="text-sm text-oscuro-2">Estudiantes cuyo Robi cayó en cada error (solo tú lo ves).</p>
      </div>
      {datos.patrones.length === 0 && <p className="text-sm text-oscuro-2">Todavía no hay errores registrados.</p>}
      <ul className="flex flex-col gap-3.5">
        {datos.patrones.map((p, i) => (
          <li key={p.tipo}>
            <div className="mb-1.5 flex justify-between gap-3 text-sm"><span>{p.descripcion}</span><strong>{p.estudiantes}</strong></div>
            <BarraProgreso valor={(p.estudiantes / total) * 100} etiqueta={p.descripcion} color={COLORES[i % COLORES.length]} fondo="bg-docente-fondo" />
          </li>
        ))}
        <li>
          <div className="mb-1.5 flex justify-between gap-3 text-sm"><span>Sin errores</span><strong>{datos.estudiantesSinErrores}</strong></div>
          <BarraProgreso valor={(datos.estudiantesSinErrores / total) * 100} etiqueta="Sin errores" color="bg-verde" fondo="bg-docente-fondo" />
        </li>
      </ul>
      {mayor && (
        <div className="rounded-[16px] bg-violeta-suave p-4 text-sm">
          <p className="ceja text-violeta">💡 Sugerencia</p>
          <p className="mt-1 text-oscuro">El error más común es «{mayor.descripcion.toLowerCase()}». Repásalo en la próxima clase con un ejemplo en la pizarra antes de la siguiente misión.</p>
        </div>
      )}
    </Tarjeta>
  )
}

/** Indicador de la metodología: acierto inicial vs. transferencia (requisito de la pauta). */
export function IndicadorMetodologia({ datos }: { datos: PanelDocente }) {
  return (
    <Tarjeta className="flex flex-col gap-4">
      <div>
        <h2 className="text-xl font-semibold">Indicador de la metodología</h2>
        <p className="text-sm text-oscuro-2">Acierto antes de enseñar (caso inicial) y después de enseñarle a Robi (caso final).</p>
      </div>
      {[['Antes de enseñar', datos.aciertoInicial, 'bg-coral'], ['Después de enseñar', datos.aciertoTransferencia, 'bg-verde']].map(([e, v, c]) => (
        <div key={e as string}>
          <div className="mb-1.5 flex justify-between text-sm"><span>{e}</span><strong>{v} %</strong></div>
          <BarraProgreso valor={v as number} etiqueta={e as string} color={c as string} fondo="bg-docente-fondo" />
        </div>
      ))}
      <div className="flex flex-wrap items-baseline gap-x-6 gap-y-1 border-t border-docente-borde pt-3 text-sm">
        <span>Ganancia <strong className="font-titulo text-2xl text-violeta">{datos.ganancia > 0 ? '+' : ''}{datos.ganancia}</strong> pts.</span>
        <span className="text-oscuro-2">{datos.ensenanzas} enseñanzas · {datos.completadas} completadas</span>
      </div>
    </Tarjeta>
  )
}

/** Código de inscripción que se copia al tocarlo. */
export function BotonCodigo({ codigo }: { codigo: string }) {
  const notificar = useNotificar()
  const copiar = async () => {
    try {
      await navigator.clipboard.writeText(codigo)
      notificar('exito', `Código ${codigo} copiado.`)
    } catch {
      notificar('info', `El código es ${codigo}.`)
    }
  }
  return (
    <button type="button" onClick={copiar} aria-label={`Copiar código ${codigo}`}
      className="min-h-11 self-start whitespace-nowrap rounded-full bg-violeta-suave px-4 font-mono text-sm font-semibold text-violeta-oscuro hover:brightness-95">{codigo} ⧉</button>
  )
}

/** Título de página del docente con su acción principal. */
export function Encabezado({ ceja, titulo, texto, children }: { ceja: string; titulo: string; texto?: string; children?: ReactNode }) {
  return (
    <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div className="min-w-0">
        <p className="ceja text-violeta">{ceja}</p>
        <h1 className="break-words text-[28px] font-bold leading-tight sm:text-[32px]">{titulo}</h1>
        {texto && <p className="mt-1 text-oscuro-2">{texto}</p>}
      </div>
      {children && <div className="shrink-0">{children}</div>}
    </div>
  )
}

/** Botones de filtro en píldora. */
export function Pestanas<T extends string>({ opciones, valor, alCambiar, etiqueta }: {
  opciones: readonly { valor: T; texto: string }[]
  valor: T
  alCambiar: (v: T) => void
  etiqueta: string
}) {
  return (
    <div role="group" aria-label={etiqueta} className="flex flex-wrap gap-2">
      {opciones.map((o) => (
        <button key={o.valor} type="button" aria-pressed={o.valor === valor} onClick={() => alCambiar(o.valor)}
          className={`min-h-11 rounded-full px-4 text-sm font-semibold transition ${o.valor === valor ? 'bg-violeta text-white shadow-brillo' : 'border border-docente-borde bg-white text-oscuro-2 hover:border-violeta'}`}>{o.texto}</button>
      ))}
    </div>
  )
}

/** Códigos de curso para compartir con los estudiantes. */
export function CodigosCurso({ datos }: { datos: PanelDocente }) {
  return (
    <Tarjeta className="flex flex-col gap-3">
      <div>
        <h2 className="text-xl font-semibold">Mis cursos</h2>
        <p className="text-sm text-oscuro-2">Comparte el código para que tus estudiantes se registren.</p>
      </div>
      <ul className="flex flex-col gap-2.5">
        {datos.cursos.map((c) => (
          <li key={c.id} className="flex items-center justify-between gap-3 rounded-[14px] bg-docente-fondo px-4 py-3">
            <div>
              <p className="font-semibold">{c.nombre}</p>
              <p className="text-sm text-oscuro-2">{c.estudiantes} estudiante{c.estudiantes === 1 ? '' : 's'}</p>
            </div>
            <BotonCodigo codigo={c.codigo} />
          </li>
        ))}
      </ul>
    </Tarjeta>
  )
}

/** Vista previa oscura del Figma: así verá la misión el estudiante. */
export function PreviaEstudiante({ titulo, contexto, asignatura, children }: {
  titulo: string
  contexto: string
  asignatura?: Asignatura
  children?: ReactNode
}) {
  return (
    <div data-tema="oscuro" className="overflow-hidden rounded-[24px] bg-noche text-white shadow-suave">
      <p className="ceja px-5 pt-4 text-texto-2">Así lo verá el estudiante</p>
      <div className="p-4">
        <div className="overflow-hidden rounded-[20px] border border-borde bg-superficie">
          {asignatura && <ArteMision asignatura={asignatura} className="h-36 w-full" />}
          <div className="flex flex-col gap-3 p-4">
            {asignatura && <p className="ceja text-cian">{asignatura.icono} {asignatura.nombre}</p>}
            <h3 className="font-titulo text-xl font-bold leading-tight">{titulo || 'Título de la misión'}</h3>
            <div className="flex items-start gap-2">
              <Robi className="size-14" />
              <GloboRobi className="flex-1 text-sm">{contexto || 'Aquí aparecerá la historia: dónde está Robi y qué necesita aprender.'}</GloboRobi>
            </div>
            {children}
            <span className="mt-1 grid min-h-11 place-items-center rounded-full bg-violeta font-titulo font-semibold shadow-brillo">Enseñarle a Robi</span>
          </div>
        </div>
      </div>
    </div>
  )
}
