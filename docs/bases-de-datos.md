# Bases de datos de REVERSO

## 1. Qué base para qué dato
Puntaje de 1 a 5 según lo que necesita **este** proyecto. El puntaje es una valoración propia, explicada en la columna final.

| Criterio (peso) | PostgreSQL | MySQL | MongoDB | Redis | Por qué importa en REVERSO |
|---|---|---|---|---|---|
| Consistencia ACID (30 %) | 5 | 5 | 3 | 2 | Probar una enseñanza guarda la versión, sus pasos y el estado juntos, o no guarda nada |
| Modelo de datos (25 %) | 5 | 4 | 4 | 2 | Misión, desafíos, tarjetas y patrones están muy relacionados; las conversaciones no |
| Soporte en Spring Data (15 %) | 5 | 5 | 5 | 4 | Repositorios, paginación y auditoría sin código extra |
| Escalabilidad (10 %) | 4 | 4 | 5 | 5 | El dato que más crece es la traza de cada prueba |
| Costo (10 %) | 5 | 5 | 4 | 4 | Tiene que ser gratis para un colegio |
| Hosting disponible (10 %) | 5 | 5 | 5 | 4 | Corre en Docker en un solo computador |
| **Total ponderado** | **4,9** | **4,65** | **4,05** | **3,0** | |

**Decisión**
- **PostgreSQL** para el negocio: usuarios, cursos, inscripciones, misiones, enseñanzas, apuntes e historial. Gana a MySQL por poco, y ya funcionaba desde la Parte 1. Además permite índices únicos parciales, útiles más adelante para que el título sea único solo entre las misiones no eliminadas (hoy esa regla vive en el servicio).
- **MongoDB** para dos tipos de documento de forma variable que solo se agregan: las pruebas de Robi (una traza de cálculo y una de tarjetas no tienen los mismos campos) y las conversaciones con el tutor (una lista de mensajes que siempre se lee completa).
- **Redis** no se usa: serviría como caché, y con un curso por servidor no hace falta.

## 2. Casos del proyecto
| Caso | Base | Razón |
|---|---|---|
| Inscribirse a un curso con código | PostgreSQL | Estudiante e inscripción se crean en la misma transacción |
| Probar una enseñanza | PostgreSQL + MongoDB | La versión es del negocio (SQL). La traza es evidencia (Mongo) y se guarda después de confirmar la transacción |
| Conversación con el tutor | MongoDB | Un documento por estudiante y misión, con sus mensajes adentro |
| Historial de cambios | PostgreSQL | Se guarda en la misma transacción que el cambio: si uno falla, no queda ninguno |

Si MongoDB se detiene, las misiones, cursos y cuadernos siguen funcionando. Solo el tutor y las trazas responden «no disponible» (503).

## 3. Modelo relacional
17 tablas; el script completo está en `docs/bd/esquema.sql`.

```mermaid
erDiagram
  USUARIOS ||--o| DOCENTES : "JOINED"
  USUARIOS ||--o| ESTUDIANTES : "JOINED"
  DOCENTES ||--o{ CURSOS : dicta
  CURSOS ||--o{ INSCRIPCIONES : tiene
  ESTUDIANTES ||--o{ INSCRIPCIONES : "fecha de ingreso"
  DOCENTES ||--o{ MISIONES : crea
  CURSOS ||--o{ MISIONES : recibe
  ASIGNATURAS ||--o{ MISIONES : clasifica
  MISIONES ||--|{ DESAFIOS : contiene
  DESAFIOS ||--o{ TARJETAS_PASO : ofrece
  MISIONES ||--o{ PATRONES_ERROR : detecta
  MISIONES ||--o{ RECURSOS_APOYO : apoya
  ESTUDIANTES ||--o{ ENSENANZAS : realiza
  MISIONES ||--o{ ENSENANZAS : "se enseña en"
  ENSENANZAS ||--o{ VERSIONES_ENSENANZA : guarda
  VERSIONES_ENSENANZA ||--o{ PASOS : ordena
  ESTUDIANTES ||--o{ APUNTES : escribe
  ASIGNATURAS ||--o{ APUNTES : clasifica
  USUARIOS ||--o{ USOS_IA : consume
  DOCENTES ||--o{ REGISTROS_CAMBIO : consulta
```

**Entidades asociativas.** `Inscripcion` une Estudiante y Curso con su fecha de ingreso. `Ensenanza` une Estudiante y Mision con estado, respuestas y reflexión.

**Herencia.** `Usuario` → `Docente`, `Estudiante` con `JOINED`: cada tabla guarda solo lo suyo y el correo es único para todos. Con `SINGLE_TABLE` quedarían columnas vacías en cada fila; con `TABLE_PER_CLASS` la unicidad del correo no se podría asegurar en la base y buscar un usuario al iniciar sesión obligaría a unir tablas. El costo de `JOINED` es un join más, que aquí se nota poco. `EntidadAuditable` es una `@MappedSuperclass`: comparte las columnas de auditoría sin crear una tabla.

**Cascadas.** Solo del dueño a sus partes (Mision → Desafio, Desafio → TarjetaPaso, Ensenanza → Version → Paso), porque una parte no existe sola. Nunca de Curso a Estudiante ni de Docente a Curso.

## 4. Colecciones de MongoDB
```mermaid
classDiagram
  class trazas_robi {
    _id
    misionId
    estudianteId
    estudiante
    version
    correcta
    patron
    fecha
    casos[] con sus pasos
  }
  class conversaciones_tutor {
    _id
    estudianteId
    estudiante
    misionId
    mision
    docenteId
    alerta
    actualizadaEn
    mensajes[] rol, texto, origen, fecha
  }
```
| Colección | Índice | Para qué |
|---|---|---|
| `trazas_robi` | `mision_fecha` (misionId, fecha desc) | Últimas pruebas de una misión |
| `conversaciones_tutor` | `estudiante_mision` único | Una sola conversación por estudiante y misión |
| `conversaciones_tutor` | `docente_fecha` (docenteId, actualizadaEn desc) | Lista del docente |

## 5. Conexiones
| Parámetro | Valor | Razón |
|---|---|---|
| Hikari `maximum-pool-size` | 10 | Un curso de 40 hace peticiones cortas: no hay 40 consultas al mismo tiempo |
| Hikari `connection-timeout` | 20 s | Falla con un mensaje en vez de quedar colgado |
| Hikari `idle-timeout` | 5 min | Suelta conexiones entre clases |
| Mongo `serverSelectionTimeoutMS` | 2 s | Si está caído, el aviso llega rápido |
| `ddl-auto` en `prod` | `validate` | La app nunca modifica el esquema real |
| `MONGO_TLS` en `prod` | `true` | Conexión cifrada |
