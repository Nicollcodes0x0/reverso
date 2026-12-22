# Tabla de rutas

Reemplaza la tabla de rutas Thymeleaf del análisis: con React, el backend expone una API REST y las vistas son rutas del frontend. Todas las rutas `/api/docente/**` y `/api/estudiante/**` están protegidas por rol en `SeguridadConfig` y con `@PreAuthorize` en el controlador.

## API REST (backend)

| URL | Método | Controlador | DTO de respuesta | Rol |
|---|---|---|---|---|
| `/api/auth/registro` | POST | AuthController | AuthResponse | Público |
| `/api/auth/login` | POST | AuthController | AuthResponse | Público |
| `/api/auth/yo` | GET | AuthController | UsuarioDto | Autenticado |
| `/api/docente/panel` | GET | PanelDocenteController | PanelDocenteDto | Docente |
| `/api/docente/cursos` | GET | PanelDocenteController | CursoDto[] | Docente |
| `/api/docente/patrones` | GET | PanelDocenteController | PatronCatalogoDto[] | Docente |
| `/api/docente/asignaturas` | GET | PanelDocenteController | AsignaturaDto[] | Docente |
| `/api/docente/misiones?q=&estado=&page=&size=&sort=` | GET | MisionDocenteController | PaginaDto&lt;MisionResumenDto&gt; | Docente |
| `/api/docente/misiones` | POST | MisionDocenteController | MisionDetalleDto (201) | Docente |
| `/api/docente/misiones/{id}` | GET | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/{id}` | PUT | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/{id}` | DELETE | MisionDocenteController | 204 (eliminación lógica) | Docente (dueño) |
| `/api/docente/misiones/{id}/publicar` | POST | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/{id}/archivar` | POST | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/{id}/borrador` | POST | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/papelera` | GET | MisionDocenteController | PaginaDto&lt;MisionResumenDto&gt; | Docente |
| `/api/docente/misiones/{id}/restaurar` | POST | MisionDocenteController | MisionDetalleDto | Docente (dueño) |
| `/api/docente/misiones/{id}/resumen` | GET | MisionDocenteController | ResumenMisionDto | Docente (dueño) |
| `/api/estudiante/perfil` | GET | PerfilEstudianteController | PerfilEstudianteDto | Estudiante |
| `/api/estudiante/perfil/companero` | PUT | PerfilEstudianteController | PerfilEstudianteDto (400 si el nombre no es válido) | Estudiante |
| `/api/estudiante/misiones` | GET | MisionEstudianteController | PaginaDto&lt;MisionDisponibleDto&gt; | Estudiante |
| `/api/estudiante/misiones/{id}` | GET | MisionEstudianteController | MisionEstudianteDto | Estudiante (curso inscrito) |
| `/api/estudiante/misiones/{id}/inicial` | POST | MisionEstudianteController | MisionEstudianteDto (201) | Estudiante |
| `/api/estudiante/misiones/{id}/probar` | POST | MisionEstudianteController | ResultadoPruebaDto | Estudiante |
| `/api/estudiante/misiones/{id}/transferencia` | POST | MisionEstudianteController | ResultadoFinalDto | Estudiante |
| `/api/docente/cursos` | POST | CursoDocenteController | CursoDetalleDto (201) | Docente |
| `/api/docente/cursos/buscar?q=&page=` | GET | CursoDocenteController | PaginaDto | Docente |
| `/api/docente/cursos/{id}` | GET, PUT, DELETE | CursoDocenteController | CursoDetalleDto / 204 | Docente (dueño) |
| `/api/docente/cursos/papelera` | GET | CursoDocenteController | PaginaDto | Docente |
| `/api/docente/cursos/{id}/restaurar` | POST | CursoDocenteController | CursoDetalleDto | Docente (dueño) |
| `/api/docente/cursos/estudiantes` | GET | CursoDocenteController | Estudiantes de sus cursos | Docente |
| `/api/estudiante/perfil/asignaturas` | GET | PerfilEstudianteController | AsignaturaDto[] | Estudiante |
| `/api/estudiante/apuntes` | GET, POST | ApunteEstudianteController | PaginaDto / ApunteDto (201) | Estudiante (los suyos) |
| `/api/estudiante/apuntes/{id}` | GET, PUT, DELETE | ApunteEstudianteController | ApunteDto / 204; 403 si es de otra persona | Estudiante (dueño) |
| `/api/docente/apuntes` | GET, POST | ApunteDocenteController | PaginaDto / ApunteDto (201, en nombre de un estudiante) | Docente (sus cursos) |
| `/api/docente/apuntes/{id}` | GET, PUT, DELETE | ApunteDocenteController | ApunteDto / 204 | Docente (sus cursos) |
| `/api/docente/apuntes/papelera`, `/{id}/restaurar` | GET, POST | ApunteDocenteController | PaginaDto / ApunteDto | Docente (sus cursos) |
| `/api/docente/historial` | GET | HistorialController | PaginaDto de cambios | Docente (sus recursos) |
| `/api/ia/estado` | GET | IAController | Plan, modelo y consultas que quedan | Autenticado |
| `/api/estudiante/misiones/{id}/tutor` | GET, POST | IAController | Conversación con el tutor | Estudiante |
| `/api/docente/ia/borrador-mision` | POST | IAController | Borrador (no se guarda) | Docente |
| `/api/docente/ia/conversaciones` | GET | IAController | Conversaciones de sus misiones | Docente |
| `/api/docente/ia/premium` | POST | IAController | Activa premium con código | Docente |
| `/api/docente/misiones/{id}/trazas` | GET | IAController | Pruebas guardadas en MongoDB | Docente (dueño) |

Errores: `ProblemDetail` (RFC 9457) con la propiedad `errores` = `{campo: mensaje}`. 400 validación, 401 sin sesión, 403 sin permiso, 404 no existe, 409 duplicado/estado/edición simultánea, 422 dato incoherente, 429 límite de IA del día, 503 MongoDB o IA no disponible.

## Rutas del frontend (vistas)

| Ruta | Página | Pantalla Figma | Rol |
|---|---|---|---|
| `/login` | Login | E1 | Público |
| `/registro` | Registro (elige rol) | E2 | Público |
| `/docente` | PanelDocente | D1 | Docente |
| `/docente/misiones` | ListaMisiones | D2 | Docente |
| `/docente/misiones/nueva` | FormMision | D3 | Docente |
| `/docente/misiones/:id` | DetalleMision (+ Avance del curso) | D4, D4b | Docente |
| `/docente/misiones/:id/editar` | FormMision | D3b | Docente |
| `/docente/resumen` | CursoDocente (patrones e indicador) | D5 | Docente |
| `/docente/papelera` | Papelera (misiones, cursos y apuntes) | D11 | Docente |
| `/docente/cursos` | Cursos | D7 | Docente |
| `/docente/cursos/:id` | DetalleCurso | D7b | Docente |
| `/docente/cuadernos` | Cuadernos | D8 | Docente |
| `/docente/historial` | Historial | D9 | Docente |
| `/docente/ia` | AsistenteIA | D10 | Docente |
| `/docente/misiones/nueva?ia=1` | FormMision con PanelBorradorIA | D3c | Docente |
| `/docente/misiones/:id` (pestaña Pruebas) | TrazasMision | D4c | Docente |
| `/estudiante/cuaderno` | Cuaderno | E35 | Estudiante |
| `/estudiante/misiones/:id` (Tutor IA) | ChatTutor | E36 | Estudiante |
| `/estudiante` | Mundo | E4 | Estudiante |
| `/estudiante/misiones` | MisionesEstudiante (filtro por asignatura) | E4 | Estudiante |
| `/estudiante/logros` | Logros | E8 | Estudiante |
| `/estudiante/robot` | ElegirRobot (Robi o Rubí, nombre y trato) | E29 | Estudiante (obligatoria la primera vez) |
| `/estudiante/lugar/:clave` | Lugar (escena, movimiento y encuentro con el personaje) | W1–W4, E17 | Estudiante |
| `/estudiante/misiones/:id` | MisionEstudiante (caso inicial, taller, desafío final) | E5–E8 | Estudiante |
| `*` | NoEncontrada (404) | — | Todos |
| `/error` | PaginaError (500) | — | Todos |

`POST /probar` recibe `pasos` (misión de cálculo) o `tarjetas` (ids en orden, misión de ordenar pasos); `/inicial` y `/transferencia` reciben `respuesta` o `orden` según el tipo.
