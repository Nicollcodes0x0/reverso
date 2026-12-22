package cl.reverso.controller;

import cl.reverso.dto.apunte.ApunteDto;
import cl.reverso.dto.apunte.ApunteForm;
import cl.reverso.entity.TipoApunte;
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

/** CRUD del cuaderno del estudiante. El dueño se verifica en {@link ApunteService}. */
@RestController
@RequestMapping("/api/estudiante/apuntes")
@PreAuthorize("hasRole('ESTUDIANTE')")
@Tag(name = "Cuaderno (estudiante)")
public class ApunteEstudianteController {

    private final ApunteService apunteService;

    public ApunteEstudianteController(ApunteService apunteService) {
        this.apunteService = apunteService;
    }

    @GetMapping
    @Operation(summary = "Buscar y paginar mis apuntes")
    public PaginaDto<ApunteDto> listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) TipoApunte tipo,
            @ParameterObject @PageableDefault(size = 9, sort = "actualizadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return apunteService.misApuntes(q, tipo, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un apunte mío")
    public ApunteDto obtener(@PathVariable Long id) {
        return apunteService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un apunte")
    public ApunteDto crear(@Valid @RequestBody ApunteForm form) {
        return apunteService.crearPropio(form);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un apunte mío")
    public ApunteDto actualizar(@PathVariable Long id, @Valid @RequestBody ApunteForm form) {
        return apunteService.actualizar(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un apunte mío")
    public void eliminar(@PathVariable Long id) {
        apunteService.eliminar(id);
    }
}
