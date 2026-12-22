package cl.reverso.dto.apunte;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.entity.Apunte;
import cl.reverso.entity.TipoApunte;

import java.time.Instant;

public record ApunteDto(Long id, String titulo, String contenido, TipoApunte tipo, AsignaturaDto asignatura,
                        Long estudianteId, String estudiante, boolean creadoPorDocente, String creadoPor,
                        Instant creadoEn, String actualizadoPor, Instant actualizadoEn, Instant eliminadoEn,
                        Long version) {

    public static ApunteDto de(Apunte a) {
        boolean deDocente = a.getCreadoPor() != null && !a.getCreadoPor().equalsIgnoreCase(a.getEstudiante().getEmail())
                && !"sistema".equals(a.getCreadoPor());
        return new ApunteDto(a.getId(), a.getTitulo(), a.getContenido(), a.getTipo(),
                AsignaturaDto.de(a.getAsignatura()), a.getEstudiante().getId(), a.getEstudiante().getNombre(),
                deDocente, a.getCreadoPor(), a.getCreadoEn(), a.getActualizadoPor(), a.getActualizadoEn(),
                a.getEliminadoEn(), a.getVersion());
    }
}
