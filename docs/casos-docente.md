# Casos que ejecutará el docente (pauta 4.4)

Verificados el 28-11-2026 con un recorrido automático en el navegador (Playwright) a 360, 768 y 1280 px, y con la prueba `FlujoCompletoIntegracionTest`.

| # | Caso | Cómo hacerlo en REVERSO | Resultado |
|---|---|---|---|
| 1 | Registrar estudiante y docente, iniciar sesión | `/registro` → elegir rol. El estudiante usa el código `7B-2026`. | ✓ |
| 2 | Crear un recurso con todos sus datos | Docente → Misiones → «+ Crear misión». Elige asignatura y «Cálculo paso a paso» u «Ordenar pasos» | ✓ Queda en Borrador; la vista previa muestra cómo la verá el estudiante |
| 3 | Buscar, filtrar, paginar y abrir detalle | Buscador, filtros Todas/Publicadas/Borrador/Archivadas, orden y páginas de 6 | ✓ |
| 4 | Editar y ver el cambio | Detalle → Editar → Guardar | ✓ Se ve en el detalle y el listado |
| 5 | Eliminar con confirmación | Eliminar → modal «¿Eliminar "…"?» → «Sí, mover a la Papelera» | ✓ Deja de aparecer; se restaura desde Papelera |
| 6 | Duplicado o incoherente | Mismo título (sin importar mayúsculas) o descuento de 150 % | ✓ Mensaje junto al campo |
| 7 | Formulario vacío o inválido | Enviar «Nueva misión» vacía | ✓ Mensaje por campo y no se pierde lo escrito |
| 8 | URL inexistente | `/cualquier-cosa` | ✓ Página 404 propia con Robi |
| 9 | Vistas en 360 px | Todas las pantallas | ✓ Sin desplazamiento horizontal (medido) |
| 10 | Estudiante usa el recurso de punta a punta | Mundo → misión → caso inicial → enseñar y probar → desafío final, en una misión de Matemática y en una de Educación Física | ✓ |

## Reglas de negocio extra (todas en el backend)
- Una misión en borrador, archivada, eliminada o de otro curso no existe para el estudiante (404).
- Para publicar se necesita al menos un patrón de error con su pregunta guía.
- Si hay estudiantes trabajando, se pueden editar los textos pero no los números ni las tarjetas de los casos.
- Misión de cálculo: necesita tipo de cálculo, precio y porcentaje en cada caso.
- Misión de ordenar pasos: 1 caso de prueba, entre 3 y 8 tarjetas válidas y hasta 3 distractores por caso, sin textos repetidos. El estudiante recibe las tarjetas barajadas y nunca el orden correcto antes de terminar.
- Los patrones de error de una misión deben ser de su mismo tipo de enseñanza.
- Un caso no puede repetir precio y porcentaje de otro, y se rechazan datos donde un error típico da el mismo resultado que la respuesta correcta.
- Un estudiante responde una sola vez el caso inicial y no puede modificar una misión completada.
- Dos ediciones simultáneas de la misma misión: la segunda recibe un aviso de conflicto (`@Version`).

# Casos de la Parte 2 (pauta 5.7)

Verificados el 22-12-2026 en el navegador (Playwright) a 360 y 1280 px, y con `Parte2IntegracionTest`.

| # | Caso | Cómo hacerlo en REVERSO | Resultado |
|---|---|---|---|
| 1 | El estudiante crea, edita y elimina un recurso propio | Entrar como estudiante → Cuaderno → «+ Nuevo apunte» → Editar → Eliminar | ✓ |
| 2 | Estudiante A intenta editar un recurso de B | En Swagger, con el token de A: `PUT /api/estudiante/apuntes/{id de B}` | ✓ 403, la verificación está en `ApunteServiceImpl` |
| 3 | Estudiante entra a una ruta de docente | Con el token del estudiante: `GET /api/docente/cursos`. En el navegador, `/docente` lo devuelve a su panel | ✓ 403 |
| 4 | Docente crea a nombre de un estudiante, elimina y restaura | Cuadernos → «+ Crear apunte» → elegir estudiante. Luego Eliminar → Papelera → Apuntes → Restaurar | ✓ |
| 5 | Validador personalizado | Escribir un correo o un teléfono en un apunte (`@SinDatosPersonales`), o un código OA con otro formato (`@CodigoOA`) | ✓ Mensaje en español junto al campo |
| 6 | Historial | Editar un curso → Historial | ✓ Muestra correo, cambio, valor anterior, valor nuevo y hora |
| 7 | Detener la base NoSQL | `docker compose stop mongo` → abrir la pestaña Pruebas de una misión o escribirle al tutor. Después `docker compose start mongo` | ✓ Aviso en 2 segundos; misiones, cursos e historial siguen y no se gasta la consulta de IA |
| 8 | Pruebas en verde | `cd backend && ./mvnw verify` | ✓ 114 pruebas, 93 % de líneas en servicios |

El caso 7 se probó deteniendo MongoDB directamente. Los contenedores de `docker-compose.yml` deben probarse en tu computador antes de entregar.
