package cl.reverso.service.ia;

import cl.reverso.config.IAProperties;
import cl.reverso.document.ConversacionTutor.Origen;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Plan premium: proveedor pagado con el formato «chat completions». La dirección, el modelo y la
 * clave se configuran en el archivo .env. Debe ser un proveedor cuyos términos permitan apps para menores.
 */
@Component
public class ProveedorPremium implements ProveedorIA {

    private final RestClient http;
    private final IAProperties.Premium propiedades;

    public ProveedorPremium(RestClient.Builder builder, IAProperties propiedades) {
        this.propiedades = propiedades.premium();
        this.http = this.propiedades.configurado()
                ? ClienteHttp.crear(builder, this.propiedades.url(), this.propiedades.espera()) : null;
    }

    @Override
    public String nombre() { return "IA premium (" + propiedades.modelo() + ")"; }

    @Override
    public Origen origen() { return Origen.IA_PREMIUM; }

    @Override
    public boolean configurado() { return propiedades.configurado(); }

    @Override
    public String responder(SolicitudIA s) {
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", s.sistema()));
        s.turnos().forEach(t -> mensajes.add(Map.of("role", t.rol(), "content", t.texto())));
        JsonNode r = http.post().uri("/chat/completions").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + propiedades.clave())
                .body(Map.of("model", propiedades.modelo(), "messages", mensajes, "max_completion_tokens", s.maxTokens()))
                .retrieve().body(JsonNode.class);
        return r == null ? "" : r.path("choices").path(0).path("message").path("content").asText("");
    }
}
