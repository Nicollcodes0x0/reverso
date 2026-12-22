package cl.reverso.dto.mision;

import cl.reverso.entity.Asignatura;

/** Asignatura del catálogo, con su color e ícono para la interfaz. */
public record AsignaturaDto(Long id, String codigo, String nombre, String color, String icono) {

    public static AsignaturaDto de(Asignatura a) {
        return new AsignaturaDto(a.getId(), a.getCodigo(), a.getNombre(), a.getColor(), a.getIcono());
    }
}
