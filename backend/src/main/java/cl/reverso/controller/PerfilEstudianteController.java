package cl.reverso.controller;

import cl.reverso.dto.estudiante.CompaneroForm;
import cl.reverso.dto.estudiante.PerfilEstudianteDto;
import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.service.PerfilEstudianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** E29: el robot del estudiante (Robi o Rubí), su nombre y cómo le hablamos. */
@RestController
@RequestMapping("/api/estudiante/perfil")
@PreAuthorize("hasRole('ESTUDIANTE')")
@Tag(name = "Perfil (estudiante)")
public class PerfilEstudianteController {

    private final PerfilEstudianteService perfilService;

    public PerfilEstudianteController(PerfilEstudianteService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    @Operation(summary = "Mi perfil y mi robot")
    public PerfilEstudianteDto perfil() {
        return perfilService.perfil();
    }

    /** Catálogo de asignaturas para el cuaderno. */
    @GetMapping("/asignaturas")
    @Operation(summary = "Asignaturas disponibles")
    public List<AsignaturaDto> asignaturas() {
        return perfilService.asignaturas();
    }

    @PutMapping("/companero")
    @Operation(summary = "Elegir o cambiar mi robot")
    public PerfilEstudianteDto elegir(@Valid @RequestBody CompaneroForm form) {
        return perfilService.elegirCompanero(form);
    }
}
