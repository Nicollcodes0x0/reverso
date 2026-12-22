package cl.reverso.controller;

import cl.reverso.dto.auth.AuthResponse;
import cl.reverso.dto.auth.LoginRequest;
import cl.reverso.dto.auth.RegistroRequest;
import cl.reverso.dto.auth.UsuarioDto;
import cl.reverso.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Registro, inicio de sesión y datos del usuario autenticado.
 * Controlador delgado: valida el DTO y delega en {@link AuthService}.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Crea una cuenta de estudiante (con código de curso) o de docente y devuelve su token. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un estudiante o un docente")
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest solicitud) {
        return authService.registrar(solicitud);
    }

    /** Verifica las credenciales y entrega un JWT con expiración. */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión")
    public AuthResponse login(@Valid @RequestBody LoginRequest solicitud) {
        return authService.iniciarSesion(solicitud);
    }

    /** Datos del usuario dueño del token. */
    @GetMapping("/yo")
    @Operation(summary = "Usuario autenticado")
    public UsuarioDto yo() {
        return authService.usuarioActual();
    }
}
