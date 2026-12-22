# Mapa entre Figma y el código

Archivo: [REVERSO — Prototipo UX/UI](https://www.figma.com/design/9y91gAnGwqUOpfbK7etR75)

## Variables
Los colores de `frontend/src/index.css` son las variables de la colección «REVERSO · Tokens». Si cambias un color en Figma, cambia también el del CSS: no se sincronizan solos.

| Figma | Uso |
|---|---|
| `mundo/*` | Fondos y bordes de las pantallas del estudiante |
| `docente/*` | Fondos y bordes de las pantallas del docente |
| `marca/*` | Violeta, cian, amarillo, coral y verde |
| `texto/*` | Textos sobre fondo oscuro y claro |
| Estilos `Display/*` y `Cuerpo/*` | Fredoka para títulos, Lexend para textos |

## Pantallas agregadas en la versión 0.3
| Figma (móvil y escritorio) | Código |
|---|---|
| E35 · Mi cuaderno | `pages/estudiante/Cuaderno.tsx` |
| E36 · Tutor IA | `pages/estudiante/ChatTutor.tsx` |
| D7 · Cursos | `pages/docente/Cursos.tsx` |
| D7b · Detalle del curso | `pages/docente/DetalleCurso.tsx` |
| D8 · Cuadernos | `pages/docente/Cuadernos.tsx` |
| D9 · Historial de cambios | `pages/docente/Historial.tsx` |
| D10 · Asistente IA | `pages/docente/AsistenteIA.tsx` |
| D11 · Papelera | `pages/docente/Papelera.tsx` |
| D3c · Nueva misión con IA | `pages/docente/PanelBorradorIA.tsx` |
| D4c · Pruebas de los estudiantes | `pages/docente/TrazasMision.tsx` |

Las demás pantallas están en [rutas-api.md](rutas-api.md). En la página «01 Móvil» las nuevas están en la fila y = 9000, y en «02 Escritorio» en la fila y = 3000.
