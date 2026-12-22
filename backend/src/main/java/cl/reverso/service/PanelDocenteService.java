package cl.reverso.service;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.dto.mision.CursoDto;
import cl.reverso.dto.mision.PanelDocenteDto;
import cl.reverso.dto.mision.PatronCatalogoDto;

import java.util.List;

/** Datos agregados del panel del docente. */
public interface PanelDocenteService {

    PanelDocenteDto panel();

    List<CursoDto> cursos();

    /** Patrones de error que el docente puede activar, con su pregunta guía sugerida. */
    List<PatronCatalogoDto> catalogoPatrones();

    /** Catálogo de asignaturas (Matemática, Artes Visuales, Educación Física, Danza…). */
    List<AsignaturaDto> asignaturas();
}
