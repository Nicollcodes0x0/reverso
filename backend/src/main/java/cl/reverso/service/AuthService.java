package cl.reverso.service;

import cl.reverso.dto.auth.AuthResponse;
import cl.reverso.dto.auth.LoginRequest;
import cl.reverso.dto.auth.RegistroRequest;
import cl.reverso.dto.auth.UsuarioDto;

/** Registro e inicio de sesión de estudiantes y docentes. */
public interface AuthService {

    /**
     * Crea la cuenta y devuelve un token listo para usar.
     * Estudiante: se inscribe en el curso del código. Docente: se le crea su primer curso.
     */
    AuthResponse registrar(RegistroRequest solicitud);

    AuthResponse iniciarSesion(LoginRequest solicitud);

    UsuarioDto usuarioActual();
}
