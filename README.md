# REVERSO · Aprende enseñando

REVERSO es una plataforma EdTech en la que estudiantes de 7° básico en adelante **aprenden enseñando**: le enseñan a Robi, un robot que llegó a Chile, lo que aprenden en **cualquier asignatura**: calcular un descuento en Matemática, mezclar colores en Artes, un calentamiento en Educación Física, los pasos de la cueca en Danza, el método científico en Ciencias y más. Robi ejecuta exactamente lo que le enseñaron, se equivoca si la explicación está mal y el estudiante recibe una pregunta guía (nunca la solución) hasta que Robi aprende. Al final, el estudiante resuelve solo un caso nuevo.

El estudiante elige a su robot, **Robi o Rubí** (y le puede poner nombre), y recorre un mundo de islas inspirado en Chile: camina por el mapa, llega a cada lugar (Valparaíso, la Feria, Atacama, la Araucanía, la Patagonia), se mueve por la escena con joystick, flechas o tocando el suelo, y se encuentra con un personaje (Chispa, Don Pancho, Alpi, Huemi, Tata Cóndor) que le pide ayuda. Cada ayuda es una misión.

Hay dos formas de enseñarle a Robi, cada una con su propio motor en el backend (patrón Strategy):

| Tipo | Cómo enseña el estudiante | Ejemplos |
|---|---|---|
| **Cálculo paso a paso** | Arma operaciones con los datos del caso; Robi las calcula con `BigDecimal` | Descuentos, IVA, propinas, proporciones |
| **Ordenar pasos** | Elige tarjetas (algunas son distractores) y las ordena; Robi las sigue al pie de la letra | Artes, Ed. Física, Danza, Ciencias, Historia, Lenguaje |

Las 10 asignaturas (Matemática, Lenguaje, Ciencias, Historia, Inglés, Artes Visuales, Música, Educación Física, Danza y Tecnología) se cargan siempre al iniciar.

El docente crea las **misiones** (módulo de innovación con CRUD completo), las publica para su curso y ve un resumen con los errores más frecuentes y la ganancia entre el caso inicial y el final.

Proyecto individual de **Nicol Orellana** para el ramo Desarrollo de Software Web II (IPSS). Versión 0.3: contiene la Parte 1 (EVU2) y la Parte 2 (EVU3).

## Qué trae

| Módulo | Docente | Estudiante |
|---|---|---|
| **Misiones** | Crea, edita, publica, elimina, restaura y ve los errores más frecuentes | Le enseña a Robi y resuelve un caso nuevo |
| **Cursos** | CRUD completo, código para unirse, estudiantes del curso y papelera | Entra con el código |
| **Cuaderno** | Lee los apuntes de sus cursos, crea uno en nombre de un estudiante, elimina y restaura | CRUD de sus propios apuntes; nunca ve los de otra persona |
| **IA** | Genera borradores de misión que revisa antes de guardar, y lee las conversaciones del tutor | Tutor que ayuda con preguntas y no entrega la respuesta |
| **Historial** | Quién cambió qué y cuándo | — |

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring MVC (REST), Spring Data JPA, Bean Validation, Spring Security (JWT + BCrypt), springdoc-openapi |
| Bases de datos | PostgreSQL 16 (datos del negocio) y MongoDB 8 (pruebas de Robi y conversaciones con el tutor). H2 solo en las pruebas |
| IA | Ollama con Gemma 4 E2B en tu propio equipo (gratis). Proveedor premium opcional, compatible con «chat completions» |
| Frontend | React 19 + TypeScript, React Router, React Hook Form, Tailwind CSS 4 (diseño del prototipo Figma) |
| Pruebas | JUnit 5, Mockito, MockMvc, JaCoCo · Vitest + Testing Library |
| Despliegue | Docker Compose (PostgreSQL, MongoDB, backend, nginx y Ollama opcional) |

## Ejecutar en menos de 5 minutos (Docker)

Requisitos: Docker Desktop (o Docker Engine con Compose v2).

```bash
cp .env.example .env        # en Windows: copy .env.example .env
# edita .env y cambia DB_PASSWORD, MONGO_PASSWORD y JWT_SECRET
docker compose up --build                  # la app completa, sin IA
docker compose --profile ia up --build     # la app con la IA gratis
```

La primera vez con `--profile ia` se descarga el modelo (varios GB) y puede tardar bastante. Mientras no esté listo, o si no levantas la IA, el tutor responde con las preguntas guía que escribió el docente. Todo lo demás funciona igual.

- Aplicación: http://localhost:8081
- API y documentación OpenAPI: http://localhost:8080/swagger-ui.html

Para detener: `docker compose down` (agrega `-v` para borrar también la base de datos).

## Usuarios de prueba (perfil `dev`)

| Rol | Correo | Contraseña |
|---|---|---|
| Docente (Nicol Orellana, cursos 7° A y 7° B) | `docente@reverso.cl` | `Reverso2026` |
| Estudiante (Tomás Pérez, 7° B) | `estudiante@reverso.cl` | `Reverso2026` |
| Otro docente (para probar permisos) | `docente2@reverso.cl` | `Reverso2026` |

Código de curso para registrar estudiantes nuevos: **`7B-<año actual>`** (por ejemplo `7B-2026`) o `7A-<año>`. Cada docente nuevo recibe un curso con su propio código, visible en su panel.

Los datos semilla incluyen 13 misiones de 7 asignaturas en distintos estados (para probar búsqueda, filtros y paginación) y 40 estudiantes con avances simulados con el mismo motor de Robi, para que el panel, los patrones de error y el resumen del curso tengan datos reales.

> Si ya habías levantado una versión anterior, borra la base para recargar los datos: `docker compose down -v` y luego `docker compose up --build`.

## Variables de entorno

| Variable | Para qué | Ejemplo |
|---|---|---|
| `DB_PASSWORD` | Contraseña de PostgreSQL (obligatoria) | `una-clave-segura` |
| `DB_USER` | Usuario de PostgreSQL | `reverso` |
| `DB_URL` | URL JDBC (solo si no usas Docker) | `jdbc:postgresql://localhost:5432/reverso` |
| `MONGO_USER`, `MONGO_PASSWORD` | Usuario y contraseña de MongoDB (la contraseña es obligatoria; usa letras, números y guiones) | `reverso` |
| `IA_LOCAL_MODELO` | Modelo de Ollama. Con 16 GB de memoria usa `gemma4:e2b` | `gemma4:e2b` |
| `IA_PREMIUM_URL`, `IA_PREMIUM_MODELO`, `IA_PREMIUM_CLAVE` | Proveedor premium. Vacíos = apagado | vacío |
| `IA_PREMIUM_CODIGO` | Código con el que el docente activa premium | vacío |
| `MONGO_TLS` | Conexión cifrada con MongoDB. En `prod` es `true` | `true` |
| `JWT_SECRET` | Clave para firmar los tokens, 32 caracteres o más (obligatoria en Docker) | `openssl rand -base64 48` |
| `CORS_ORIGENES` | Orígenes del frontend permitidos | `http://localhost:5173` |
| `SPRING_PROFILES_ACTIVE` | `dev` (datos semilla, SQL en el log) o `prod` (esquema validado) | `dev` |

Ninguna credencial está en el código: todas llegan desde `.env`, que está en `.gitignore`.

## Desarrollo sin Docker para el backend

```bash
docker compose up db mongo           # solo las bases de datos
cd backend && ./mvnw spring-boot:run # lee ../.env automáticamente
cd frontend && npm install && npm run dev   # http://localhost:5173 (redirige /api al 8080)
```

## Pruebas

```bash
cd backend && ./mvnw verify   # 114 pruebas + informe JaCoCo en target/site/jacoco/index.html
cd frontend && npm test       # pruebas de la interfaz con Vitest
```

La capa de servicios tiene 93 % de cobertura de líneas (la pauta individual pide 50 %; el build falla si baja de ese mínimo).

## Estructura

```
backend/   API Spring Boot (controller → service → repository), ver AGENTS.md
frontend/  SPA React (pages, components, api, auth, robi)
docs/      Rutas, casos de prueba, bases de datos, mapa con Figma y bitácora de IA
```

## Cómo funciona la IA

1. El estudiante responde primero el caso inicial. Antes de eso el tutor no está disponible.
2. El backend arma el contexto sin incluir nunca la solución y se lo envía al modelo.
3. `FiltroTutor` revisa la respuesta. Si contiene el resultado o el orden de los pasos, la cambia por la pregunta guía del docente.
4. Si el estudiante escribe algo que muestra riesgo, el tutor no llama al modelo: entrega un mensaje fijo con ayuda (\*4141 y 131) y marca la conversación para el docente.
5. Se rechazan mensajes con RUT, correos o teléfonos.
6. Hay un límite diario por persona: 15 consultas del estudiante y 5 del docente en el plan gratis.

El plan premium de esta versión es un piloto: se activa con un código y no cobra dinero.

Más detalle de la arquitectura y las reglas del proyecto en [AGENTS.md](AGENTS.md).
