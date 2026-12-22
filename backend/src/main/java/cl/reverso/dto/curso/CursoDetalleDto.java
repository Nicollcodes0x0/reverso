package cl.reverso.dto.curso;

import cl.reverso.entity.Curso;

import java.time.Instant;

public record CursoDetalleDto(Long id, String nombre, String codigo, int anio, long estudiantes,
                              String creadoPor, Instant creadoEn, String actualizadoPor, Instant actualizadoEn,
                              Instant eliminadoEn) {

    public static CursoDetalleDto de(Curso c, long estudiantes) {
        return new CursoDetalleDto(c.getId(), c.getNombre(), c.getCodigo(), c.getAnio(), estudiantes,
                c.getCreadoPor(), c.getCreadoEn(), c.getActualizadoPor(), c.getActualizadoEn(), c.getEliminadoEn());
    }
}
