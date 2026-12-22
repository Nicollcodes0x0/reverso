package cl.reverso.security;

import cl.reverso.entity.Rol;
import cl.reverso.exception.AccesoDenegadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Entrega el id y el rol del usuario autenticado leyendo el JWT.
 * Los servicios lo usan para verificar que cada recurso pertenece a quien lo pide.
 */
@Component
public class UsuarioActual {

    public Long id() {
        return token().getToken().getSubject() == null ? null : Long.valueOf(token().getToken().getSubject());
    }

    public Rol rol() {
        return Rol.valueOf(token().getToken().getClaimAsString(TokenService.CLAIM_ROL));
    }

    public String email() {
        return token().getToken().getClaimAsString("email");
    }

    private JwtAuthenticationToken token() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            return jwt;
        }
        throw new AccesoDenegadoException("Debes iniciar sesión.");
    }
}
