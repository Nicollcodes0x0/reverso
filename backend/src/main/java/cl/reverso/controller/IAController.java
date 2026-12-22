package cl.reverso.controller;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ia.*;
import cl.reverso.service.BorradorMisionService;
import cl.reverso.service.CuotaIAService;
import cl.reverso.service.TrazaService;
import cl.reverso.service.TutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Funciones de IA: tutor del estudiante, borradores del docente, plan y datos guardados en MongoDB. */
@RestController
@RequestMapping("/api")
@Tag(name = "IA")
public class IAController {

    private final TutorService tutorService;
    private final BorradorMisionService borradorService;
    private final CuotaIAService cuotaService;
    private final TrazaService trazaService;

    public IAController(TutorService tutorService, BorradorMisionService borradorService,
                        CuotaIAService cuotaService, TrazaService trazaService) {
        this.tutorService = tutorService;
        this.borradorService = borradorService;
        this.cuotaService = cuotaService;
        this.trazaService = trazaService;
    }

    @GetMapping("/ia/estado")
    @PreAuthorize("hasAnyRole('ESTUDIANTE', 'DOCENTE')")
    @Operation(summary = "Mi plan y las consultas que me quedan hoy")
    public EstadoIADto estado() {
        return cuotaService.estado();
    }

    @GetMapping("/estudiante/misiones/{id}/tutor")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Operation(summary = "Mi conversación con el tutor en una misión")
    public ConversacionDto conversacion(@PathVariable Long id) {
        return tutorService.conversacion(id);
    }

    @PostMapping("/estudiante/misiones/{id}/tutor")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @Operation(summary = "Escribirle al tutor")
    public ConversacionDto enviar(@PathVariable Long id, @Valid @RequestBody MensajeTutorRequest solicitud) {
        return tutorService.enviar(id, solicitud.mensaje());
    }

    /** Propone un borrador sin guardarlo: el docente lo revisa en el formulario. */
    @PostMapping("/docente/ia/borrador-mision")
    @PreAuthorize("hasRole('DOCENTE')")
    @Operation(summary = "Proponer un borrador de misión con IA")
    public BorradorMisionDto borrador(@Valid @RequestBody BorradorMisionRequest solicitud) {
        return borradorService.proponer(solicitud);
    }

    @GetMapping("/docente/ia/conversaciones")
    @PreAuthorize("hasRole('DOCENTE')")
    @Operation(summary = "Conversaciones de mis estudiantes con el tutor")
    public PaginaDto<ConversacionDto> conversaciones(
            @ParameterObject @PageableDefault(size = 10, sort = "actualizadaEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return tutorService.delDocente(pageable);
    }

    @GetMapping("/docente/misiones/{id}/trazas")
    @PreAuthorize("hasRole('DOCENTE')")
    @Operation(summary = "Pruebas de Robi en una misión, paso a paso")
    public PaginaDto<TrazaDto> trazas(@PathVariable Long id,
            @ParameterObject @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return trazaService.deMision(id, pageable);
    }

    @PostMapping("/docente/ia/premium")
    @PreAuthorize("hasRole('DOCENTE')")
    @Operation(summary = "Activar el plan premium con un código")
    public EstadoIADto activarPremium(@Valid @RequestBody ActivarPremiumRequest solicitud) {
        return cuotaService.activarPremium(solicitud.codigo());
    }

    @DeleteMapping("/docente/ia/premium")
    @PreAuthorize("hasRole('DOCENTE')")
    @Operation(summary = "Volver al plan gratis")
    public EstadoIADto volverAGratis() {
        return cuotaService.volverAGratis();
    }
}
