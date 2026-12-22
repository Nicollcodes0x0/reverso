# Cómo subir el proyecto a GitHub

La pauta pide **historial real**: commits con Conventional Commits repartidos en **al menos 3 semanas distintas**. Un solo commit con todo se considera «subida final» y anula la evidencia de autoría. Por eso conviene subir el código por partes, a medida que lo revisas y lo entiendes.

## 1. Crear el repositorio
1. En GitHub: **New repository** → nombre `reverso` → privado → **sin** README (ya viene uno).
2. En *Settings → Collaborators*, invita al profesor cuando vayas a entregar.

## 2. Primer commit (esta semana)
Descomprime el ZIP en una carpeta y abre una terminal ahí:

```bash
git init -b main
git add .gitignore .env.example README.md AGENTS.md docker-compose.yml backend/pom.xml backend/mvnw* backend/.mvn backend/Dockerfile backend/.dockerignore
git commit -m "chore: estructura inicial del proyecto y docker compose"
git add backend/src/main/java/cl/reverso/entity backend/src/main/java/cl/reverso/repository
git commit -m "feat: entidades JPA y repositorios de misiones y enseñanzas"
git remote add origin https://github.com/<tu-usuario>/reverso.git
git push -u origin main
```

## 3. Commits sugeridos para las semanas siguientes
| Commit | Archivos |
|---|---|
| `feat: motor de Robi y detector de patrones de error` | `service/motor` + sus pruebas |
| `feat: CRUD de misiones con reglas de negocio en el servicio` | `service/MisionService*`, `controller/MisionDocenteController`, `dto/mision`, `exception`, `validation` |
| `feat: registro e inicio de sesión con JWT` | `security`, `config`, `AuthController`, `AuthService*` |
| `feat: flujo del estudiante (caso inicial, probar, transferencia)` | `EnsenanzaService*`, `MisionEstudianteController`, `dto/ensenanza` |
| `test: pruebas de servicios e integración` | `backend/src/test` |
| `feat: frontend del docente` | `frontend/` sin `pages/estudiante` ni `robi` |
| `feat: mundo del estudiante y Robi` | `frontend/src/pages/estudiante`, `frontend/src/robi` |
| `docs: rutas, casos del docente y bitácora de IA` | `docs/` |

Commits de la Parte 2:

| Commit | Archivos |
|---|---|
| `feat: CRUD de cursos con papelera` | `CursoService*`, `CursoDocenteController`, `dto/curso`, `pages/docente/Cursos*`, `DetalleCurso` |
| `feat: cuaderno del estudiante con verificación de dueño` | `Apunte*`, `SinDatosPersonales*`, `Cuaderno*` |
| `feat: historial de cambios` | `RegistroCambio*`, `HistorialService*`, `HistorialController`, `Historial.tsx` |
| `feat: trazas y conversaciones en MongoDB` | `document`, `repository/mongo`, `MongoConfig`, `TrazaService*`, `docker-compose.yml` |
| `feat: tutor y borradores con IA` | `service/ia`, `TutorService*`, `BorradorMisionService*`, `CuotaIA*`, `IAController`, `ChatTutor`, `AsistenteIA` |
| `feat: animaciones de Robi y Rubí` | `robi/piezas.ts`, `robi/RobotCuerpo.tsx`, `assets/arte/personajes` |
| `test: casos de la Parte 2` | `backend/src/test`, pruebas del frontend |

Al terminar: `git tag v0.1 && git push --tags`. Al terminar la Parte 2, `v0.2`. Para el examen, `v1.0`.

## 4. Antes de entregar
- `.env` **no** debe aparecer en GitHub (ya está en `.gitignore`).
- El ZIP va sin `target/`, `node_modules/` ni `dist/`.

## 5. Usa fechas reales
Haz cada commit el día en que de verdad revisaste y entendiste esa parte. No cambies las fechas de los commits: el profesor puede pedirte explicar cualquiera. Si ya no alcanzan las 3 semanas de una parte, avísale antes de entregar.
