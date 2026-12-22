package cl.reverso.service.ia;

import cl.reverso.config.IAProperties;
import cl.reverso.document.ConversacionTutor.Origen;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Plan gratis: modelo abierto en Ollama, dentro del mismo Docker Compose. Los textos no salen del equipo. */
@Component
public class ProveedorLocal implements ProveedorIA {

    private final RestClient http;
    private final String modelo;

    public ProveedorLocal(RestClient.Builder builder, IAProperties propiedades) {
        this.http = ClienteHttp.crear(builder, propiedades.local().url(), propiedades.local().espera());
        this.modelo = propiedades.local().modelo();
    }

    @Override
    public String nombre() { return "IA local (" + modelo + ")"; }

    @Override
    public Origen origen() { return Origen.IA_LOCAL; }

    @Override
    public boolean configurado() { return true; }

    @Override
    public String responder(SolicitudIA s) {
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", s.sistema()));
        s.turnos().forEach(t -> mensajes.add(Map.of("role", t.rol(), "content", t.texto())));
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("model", modelo);
        cuerpo.put("messages", mensajes);
        cuerpo.put("stream", false);
        cuerpo.put("think", false);
        cuerpo.put("options", Map.of("temperature", 0.4, "num_predict", s.maxTokens()));
        if (s.esquema() != null) {
            cuerpo.put("format", s.esquema());
        }
        JsonNode r = http.post().uri("/api/chat").contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .retrieve().body(JsonNode.class);
        return r == null ? "" : r.path("message").path("content").asText("");
    }
}
