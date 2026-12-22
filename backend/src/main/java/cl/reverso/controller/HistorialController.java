package cl.reverso.controller;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.historial.RegistroCambioDto;
import cl.reverso.entity.TipoRecursoAuditado;
import cl.reverso.service.HistorialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Vista «Historial de cambios»: quién cambió qué y cuándo. */
@RestController
@RequestMapping("/api/docente/historial")
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Historial (docente)")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    @GetMapping
    @Operation(summary = "Historial de cambios, del más nuevo al más antiguo")
    public PaginaDto<RegistroCambioDto> listar(@RequestParam(required = false) TipoRecursoAuditado tipo,
            @ParameterObject @PageableDefault(size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return historialService.listar(tipo, pageable);
    }
}
