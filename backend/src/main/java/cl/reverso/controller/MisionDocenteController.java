package cl.reverso.controller;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.mision.MisionDetalleDto;
import cl.reverso.dto.mision.MisionForm;
import cl.reverso.dto.mision.MisionResumenDto;
import cl.reverso.dto.mision.ResumenMisionDto;
import cl.reverso.entity.EstadoMision;
import cl.reverso.service.MisionService;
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

/**
 * CRUD de misiones del docente (módulo de innovación) y sus cambios de estado.
 * Toda regla vive en {@link MisionService}; aquí solo se reciben y entregan DTO.
 */
@RestController
@RequestMapping("/api/docente/misiones")
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Misiones (docente)")
public class MisionDocenteController {

    private final MisionService misionService;

    public MisionDocenteController(MisionService misionService) {
        this.misionService = misionService;
    }

    /** Listado paginado con búsqueda por título u objetivo y filtro por estado. */
    @GetMapping
    @Operation(summary = "Buscar, filtrar y paginar mis misiones")
    public PaginaDto<MisionResumenDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) EstadoMision estado,
            @ParameterObject @PageableDefault(size = 10, sort = "actualizadoEn", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return misionService.listar(q, estado, pageable);
    }

    /** Detalle completo, con casos, solución validada, patrones y auditoría. */
    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de una misión")
    public MisionDetalleDto obtener(@PathVariable Long id) {
        return misionService.obtener(id);
    }

    /** Crea la misión en estado BORRADOR. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una misión")
    public MisionDetalleDto crear(@Valid @RequestBody MisionForm form) {
        return misionService.crear(form);
    }

    /** Edita la misión; usa la versión enviada para detectar ediciones simultáneas. */
    @PutMapping("/{id}")
    @Operation(summary = "Editar una misión")
    public MisionDetalleDto actualizar(@PathVariable Long id, @Valid @RequestBody MisionForm form) {
        return misionService.actualizar(id, form);
    }

    /** Eliminación lógica: la misión pasa a la papelera y se puede restaurar. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una misión (a la papelera)")
    public void eliminar(@PathVariable Long id) {
        misionService.eliminar(id);
    }

    @PostMapping("/{id}/publicar")
    @Operation(summary = "Publicar: los estudiantes del curso la verán")
    public MisionDetalleDto publicar(@PathVariable Long id) {
        return misionService.publicar(id);
    }

    @PostMapping("/{id}/archivar")
    @Operation(summary = "Archivar una misión publicada")
    public MisionDetalleDto archivar(@PathVariable Long id) {
        return misionService.archivar(id);
    }

    @PostMapping("/{id}/borrador")
    @Operation(summary = "Volver a borrador (solo si nadie la ha empezado)")
    public MisionDetalleDto volverABorrador(@PathVariable Long id) {
        return misionService.volverABorrador(id);
    }

    @GetMapping("/papelera")
    @Operation(summary = "Misiones eliminadas")
    public PaginaDto<MisionResumenDto> papelera(
            @ParameterObject @PageableDefault(size = 10, sort = "eliminadaEn", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return misionService.papelera(pageable);
    }

    @PostMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar una misión de la papelera")
    public MisionDetalleDto restaurar(@PathVariable Long id) {
        return misionService.restaurar(id);
    }

    /** Indicadores de la metodología y evidencia por estudiante. */
    @GetMapping("/{id}/resumen")
    @Operation(summary = "Resumen del curso en la misión")
    public ResumenMisionDto resumen(@PathVariable Long id) {
        return misionService.resumen(id);
    }
}
