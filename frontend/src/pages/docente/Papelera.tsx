import { useState } from 'react'
import { docenteApi } from '../../api/servicios'
import type { Pagina } from '../../api/tipos'
import { ErrorCarga } from '../../components/ErrorCarga'
import { useNotificar } from '../../components/Notificaciones'
import { Boton, Cargando, EstadoVacio, Paginacion, Tarjeta } from '../../components/ui'
import { formatearFecha } from '../../utils/formato'
import { useCarga } from '../../utils/useCarga'
import { Encabezado, Pestanas } from './comunDocente'

interface Fila { id: number; titulo: string; detalle: string; fecha: string | null }
type Clase = 'misiones' | 'cursos' | 'apuntes'

const convertir = <T,>(p: Pagina<T>, fila: (t: T) => Fila): Pagina<Fila> => ({ ...p, contenido: p.contenido.map(fila) })

const FUENTE: Record<Clase, { cargar: (p: number) => Promise<Pagina<Fila>>; restaurar: (id: number) => Promise<unknown> }> = {
  misiones: {
    cargar: async (p) => convertir(await docenteApi.papelera(p), (m) => ({ id: m.id, titulo: m.titulo, detalle: `${m.asignatura.icono} ${m.asignatura.nombre} · ${m.curso}`, fecha: m.eliminadaEn })),
    restaurar: docenteApi.restaurar,
  },
  cursos: {
    cargar: async (p) => convertir(await docenteApi.papeleraCursos(p), (c) => ({ id: c.id, titulo: c.nombre, detalle: `${c.anio} · ${c.estudiantes} estudiantes`, fecha: c.eliminadoEn })),
    restaurar: docenteApi.restaurarCurso,
  },
  apuntes: {
    cargar: async (p) => convertir(await docenteApi.papeleraApuntes(p), (a) => ({ id: a.id, titulo: a.titulo, detalle: `${a.asignatura.icono} ${a.asignatura.nombre} · cuaderno de ${a.estudiante}`, fecha: a.eliminadoEn })),
    restaurar: docenteApi.restaurarApunte,
  },
}
const PESTANAS = [{ valor: 'misiones', texto: 'Misiones' }, { valor: 'cursos', texto: 'Cursos' }, { valor: 'apuntes', texto: 'Apuntes' }] as const

/** Elementos eliminados lógicamente, con opción de restaurar. */
export default function Papelera() {
  const notificar = useNotificar()
  const [clase, setClase] = useState<Clase>('misiones')
  const [pagina, setPagina] = useState(0)
  const [restaurando, setRestaurando] = useState<number | null>(null)
  const { datos, error, cargando, recargar } = useCarga(() => FUENTE[clase].cargar(pagina), [clase, pagina])

  const restaurar = async (f: Fila) => {
    setRestaurando(f.id)
    try {
      await FUENTE[clase].restaurar(f.id)
      notificar('exito', `«${f.titulo}» volvió a su lugar.`)
      recargar()
    } catch (e) {
      notificar('error', (e as Error).message)
    } finally {
      setRestaurando(null)
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <Encabezado ceja="Papelera" titulo="Lo que eliminaste" texto="Nada se borra para siempre: puedes restaurarlo cuando quieras." />
      <Pestanas opciones={PESTANAS} valor={clase} alCambiar={(c) => { setClase(c); setPagina(0) }} etiqueta="Tipo de elemento" />
      {cargando ? <Cargando /> : error ? <ErrorCarga error={error} reintentar={recargar} /> : datos && (
        datos.contenido.length === 0 ? <EstadoVacio titulo="No hay nada aquí" /> : (
          <>
            <ul className="flex flex-col gap-3">
              {datos.contenido.map((f) => (
                <li key={f.id}>
                  <Tarjeta className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                    <div className="min-w-0">
                      <p className="break-words font-titulo text-lg font-semibold">{f.titulo}</p>
                      <p className="text-sm text-oscuro-2">{f.detalle} · eliminado el {formatearFecha(f.fecha)}</p>
                    </div>
                    <Boton variante="secundario" cargando={restaurando === f.id} onClick={() => restaurar(f)}>Restaurar</Boton>
                  </Tarjeta>
                </li>
              ))}
            </ul>
            <Paginacion pagina={datos.pagina} totalPaginas={datos.totalPaginas} alCambiar={setPagina} />
          </>
        )
      )}
    </div>
  )
}
