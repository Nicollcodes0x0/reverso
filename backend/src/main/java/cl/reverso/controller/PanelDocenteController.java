package cl.reverso.controller;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.dto.mision.CursoDto;
import cl.reverso.dto.mision.PanelDocenteDto;
import cl.reverso.dto.mision.PatronCatalogoDto;
import cl.reverso.service.PanelDocenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Panel del docente: cursos con su código y los indicadores generales. */
@RestController
@RequestMapping("/api/docente")
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Panel docente")
public class PanelDocenteController {

    private final PanelDocenteService panelService;

    public PanelDocenteController(PanelDocenteService panelService) {
        this.panelService = panelService;
    }

    /** Conteo de misiones por estado e indicadores de aprendizaje agregados. */
    @GetMapping("/panel")
    @Operation(summary = "Datos del panel")
    public PanelDocenteDto panel() {
        return panelService.panel();
    }

    /** Cursos del docente (para elegir el curso de una misión). */
    @GetMapping("/cursos")
    @Operation(summary = "Mis cursos")
    public List<CursoDto> cursos() {
        return panelService.cursos();
    }

    /** Catálogo de asignaturas para el formulario de misión. */
    @GetMapping("/asignaturas")
    @Operation(summary = "Asignaturas disponibles")
    public List<AsignaturaDto> asignaturas() {
        return panelService.asignaturas();
    }

    /** Catálogo de patrones de error para el formulario de misión. */
    @GetMapping("/patrones")
    @Operation(summary = "Patrones de error disponibles")
    public List<PatronCatalogoDto> patrones() {
        return panelService.catalogoPatrones();
    }
}
