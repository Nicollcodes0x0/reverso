import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { docenteApi } from '../../api/servicios'
import { Buscador } from '../../components/Buscador'
import { ErrorCarga } from '../../components/ErrorCarga'
import { Cargando, EstadoVacio, Paginacion, Tarjeta } from '../../components/ui'
import { formatearFecha } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { BotonCodigo, Encabezado } from './comunDocente'

/** D7b: un curso con sus estudiantes. */
export default function DetalleCurso() {
  const id = Number(useParams().id)
  const [q, setQ] = useState('')
  const [pagina, setPagina] = useState(0)
  const curso = useCarga(() => docenteApi.curso(id), [id])
  const lista = useCarga(() => docenteApi.estudiantes({ cursoId: id, q, page: pagina, size: 10 }), [id, q, pagina])
  if (curso.error) return <ErrorCarga error={curso.error} reintentar={curso.recargar} />
  const c = curso.datos
  if (!c) return <Cargando />
  return (
    <div className="flex flex-col gap-6">
      <Link to="/docente/cursos" className="text-sm font-semibold text-violeta">← Cursos</Link>
      <Encabezado ceja={`Curso ${c.anio}`} titulo={c.nombre} texto={`${c.estudiantes} estudiante${c.estudiantes === 1 ? '' : 's'}`}>
        <BotonCodigo codigo={c.codigo} />
      </Encabezado>
      <Tarjeta className="flex flex-col gap-4">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <h2 className="text-xl font-semibold">Estudiantes</h2>
          <Buscador etiqueta="Buscar estudiante" valor={q} alBuscar={(t) => { setQ(t); setPagina(0) }} />
        </div>
        {lista.error ? <ErrorCarga error={lista.error} reintentar={lista.recargar} /> : !lista.datos ? <Cargando /> : lista.datos.contenido.length === 0
          ? <EstadoVacio titulo="Sin estudiantes">Comparte el código {c.codigo} para que se registren.</EstadoVacio>
          : (
            <ul className="divide-y divide-docente-borde">
              {lista.datos.contenido.map((e) => (
                <li key={e.id} className="flex flex-wrap items-center justify-between gap-2 py-3">
                  <span className="flex items-center gap-3">
                    <span aria-hidden className="grid size-10 place-items-center rounded-full bg-violeta-suave font-titulo font-bold text-violeta">{e.nombre.charAt(0)}</span>
                    <span className="font-semibold">{e.nombre}</span>
                  </span>
                  <Link to={`/docente/cuadernos?q=${encodeURIComponent(e.nombre)}`} className="grid min-h-11 place-items-center rounded-full px-3 text-sm font-semibold text-violeta hover:bg-violeta-suave">Ver cuaderno →</Link>
                </li>
              ))}
            </ul>
          )}
        {lista.datos && <Paginacion pagina={lista.datos.pagina} totalPaginas={lista.datos.totalPaginas} alCambiar={setPagina} />}
      </Tarjeta>
      <p className="text-sm text-oscuro-2">Creado el {formatearFecha(c.creadoEn)} por {c.creadoPor} · Última edición {formatearFecha(c.actualizadoEn)} por {c.actualizadoPor}</p>
    </div>
  )
}
