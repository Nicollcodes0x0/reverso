// Tipos que reflejan los DTO del backend (cl.reverso.dto.*).

export type Rol = 'ESTUDIANTE' | 'DOCENTE'
export type EstadoMision = 'BORRADOR' | 'PUBLICADA' | 'ARCHIVADA'
export type TipoCalculo = 'DESCUENTO' | 'AUMENTO'
export type TipoDesafio = 'INICIAL' | 'PRUEBA' | 'TRANSFERENCIA'
export type TipoRecurso = 'TEXTO' | 'VIDEO' | 'ENLACE'
export type TipoEnsenanza = 'CALCULO' | 'SECUENCIA'
export type TipoPatron =
  | 'PORCENTAJE_COMO_PESOS'
  | 'SOLO_CALCULA_EL_PORCENTAJE'
  | 'OPERACION_INVERTIDA'
  | 'OLVIDA_DIVIDIR_POR_CIEN'
  | 'INVIERTE_ORDEN'
  | 'OMITE_PASO'
  | 'USA_DISTRACTOR'
  | 'ORDEN_INCORRECTO'
export type EstadoEnsenanza = 'EN_PROGRESO' | 'CORRECTA' | 'COMPLETADA'
export type Operacion = 'SUMAR' | 'RESTAR' | 'MULTIPLICAR' | 'DIVIDIR'

export interface Usuario {
  id: number
  nombre: string
  email: string
  rol: Rol
}

export interface AuthResponse {
  token: string
  expiraEn: string
  usuario: Usuario
}

export interface Pagina<T> {
  contenido: T[]
  pagina: number
  tamano: number
  totalElementos: number
  totalPaginas: number
}

export interface Asignatura {
  id: number
  codigo: string
  nombre: string
  color: string
  icono: string
}

// ---------- Docente

export interface Curso {
  id: number
  nombre: string
  codigo: string
  anio: number
  estudiantes: number
}

export interface PanelDocente {
  nombre: string
  cursos: Curso[]
  misionesPorEstado: Record<EstadoMision, number>
  estudiantes: number
  avancePromedio: number
  explicaciones: number
  patrones: { tipo: TipoPatron; descripcion: string; estudiantes: number }[]
  estudiantesSinErrores: number
  ensenanzas: number
  completadas: number
  aciertoInicial: number
  aciertoTransferencia: number
  ganancia: number
}

export interface MisionResumen {
  id: number
  titulo: string
  objetivo: string
  codigoOA: string
  asignatura: Asignatura
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  estado: EstadoMision
  curso: string
  estudiantes: number
  completaron: number
  avance: number
  actualizadoEn: string
  eliminadaEn: string | null
}

export interface DesafioDetalle {
  id: number
  tipo: TipoDesafio
  orden: number
  enunciado: string
  porcentaje: number | null
  precio: number | null
  resultadoEsperado: number | null
  tarjetas: { id: number; texto: string; ordenCorrecto: number | null }[]
}

export interface MisionDetalle {
  id: number
  titulo: string
  objetivo: string
  codigoOA: string
  contexto: string
  asignatura: Asignatura
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  estado: EstadoMision
  cursoId: number
  curso: string
  estudiantesCurso: number
  desafios: DesafioDetalle[]
  patrones: { tipo: TipoPatron; descripcion: string; preguntaGuia: string }[]
  recursos: { titulo: string; tipo: TipoRecurso; contenido: string }[]
  tieneEnsenanzas: boolean
  version: number
  creadoPor: string
  creadoEn: string
  actualizadoPor: string
  actualizadoEn: string
}

export interface TarjetaForm {
  texto: string
  distractor: boolean
}

export interface DesafioForm {
  tipo: TipoDesafio
  enunciado: string
  precio: number | string | null
  porcentaje: number | string | null
  tarjetas: TarjetaForm[]
}

export interface MisionForm {
  titulo: string
  objetivo: string
  codigoOA: string
  contexto: string
  asignaturaId: number | string
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  cursoId: number | string
  desafios: DesafioForm[]
  patrones: { tipo: TipoPatron; preguntaGuia: string }[]
  recursos: { titulo: string; tipo: TipoRecurso; contenido: string }[]
  version?: number | null
}

export interface PatronCatalogo {
  tipo: TipoPatron
  tipoEnsenanza: TipoEnsenanza
  descripcion: string
  preguntaSugerida: string
}

export interface ResumenMision {
  misionId: number
  titulo: string
  estudiantesDelCurso: number
  iniciaron: number
  ensenanzaCorrecta: number
  completaron: number
  tasaCompletitud: number
  aciertoInicial: number
  aciertoTransferencia: number
  ganancia: number
  promedioVersiones: number
  patrones: { tipo: TipoPatron; descripcion: string; estudiantes: number }[]
  estudiantes: {
    nombre: string
    estado: EstadoEnsenanza
    versiones: number
    inicialCorrecta: boolean
    transferenciaCorrecta: boolean | null
    ultimoPatron: TipoPatron | null
    explicacionInicial: string
    reflexion: string | null
  }[]
}

// ---------- Estudiante

export interface MisionDisponible {
  id: number
  titulo: string
  objetivo: string
  curso: string
  asignatura: Asignatura
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  miEstado: EstadoEnsenanza | 'NO_INICIADA'
}

export interface Caso {
  id: number
  enunciado: string
  precio: number | null
  porcentaje: number | null
  /** Solo en secuencia: tarjetas barajadas, sin el orden válido. */
  tarjetas: { id: number; texto: string }[]
}

export interface PasoForm {
  operacion: Operacion
  operandoA: string
  operandoB: string
}

export interface VersionEnsenanza {
  numero: number
  correcta: boolean
  resultadoObtenido: number | null
  patronDetectado: TipoPatron | null
  justificacion: string | null
  creadaEn: string
  pasos: { orden: number; operacion: Operacion | null; operandoA: string | null; operandoB: string | null; tarjetaId: number | null; texto: string | null }[]
}

export interface Ensenanza {
  estado: EstadoEnsenanza
  respuestaInicial: number | null
  ordenInicial: number[]
  explicacionInicial: string
  versiones: VersionEnsenanza[]
  respuestaTransferencia: number | null
  ordenTransferencia: number[]
  transferenciaCorrecta: boolean | null
  resultadoTransferencia: number | null
  ordenCorrectoTransferencia: string[] | null
  reflexion: string | null
}

export interface MisionEstudiante {
  id: number
  titulo: string
  objetivo: string
  contexto: string
  codigoOA: string
  asignatura: Asignatura
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  casoInicial: Caso
  casosPrueba: Caso[]
  casoTransferencia: Caso
  recursos: { titulo: string; tipo: TipoRecurso; contenido: string }[]
  ensenanza: Ensenanza | null
}

export interface PasoTraza {
  orden: number
  operacion: Operacion
  operandoA: string
  valorA: number
  operandoB: string
  valorB: number
  resultado: number
}

export interface TarjetaTraza {
  orden: number | null
  tarjetaId: number
  texto: string
  estado: 'CORRECTO' | 'FUERA_DE_ORDEN' | 'DISTRACTOR' | 'FALTA'
}

export interface ResultadoPrueba {
  version: number
  correcta: boolean
  casos: {
    desafioId: number
    enunciado: string
    pasos: PasoTraza[]
    resultado: number | null
    tarjetas: TarjetaTraza[]
    correcto: boolean
    error: string | null
  }[]
  patronDetectado: TipoPatron | null
  preguntaGuia: string | null
  mensajeRobi: string
  pasoConError: number | null
  estado: EstadoEnsenanza
}

export interface ResultadoFinal {
  inicialCorrecta: boolean
  transferenciaCorrecta: boolean
  resultadoCorrecto: number | null
  versionesNecesarias: number
  mensaje: string
}

// ---------- Perfil del estudiante (E29: Robi o Rubí)

export type Companero = 'ROBI' | 'RUBI'
export type Tratamiento = 'ELLA' | 'EL' | 'NOMBRE'

export interface PerfilEstudiante {
  nombre: string
  companero: Companero | null
  nombreCompanero: string | null
  tratamiento: Tratamiento | null
}

// ---------- Parte 2: cursos, cuaderno, historial e IA

export interface CursoDetalle extends Curso {
  creadoPor: string
  creadoEn: string
  actualizadoPor: string
  actualizadoEn: string
  eliminadoEn: string | null
}

export interface CursoForm { nombre: string; anio: number | string }

export interface EstudianteCurso { id: number; nombre: string; curso: string; fechaIngreso: string }

export type TipoApunte = 'IDEA' | 'RESUMEN' | 'PREGUNTA'

export interface Apunte {
  id: number
  titulo: string
  contenido: string
  tipo: TipoApunte
  asignatura: Asignatura
  estudianteId: number
  estudiante: string
  creadoPorDocente: boolean
  creadoPor: string
  creadoEn: string
  actualizadoPor: string
  actualizadoEn: string
  eliminadoEn: string | null
  version: number
}

export interface ApunteForm {
  titulo: string
  contenido: string
  tipo: TipoApunte
  asignaturaId: number | string
  version?: number | null
}

export type TipoRecursoAuditado = 'MISION' | 'CURSO' | 'APUNTE'
export type AccionCambio = 'CREAR' | 'EDITAR' | 'ELIMINAR' | 'RESTAURAR' | 'PUBLICAR' | 'ARCHIVAR' | 'VOLVER_A_BORRADOR'

export interface RegistroCambio {
  id: number
  tipoRecurso: TipoRecursoAuditado
  recursoId: number
  nombreRecurso: string
  accion: AccionCambio
  detalle: string | null
  usuario: string
  fecha: string
}

export type PlanIA = 'GRATIS' | 'PREMIUM'

export interface EstadoIA {
  plan: PlanIA
  usadasHoy: number
  limiteDiario: number
  proveedor: string
}

export interface MensajeTutor {
  autor: 'ESTUDIANTE' | 'TUTOR'
  texto: string
  /** GUIA: pregunta preparada por el docente, sin IA. */
  origen: 'IA_LOCAL' | 'IA_PREMIUM' | 'GUIA' | null
  fecha: string
}

export interface Conversacion {
  id: string | null
  misionId: number
  mision: string
  estudiante: string
  alerta: boolean
  actualizadaEn: string | null
  mensajes: MensajeTutor[]
}

export interface BorradorMisionRequest {
  tema: string
  asignaturaId: number | string
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
}

/** Propuesta de la IA para el formulario. No está guardada. */
export interface BorradorMision {
  titulo: string
  objetivo: string
  contexto: string
  asignaturaId: number
  tipoEnsenanza: TipoEnsenanza
  tipoCalculo: TipoCalculo | null
  desafios: (Omit<DesafioForm, 'tarjetas'> & { tarjetas: TarjetaForm[] | null })[]
  patrones: { tipo: TipoPatron; preguntaGuia: string }[]
  proveedor: string
}

export interface Traza {
  id: string
  estudiante: string
  version: number
  correcta: boolean
  patron: TipoPatron | null
  casos: ResultadoPrueba['casos']
  fecha: string
}
