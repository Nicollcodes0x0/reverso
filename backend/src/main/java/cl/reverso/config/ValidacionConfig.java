package cl.reverso.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/** Hace que Bean Validation tome sus mensajes en español desde messages.properties. */
@Configuration
public class ValidacionConfig {

    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean validador = new LocalValidatorFactoryBean();
        validador.setValidationMessageSource(messageSource);
        return validador;
    }
}
