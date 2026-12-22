package cl.reverso.controller;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ensenanza.*;
import cl.reverso.service.EnsenanzaService;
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
 * Flujo del estudiante: ver misiones publicadas, responder el caso inicial,
 * enseñar a Robi y probar, y cerrar con el caso de transferencia.
 */
@RestController
@RequestMapping("/api/estudiante/misiones")
@PreAuthorize("hasRole('ESTUDIANTE')")
@Tag(name = "Misiones (estudiante)")
public class MisionEstudianteController {

    private final EnsenanzaService ensenanzaService;

    public MisionEstudianteController(EnsenanzaService ensenanzaService) {
        this.ensenanzaService = ensenanzaService;
    }

    /** Misiones publicadas de mis cursos, con mi avance en cada una. */
    @GetMapping
    @Operation(summary = "Misiones disponibles")
    public PaginaDto<MisionDisponibleDto> disponibles(
            @ParameterObject @PageableDefault(size = 12, sort = "actualizadoEn", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ensenanzaService.misionesDisponibles(pageable);
    }

    /** La misión y mi enseñanza (sin las soluciones). */
    @GetMapping("/{id}")
    @Operation(summary = "Abrir una misión")
    public MisionEstudianteDto detalle(@PathVariable Long id) {
        return ensenanzaService.detalle(id);
    }

    /** Paso 1: registro de lo que sé antes de enseñar. */
    @PostMapping("/{id}/inicial")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Responder el caso inicial")
    public MisionEstudianteDto inicial(@PathVariable Long id, @Valid @RequestBody RespuestaInicialRequest solicitud) {
        return ensenanzaService.registrarInicial(id, solicitud);
    }

    /** Paso 2: Robi ejecuta mis pasos en los casos de prueba y se guarda una versión. */
    @PostMapping("/{id}/probar")
    @Operation(summary = "Probar la enseñanza con Robi")
    public ResultadoPruebaDto probar(@PathVariable Long id, @Valid @RequestBody ProbarRequest solicitud) {
        return ensenanzaService.probar(id, solicitud);
    }

    /** Paso 3: caso nuevo sin ayuda y reflexión; cierra la misión. */
    @PostMapping("/{id}/transferencia")
    @Operation(summary = "Entregar el caso de transferencia")
    public ResultadoFinalDto transferencia(@PathVariable Long id, @Valid @RequestBody TransferenciaRequest solicitud) {
        return ensenanzaService.entregarTransferencia(id, solicitud);
    }
}
