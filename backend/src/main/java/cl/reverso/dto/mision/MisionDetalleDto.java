package cl.reverso.dto.mision;

import cl.reverso.entity.EstadoMision;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoDesafio;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.entity.TipoPatron;
import cl.reverso.entity.TipoRecurso;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Detalle completo de una misión para el docente, incluida la solución validada y la auditoría. */
public record MisionDetalleDto(
        Long id, String titulo, String objetivo, String codigoOA, String contexto,
        AsignaturaDto asignatura, TipoEnsenanza tipoEnsenanza,
        TipoCalculo tipoCalculo, EstadoMision estado, Long cursoId, String curso, long estudiantesCurso,
        List<Desafio> desafios, List<Patron> patrones, List<Recurso> recursos,
        boolean tieneEnsenanzas, Long version,
        String creadoPor, Instant creadoEn, String actualizadoPor, Instant actualizadoEn) {

    public record Desafio(Long id, TipoDesafio tipo, int orden, String enunciado,
                          BigDecimal precio, BigDecimal porcentaje, BigDecimal resultadoEsperado,
                          List<Tarjeta> tarjetas) { }

    /** Tarjeta de secuencia; para el docente sí se incluye el orden válido (nulo si es distractor). */
    public record Tarjeta(Long id, String texto, Integer ordenCorrecto) { }

    public record Patron(TipoPatron tipo, String descripcion, String preguntaGuia) { }

    public record Recurso(String titulo, TipoRecurso tipo, String contenido) { }
}
