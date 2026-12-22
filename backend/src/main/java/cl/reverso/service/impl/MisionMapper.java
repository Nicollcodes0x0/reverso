package cl.reverso.service.impl;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.dto.mision.MisionDetalleDto;
import cl.reverso.dto.mision.MisionResumenDto;
import cl.reverso.entity.Mision;
import cl.reverso.entity.TarjetaPaso;

import java.util.Comparator;

/** Convierte entidades Mision en DTO; las entidades nunca salen de la capa de servicio. */
final class MisionMapper {

    private MisionMapper() { }

    static MisionResumenDto resumen(Mision m) {
        return resumen(m, 0, 0);
    }

    static MisionResumenDto resumen(Mision m, long estudiantes, long completaron) {
        return new MisionResumenDto(m.getId(), m.getTitulo(), m.getObjetivo(), m.getCodigoOA(),
                AsignaturaDto.de(m.getAsignatura()), m.getTipoEnsenanza(),
                m.getTipoCalculo(), m.getEstado(), m.getCurso().getNombre(),
                estudiantes, completaron, MisionServiceImpl.porcentaje(completaron, estudiantes),
                m.getActualizadoEn(), m.getEliminadaEn());
    }

    static MisionDetalleDto detalle(Mision m, boolean tieneEnsenanzas, long estudiantesCurso) {
        return new MisionDetalleDto(m.getId(), m.getTitulo(), m.getObjetivo(), m.getCodigoOA(), m.getContexto(),
                AsignaturaDto.de(m.getAsignatura()), m.getTipoEnsenanza(),
                m.getTipoCalculo(), m.getEstado(), m.getCurso().getId(), m.getCurso().getNombre(), estudiantesCurso,
                m.getDesafios().stream().map(d -> new MisionDetalleDto.Desafio(d.getId(), d.getTipo(), d.getOrden(),
                        d.getEnunciado(), d.getPrecio(), d.getPorcentaje(), d.getResultadoEsperado(),
                        // El docente ve las tarjetas en el orden en que las escribió (válidas en orden y luego distractores).
                        d.getTarjetas().stream()
                                .sorted(Comparator.comparing(TarjetaPaso::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                                .map(t -> new MisionDetalleDto.Tarjeta(t.getId(), t.getTexto(), t.getOrdenCorrecto()))
                                .toList())).toList(),
                m.getPatrones().stream().map(p -> new MisionDetalleDto.Patron(p.getTipo(),
                        p.getTipo().getDescripcion(), p.getPreguntaGuia())).toList(),
                m.getRecursos().stream().map(r -> new MisionDetalleDto.Recurso(r.getTitulo(), r.getTipo(),
                        r.getContenido())).toList(),
                tieneEnsenanzas, m.getVersion(),
                m.getCreadoPor(), m.getCreadoEn(), m.getActualizadoPor(), m.getActualizadoEn());
    }
}
