package cl.reverso.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuración del token (reverso.jwt.*). El secreto llega por la variable
 * de entorno JWT_SECRET; nunca se escribe en el código.
 */
@ConfigurationProperties(prefix = "reverso.jwt")
public record JwtProperties(String secret, Duration expiracion) {

    public JwtProperties {
        if (expiracion == null) {
            expiracion = Duration.ofHours(8);
        }
    }
}
