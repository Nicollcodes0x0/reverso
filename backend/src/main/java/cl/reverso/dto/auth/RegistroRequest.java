package cl.reverso.dto.auth;

import cl.reverso.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Formulario de registro. El código de curso es obligatorio para estudiantes;
 * esa regla depende del rol, por eso se verifica en AuthService.
 */
public record RegistroRequest(
        @NotBlank @Size(min = 2, max = 80) String nombre,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 8, max = 64)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "{validacion.password}")
        String password,
        @NotNull Rol rol,
        @Size(max = 20) String codigoCurso,
        @Size(max = 60) String asignatura) {
}
