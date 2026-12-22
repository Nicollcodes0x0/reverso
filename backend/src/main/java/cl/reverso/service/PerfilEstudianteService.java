package cl.reverso.service;

import cl.reverso.dto.mision.AsignaturaDto;
import java.util.List;
import cl.reverso.dto.estudiante.CompaneroForm;
import cl.reverso.dto.estudiante.PerfilEstudianteDto;

/** Perfil del estudiante en el mundo de REVERSO (su robot). */
public interface PerfilEstudianteService {

    PerfilEstudianteDto perfil();

    PerfilEstudianteDto elegirCompanero(CompaneroForm form);

    List<AsignaturaDto> asignaturas();
}
