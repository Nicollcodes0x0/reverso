package cl.reverso.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;

/**
 * Activa Spring Data Auditing. El auditor es el correo del usuario autenticado
 * (sale del JWT); en procesos sin usuario, como los datos semilla, queda «sistema».
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditor")
public class AuditoriaConfig {

    @Bean
    public AuditorAware<String> auditor() {
        return () -> {
            if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jwt) {
                return Optional.ofNullable(jwt.getToken().getClaimAsString("email"));
            }
            return Optional.of("sistema");
        };
    }
}
