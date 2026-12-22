// Una función por endpoint del backend. Los componentes nunca llaman a fetch directamente.
import { api, json } from './cliente'
import type {
  Asignatura, AuthResponse, Curso, EstadoMision, MisionDetalle, MisionDisponible, MisionEstudiante, MisionForm,
  MisionResumen, Pagina, PanelDocente, PasoForm, PatronCatalogo, ResultadoFinal, ResultadoPrueba,
  PerfilEstudiante, ResumenMision, Rol, Companero, Tratamiento, CursoDetalle, CursoForm, EstudianteCurso, Apunte,
  ApunteForm, TipoApunte, RegistroCambio, TipoRecursoAuditado, EstadoIA, Conversacion, BorradorMision,
  BorradorMisionRequest, Traza,
} from './tipos'

export const authApi = {
  login: (email: string, password: string) =>
    api<AuthResponse>('/auth/login', { method: 'POST', body: json({ email, password }) }),
  registro: (datos: { nombre: string; email: string; password: string; rol: Rol; codigoCurso?: string }) =>
    api<AuthResponse>('/auth/registro', { method: 'POST', body: json(datos) }),
}

export interface FiltrosMision {
  q?: string
  estado?: EstadoMision | ''
  page?: number
  sort?: string
  size?: number
}

/** Respuesta a un caso: un número (cálculo) o un orden de tarjetas (secuencia). */
export interface RespuestaCaso { respuesta?: number; orden?: number[] }

function query(params: Record<string, string | number | undefined>) {
  const qs = new URLSearchParams()
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== '') qs.set(k, String(v))
  })
  const texto = qs.toString()
  return texto ? `?${texto}` : ''
}

export const docenteApi = {
  panel: () => api<PanelDocente>('/docente/panel'),
  cursos: () => api<Curso[]>('/docente/cursos'),
  patrones: () => api<PatronCatalogo[]>('/docente/patrones'),
  asignaturas: () => api<Asignatura[]>('/docente/asignaturas'),
  listar: (f: FiltrosMision) =>
    api<Pagina<MisionResumen>>(`/docente/misiones${query({ q: f.q, estado: f.estado, page: f.page, size: f.size ?? 6, sort: f.sort })}`),
  obtener: (id: number) => api<MisionDetalle>(`/docente/misiones/${id}`),
  crear: (form: MisionForm) => api<MisionDetalle>('/docente/misiones', { method: 'POST', body: json(form) }),
  actualizar: (id: number, form: MisionForm) =>
    api<MisionDetalle>(`/docente/misiones/${id}`, { method: 'PUT', body: json(form) }),
  eliminar: (id: number) => api<void>(`/docente/misiones/${id}`, { method: 'DELETE' }),
  publicar: (id: number) => api<MisionDetalle>(`/docente/misiones/${id}/publicar`, { method: 'POST' }),
  archivar: (id: number) => api<MisionDetalle>(`/docente/misiones/${id}/archivar`, { method: 'POST' }),
  borrador: (id: number) => api<MisionDetalle>(`/docente/misiones/${id}/borrador`, { method: 'POST' }),
  papelera: (page: number) => api<Pagina<MisionResumen>>(`/docente/misiones/papelera${query({ page })}`),
  restaurar: (id: number) => api<MisionDetalle>(`/docente/misiones/${id}/restaurar`, { method: 'POST' }),
  resumen: (id: number) => api<ResumenMision>(`/docente/misiones/${id}/resumen`),
  trazas: (id: number, page: number) => api<Pagina<Traza>>(`/docente/misiones/${id}/trazas${query({ page, size: 5 })}`),

  buscarCursos: (q: string, page: number) => api<Pagina<CursoDetalle>>(`/docente/cursos/buscar${query({ q, page })}`),
  curso: (id: number) => api<CursoDetalle>(`/docente/cursos/${id}`),
  crearCurso: (form: CursoForm) => api<CursoDetalle>('/docente/cursos', { method: 'POST', body: json(form) }),
  actualizarCurso: (id: number, form: CursoForm) =>
    api<CursoDetalle>(`/docente/cursos/${id}`, { method: 'PUT', body: json(form) }),
  eliminarCurso: (id: number) => api<void>(`/docente/cursos/${id}`, { method: 'DELETE' }),
  papeleraCursos: (page: number) => api<Pagina<CursoDetalle>>(`/docente/cursos/papelera${query({ page })}`),
  restaurarCurso: (id: number) => api<CursoDetalle>(`/docente/cursos/${id}/restaurar`, { method: 'POST' }),
  estudiantes: (f: { cursoId?: number; q?: string; page?: number; size?: number }) =>
    api<Pagina<EstudianteCurso>>(`/docente/cursos/estudiantes${query(f)}`),

  apuntes: (f: { q?: string; cursoId?: string; page?: number }) => api<Pagina<Apunte>>(`/docente/apuntes${query(f)}`),
  crearApunte: (estudianteId: number, apunte: ApunteForm) =>
    api<Apunte>('/docente/apuntes', { method: 'POST', body: json({ estudianteId, apunte }) }),
  actualizarApunte: (id: number, form: ApunteForm) =>
    api<Apunte>(`/docente/apuntes/${id}`, { method: 'PUT', body: json(form) }),
  eliminarApunte: (id: number) => api<void>(`/docente/apuntes/${id}`, { method: 'DELETE' }),
  papeleraApuntes: (page: number) => api<Pagina<Apunte>>(`/docente/apuntes/papelera${query({ page })}`),
  restaurarApunte: (id: number) => api<Apunte>(`/docente/apuntes/${id}/restaurar`, { method: 'POST' }),

  historial: (tipo: TipoRecursoAuditado | '', page: number) =>
    api<Pagina<RegistroCambio>>(`/docente/historial${query({ tipo, page })}`),

  borradorConIA: (datos: BorradorMisionRequest) =>
    api<BorradorMision>('/docente/ia/borrador-mision', { method: 'POST', body: json(datos) }),
  conversaciones: (page: number) => api<Pagina<Conversacion>>(`/docente/ia/conversaciones${query({ page })}`),
  activarPremium: (codigo: string) => api<EstadoIA>('/docente/ia/premium', { method: 'POST', body: json({ codigo }) }),
  volverAGratis: () => api<EstadoIA>('/docente/ia/premium', { method: 'DELETE' }),
}

/** Plan de IA y consultas que quedan hoy (ambos roles). */
export const iaApi = { estado: () => api<EstadoIA>('/ia/estado') }

export const estudianteApi = {
  perfil: () => api<PerfilEstudiante>('/estudiante/perfil'),
  elegirCompanero: (datos: { companero: Companero; nombre: string; tratamiento: Tratamiento }) =>
    api<PerfilEstudiante>('/estudiante/perfil/companero', { method: 'PUT', body: json(datos) }),
  misiones: () => api<Pagina<MisionDisponible>>('/estudiante/misiones'),
  mision: (id: number) => api<MisionEstudiante>(`/estudiante/misiones/${id}`),
  inicial: (id: number, r: RespuestaCaso, explicacion: string) =>
    api<MisionEstudiante>(`/estudiante/misiones/${id}/inicial`, { method: 'POST', body: json({ ...r, explicacion }) }),
  /** Cálculo: `pasos`; secuencia: `tarjetas` (ids en el orden enseñado). */
  probar: (id: number, ensenanza: { pasos?: PasoForm[]; tarjetas?: number[] }, justificacion: string) =>
    api<ResultadoPrueba>(`/estudiante/misiones/${id}/probar`, { method: 'POST', body: json({ ...ensenanza, justificacion }) }),
  transferencia: (id: number, r: RespuestaCaso, reflexion: string) =>
    api<ResultadoFinal>(`/estudiante/misiones/${id}/transferencia`, { method: 'POST', body: json({ ...r, reflexion }) }),
  asignaturas: () => api<Asignatura[]>('/estudiante/perfil/asignaturas'),
  apuntes: (f: { q?: string; tipo?: TipoApunte | ''; page?: number }) => api<Pagina<Apunte>>(`/estudiante/apuntes${query(f)}`),
  crearApunte: (form: ApunteForm) => api<Apunte>('/estudiante/apuntes', { method: 'POST', body: json(form) }),
  actualizarApunte: (id: number, form: ApunteForm) =>
    api<Apunte>(`/estudiante/apuntes/${id}`, { method: 'PUT', body: json(form) }),
  eliminarApunte: (id: number) => api<void>(`/estudiante/apuntes/${id}`, { method: 'DELETE' }),
  tutor: (misionId: number) => api<Conversacion>(`/estudiante/misiones/${misionId}/tutor`),
  escribirTutor: (misionId: number, mensaje: string) =>
    api<Conversacion>(`/estudiante/misiones/${misionId}/tutor`, { method: 'POST', body: json({ mensaje }) }),
}
