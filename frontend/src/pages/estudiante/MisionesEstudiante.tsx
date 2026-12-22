import { useState } from 'react'
import { Link } from 'react-router-dom'
import { estudianteApi } from '../../api/servicios'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio } from '../../components/ui'
import { useCarga } from '../../utils/useCarga'
import { ArteMision, ESTADO_MISION } from './comun'

/** Todas las misiones del estudiante, con filtro por asignatura. */
export default function MisionesEstudiante() {
  const { datos, error, cargando, recargar } = useCarga(estudianteApi.misiones, [])
  const [filtro, setFiltro] = useState<string>('')
  const misiones = datos?.contenido ?? []
  const asignaturas = [...new Map(misiones.map((m) => [m.asignatura.codigo, m.asignatura])).values()]
  const visibles = filtro ? misiones.filter((m) => m.asignatura.codigo === filtro) : misiones

  return (
    <div className="mx-auto max-w-6xl px-4 py-8 sm:px-6 lg:px-10">
      <p className="ceja text-cian">Tus misiones</p>
      <h1 className="mt-1 text-[32px] font-bold leading-tight">Todo lo que puedes enseñarle a Robi</h1>
      <p className="mt-1 text-texto-2">Robi aprende de todo: números, colores, deportes, bailes y ciencia.</p>

      {asignaturas.length > 1 && (
        <div role="group" aria-label="Filtrar por asignatura" className="mt-5 flex flex-wrap gap-2">
          <button onClick={() => setFiltro('')} aria-pressed={filtro === ''}
            className={`min-h-11 rounded-full px-4 text-sm font-semibold transition ${filtro === '' ? 'bg-violeta text-white' : 'border border-borde bg-superficie text-texto-2 hover:text-white'}`}>
            Todas ({misiones.length})
          </button>
          {asignaturas.map((a) => (
            <button key={a.codigo} onClick={() => setFiltro(a.codigo)} aria-pressed={filtro === a.codigo}
              className={`min-h-11 rounded-full px-4 text-sm font-semibold transition ${filtro === a.codigo ? 'bg-violeta text-white' : 'border border-borde bg-superficie text-texto-2 hover:text-white'}`}>
              <span aria-hidden>{a.icono}</span> {a.nombre}
            </button>
          ))}
        </div>
      )}

      <div className="mt-6">
        {cargando ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : visibles.length === 0 ? (
          <EstadoVacio titulo="Aún no hay misiones">Tu profesor o profesora todavía no ha publicado misiones para tu curso.</EstadoVacio>
        ) : (
          <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {visibles.map((m) => (
              <li key={m.id}>
                <Link to={`/estudiante/misiones/${m.id}`}
                  className="group flex h-full flex-col overflow-hidden rounded-[24px] border border-borde bg-superficie transition hover:-translate-y-0.5 hover:border-violeta">
                  <ArteMision asignatura={m.asignatura} className="h-32 w-full" />
                  <div className="flex flex-1 flex-col gap-2 p-5">
                    <div className="flex items-center justify-between gap-2">
                      <span className="ceja" style={{ color: m.asignatura.color }}>{m.asignatura.icono} {m.asignatura.nombre}</span>
                      <span className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-semibold ${ESTADO_MISION[m.miEstado].clase}`}>{ESTADO_MISION[m.miEstado].texto}</span>
                    </div>
                    <h2 className="text-xl font-semibold leading-tight">{m.titulo}</h2>
                    <p className="text-sm text-texto-2">{m.objetivo}</p>
                    <span className="mt-auto pt-2 font-titulo font-semibold text-cian group-hover:underline">
                      {m.miEstado === 'NO_INICIADA' ? 'Jugar misión →' : m.miEstado === 'COMPLETADA' ? 'Ver mi logro →' : 'Continuar →'}
                    </span>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
