package cl.reverso.dto.mision;

import cl.reverso.entity.EstadoMision;

import java.util.List;
import java.util.Map;

/**
 * Datos del panel principal del docente (D1). Todos los indicadores los calcula el backend:
 * estudiantes inscritos, avance promedio de las misiones publicadas, explicaciones que recibió Robi,
 * patrones de error del curso y el indicador de la metodología (acierto inicial vs. transferencia).
 */
public record PanelDocenteDto(String nombre, List<CursoDto> cursos, Map<EstadoMision, Long> misionesPorEstado,
                              long estudiantes, double avancePromedio, long explicaciones,
                              List<ResumenMisionDto.PatronFrecuente> patrones, long estudiantesSinErrores,
                              long ensenanzas, long completadas,
                              double aciertoInicial, double aciertoTransferencia, double ganancia) {
}
