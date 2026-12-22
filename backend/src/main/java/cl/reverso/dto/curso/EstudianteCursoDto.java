package cl.reverso.dto.curso;

import java.time.LocalDate;

public record EstudianteCursoDto(Long id, String nombre, String curso, LocalDate fechaIngreso) {
}
