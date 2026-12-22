package cl.reverso.dto.estudiante;

import cl.reverso.entity.Companero;
import cl.reverso.entity.Estudiante;
import cl.reverso.entity.Tratamiento;

/** Datos del estudiante para su mundo: su robot y cómo se llama. companero es null si aún no elige. */
public record PerfilEstudianteDto(String nombre, Companero companero, String nombreCompanero, Tratamiento tratamiento) {

    public static PerfilEstudianteDto de(Estudiante e) {
        return new PerfilEstudianteDto(e.getNombre(), e.getCompanero(), e.getNombreCompanero(), e.getTratamiento());
    }
}
