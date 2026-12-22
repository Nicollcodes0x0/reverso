package cl.reverso.dto.auth;

import java.time.Instant;

/** Respuesta de login y registro: token JWT y datos básicos del usuario. */
public record AuthResponse(String token, Instant expiraEn, UsuarioDto usuario) {
}
