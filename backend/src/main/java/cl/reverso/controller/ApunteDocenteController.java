package cl.reverso.controller;

import cl.reverso.dto.apunte.ApunteDocenteForm;
import cl.reverso.dto.apunte.ApunteDto;
import cl.reverso.dto.apunte.ApunteForm;
import cl.reverso.service.ApunteService;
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

/** El docente gestiona los cuadernos de sus estudiantes, incluso en su nombre. */
@RestController
@RequestMapping("/api/docente/apuntes")
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Cuadernos (docente)")
public class ApunteDocenteController {

    private final ApunteService apunteService;

    public ApunteDocenteController(ApunteService apunteService) {
        this.apunteService = apunteService;
    }

    @GetMapping
    @Operation(summary = "Buscar apuntes de mis estudiantes")
    public PaginaDto<ApunteDto> listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long cursoId,
            @ParameterObject @PageableDefault(size = 10, sort = "actualizadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return apunteService.deMisCursos(cursoId, q, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un apunte de un estudiante")
    public ApunteDto obtener(@PathVariable Long id) {
        return apunteService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un apunte a nombre de un estudiante")
    public ApunteDto crear(@Valid @RequestBody ApunteDocenteForm form) {
        return apunteService.crearParaEstudiante(form);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un apunte de un estudiante")
    public ApunteDto actualizar(@PathVariable Long id, @Valid @RequestBody ApunteForm form) {
        return apunteService.actualizar(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un apunte (a la papelera)")
    public void eliminar(@PathVariable Long id) {
        apunteService.eliminar(id);
    }

    @GetMapping("/papelera")
    @Operation(summary = "Apuntes eliminados")
    public PaginaDto<ApunteDto> papelera(
            @ParameterObject @PageableDefault(size = 10, sort = "eliminadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return apunteService.papelera(pageable);
    }

    @PostMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar un apunte")
    public ApunteDto restaurar(@PathVariable Long id) {
        return apunteService.restaurar(id);
    }
}
