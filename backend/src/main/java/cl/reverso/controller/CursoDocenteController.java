package cl.reverso.controller;

import cl.reverso.dto.curso.CursoDetalleDto;
import cl.reverso.dto.curso.CursoForm;
import cl.reverso.dto.curso.EstudianteCursoDto;
import cl.reverso.service.CursoService;
import cl.reverso.dto.comun.PaginaDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** CRUD de cursos del docente. La lista corta para los formularios está en {@link PanelDocenteController}. */
@RestController
@RequestMapping("/api/docente/cursos")
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Cursos (docente)")
public class CursoDocenteController {

    private final CursoService cursoService;

    public CursoDocenteController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar y paginar mis cursos")
    public PaginaDto<CursoDetalleDto> listar(@RequestParam(required = false) String q,
            @ParameterObject @PageableDefault(size = 9, sort = "nombre") Pageable pageable) {
        return cursoService.listar(q, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un curso")
    public CursoDetalleDto obtener(@PathVariable Long id) {
        return cursoService.obtener(id);
    }

    /** Crea el curso y genera su código de inscripción. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un curso")
    public CursoDetalleDto crear(@Valid @RequestBody CursoForm form) {
        return cursoService.crear(form);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un curso")
    public CursoDetalleDto actualizar(@PathVariable Long id, @Valid @RequestBody CursoForm form) {
        return cursoService.actualizar(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un curso (a la papelera)")
    public void eliminar(@PathVariable Long id) {
        cursoService.eliminar(id);
    }

    @GetMapping("/papelera")
    @Operation(summary = "Cursos eliminados")
    public PaginaDto<CursoDetalleDto> papelera(
            @ParameterObject @PageableDefault(size = 10, sort = "eliminadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return cursoService.papelera(pageable);
    }

    @PostMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar un curso")
    public CursoDetalleDto restaurar(@PathVariable Long id) {
        return cursoService.restaurar(id);
    }

    /** Estudiantes de todos mis cursos, o de uno si se indica {@code cursoId}. */
    @GetMapping("/estudiantes")
    @Operation(summary = "Buscar estudiantes de mis cursos")
    public PaginaDto<EstudianteCursoDto> estudiantes(@RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) String q,
            @ParameterObject @PageableDefault(size = 20, sort = "estudiante.nombre") Pageable pageable) {
        return cursoService.estudiantes(cursoId, q, pageable);
    }
}
