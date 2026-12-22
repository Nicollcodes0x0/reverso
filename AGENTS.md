# AGENTS.md · Instrucciones para agentes de IA y colaboradores

Este archivo describe cómo está construido REVERSO y qué reglas debe respetar cualquier cambio, lo haga una persona o un asistente de IA.

## Producto en una frase
El estudiante enseña a Robi algo de cualquier asignatura (un cálculo paso a paso o una secuencia de pasos ordenando tarjetas); Robi lo ejecuta en el **backend**, se equivoca si está mal y el estudiante corrige con una pregunta guía. El docente gestiona las **misiones** (recurso principal del módulo de innovación).

## Arquitectura
Monorepo con `backend/` (Spring Boot) y `frontend/` (React). El frontend solo presenta: **toda regla de negocio vive en Spring**.

```
React (pages/components) ──HTTP JSON──▶ @RestController ──▶ Service (interfaz + impl) ──▶ Repository (Spring Data JPA) ──▶ PostgreSQL
                                                                         └──▶ Repository (Spring Data MongoDB) ──▶ MongoDB
                                                                         └──▶ ProveedorIA (Strategy) ──▶ Ollama o proveedor premium
```

### Paquetes del backend (`cl.reverso`)
| Paquete | Responsabilidad |
|---|---|
| `controller` | `@RestController` delgados: validan el DTO con `@Valid`, llaman a un servicio y devuelven un DTO. Javadoc en cada endpoint. |
| `service` | Interfaces de servicio. `service.impl` tiene las implementaciones con `@Transactional` (`readOnly = true` en consultas). |
| `service.motor` | Motor de Robi con patrón Strategy: `EjecutorEnsenanza` y sus implementaciones `EjecutorCalculo` (usa `EjecutorProcedimientoService` con `BigDecimal` y `DetectorPatronService`) y `EjecutorSecuencia` (compara el orden de tarjetas y detecta pasos invertidos, omitidos o distractores). |
| `service.ia` | Proveedores de IA (`ProveedorLocal`, `ProveedorPremium`), `SelectorIA`, `ContextoTutor` y `FiltroTutor`. |
| `document`, `repository.mongo` | Documentos y repositorios de MongoDB: trazas de Robi y conversaciones con el tutor. |
| `repository` | Interfaces Spring Data: consultas derivadas, JPQL con `@Query`, `@EntityGraph` para evitar N+1, proyecciones. |
| `entity` | Entidades JPA. `Usuario` (JOINED) → `Estudiante`, `Docente`. `EntidadAuditable` (`@MappedSuperclass`) con Spring Data Auditing. |
| `dto` | Records de entrada y salida. Ninguna entidad sale de la capa de servicio. |
| `validation` | Validadores propios: `@CodigoOA`, `@OperandoValido`, `@SinDatosPersonales`. |
| `exception` | Excepciones de negocio y `ManejadorGlobalErrores` (`@RestControllerAdvice` con `ProblemDetail`). |
| `security`, `config` | JWT (HS256, expiración), BCrypt, CORS, auditoría, OpenAPI, mensajes en español. |
| `seed` | Datos de demostración (solo perfil `dev`). |

### Carpetas del frontend (`frontend/src`)
`api/` (cliente fetch y una función por endpoint) · `auth/` (sesión y guardas de ruta) · `components/` (UI reutilizable) · `layouts/` · `pages/` (una por pantalla) · `robi/` (Robi y Rubí con el arte del Figma: retrato por ánimo, cuerpo completo, globo y el contexto del robot elegido) · `mundo/` (lugares del mapa, sus escenas y personajes) · `utils/`.

## Reglas obligatorias
1. **Ningún controlador inyecta un repositorio.** Controller → Service → Repository.
2. **Ninguna entidad se expone** en una respuesta JSON: siempre un DTO (`record`).
3. **Las reglas de negocio viven en los servicios** (duplicados, estados, cálculo de resultados, verificación de dueño). El frontend no calcula resultados ni decide si algo es correcto.
4. **El estudiante nunca recibe `resultadoEsperado`** antes de completar la misión.
5. **Todo listado usa `Pageable`** y devuelve `PaginaDto`. Nada de consultas N+1: usar `JOIN FETCH`, `@EntityGraph` o proyecciones.
6. **Sin SQL nativo** salvo justificación escrita en el código.
7. **Errores** como `ReglaNegocioException(campo, mensaje)` para que el frontend muestre el mensaje junto al campo. Mensajes en español.
8. **Eliminación lógica** en `Mision`, `Curso` y `Apunte`, con restauración desde la papelera.
9. **Secretos solo por variables de entorno** (`.env`, nunca commiteado).
10. **Sin código muerto** ni `console.log` de depuración.
11. **Todo cambio de misión, curso o apunte registra su historial** con `HistorialService`, en la misma transacción (`Propagation.MANDATORY`).
12. **La IA nunca recibe la solución** y su respuesta siempre pasa por `FiltroTutor`. La IA no guarda datos: el docente revisa y guarda.
13. **Si MongoDB o la IA no están, la app sigue.** Solo esa función responde 503 o usa la pregunta guía.
14. **Dueño en el servicio:** un estudiante solo toca sus apuntes y un docente solo lo de sus cursos. Si no, 403.

## Convenciones
- Nombres en español, expresivos (`buscarDelDocente`, `registrarVersion`), clases en PascalCase, métodos en camelCase.
- Commits con Conventional Commits: `feat:`, `fix:`, `test:`, `docs:`, `refactor:`, `chore:`.
- Interfaz: mobile-first, sin desplazamiento horizontal en 360, 768 y 1280 px, áreas táctiles de 48 px o más, etiquetas en todos los campos.

## Pruebas
- Cada regla nueva en un servicio lleva su prueba unitaria (Mockito) en `src/test/java/cl/reverso/service`.
- Los flujos HTTP completos se prueban en `integracion/FlujoCompletoIntegracionTest` y `Parte2IntegracionTest` (MockMvc + H2, con MongoDB apagado).
- `./mvnw verify` debe quedar en verde y JaCoCo exige al menos 50 % de líneas en los servicios.
- En el frontend, `npm test` (Vitest + Testing Library).

## Antes de terminar un cambio
`./mvnw verify` en `backend/`, `npm run build` y `npm test` en `frontend/`, y revisar la vista en 360 px.
