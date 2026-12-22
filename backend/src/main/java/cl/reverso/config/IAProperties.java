package cl.reverso.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/** Configuración de la IA ({@code reverso.ia.*}). Las claves llegan solo por variables de entorno. */
@ConfigurationProperties("reverso.ia")
public record IAProperties(@DefaultValue Local local, @DefaultValue Premium premium, @DefaultValue Limites limites) {

    /** Modelo abierto que corre en el mismo equipo con Ollama: gratis y sin enviar datos afuera. */
    public record Local(@DefaultValue("http://localhost:11434") String url, @DefaultValue("gemma4:e2b") String modelo,
                        @DefaultValue("170s") Duration espera) { }

    /** Proveedor pagado con API compatible con «chat completions». Queda apagado si falta algún dato. */
    public record Premium(@DefaultValue("") String url, @DefaultValue("") String modelo, @DefaultValue("") String clave,
                          @DefaultValue("30s") Duration espera, @DefaultValue("") String codigo) {

        public boolean configurado() { return !url.isBlank() && !modelo.isBlank() && !clave.isBlank(); }

        /** Sin la clave, para que nunca aparezca en un log. */
        @Override
        public String toString() { return "Premium[url=" + url + ", modelo=" + modelo + "]"; }
    }

    /** Consultas por persona y por día. */
    public record Limites(@DefaultValue("15") int gratisEstudiante, @DefaultValue("5") int gratisDocente,
                          @DefaultValue("60") int premiumEstudiante, @DefaultValue("40") int premiumDocente) { }
}
