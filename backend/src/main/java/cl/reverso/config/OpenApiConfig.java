package cl.reverso.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación OpenAPI (Swagger UI en /swagger-ui.html) con el botón «Authorize» para el JWT. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reversoOpenApi() {
        return new OpenAPI()
                .info(new Info().title("REVERSO API")
                        .description("Aprender enseñando: el estudiante enseña a Robi un procedimiento de cualquier asignatura.")
                        .version("0.3.0"))
                .components(new Components().addSecuritySchemes("jwt",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("jwt"));
    }
}
