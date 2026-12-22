package cl.reverso.service.ia;

import cl.reverso.config.IAProperties;
import cl.reverso.document.ConversacionTutor.Origen;
import cl.reverso.entity.PlanIA;
import cl.reverso.exception.IANoDisponibleException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Habla por HTTP real con un servidor de mentira: verifica formato, autorización y respaldo. */
class ProveedoresIATest {

    private static final SolicitudIA SOLICITUD = new SolicitudIA("Eres un tutor",
            List.of(new SolicitudIA.Turno("user", "hola")), null, 50);

    private final Map<String, String> recibido = new ConcurrentHashMap<>();
    private HttpServer servidor;
    private String url;

    @BeforeEach
    void levantar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        url = "http://localhost:" + servidor.getAddress().getPort();
        servidor.start();
    }

    @AfterEach
    void apagar() { servidor.stop(0); }

    private void responder(String ruta, int estado, String json) {
        servidor.createContext(ruta, x -> {
            recibido.put(ruta, new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String auth = x.getRequestHeaders().getFirst("Authorization");
            recibido.put("auth", auth == null ? "" : auth);
            byte[] cuerpo = json.getBytes(StandardCharsets.UTF_8);
            x.getResponseHeaders().add("Content-Type", "application/json");
            x.sendResponseHeaders(estado, cuerpo.length);
            x.getResponseBody().write(cuerpo);
            x.close();
        });
    }

    private SelectorIA selector(String clavePremium) {
        IAProperties p = new IAProperties(new IAProperties.Local(url, "modelo-local", Duration.ofSeconds(2)),
                new IAProperties.Premium(url + "/v1", "modelo-pago", clavePremium, Duration.ofSeconds(2), ""),
                new IAProperties.Limites(1, 1, 1, 1));
        return new SelectorIA(new ProveedorLocal(RestClient.builder(), p), new ProveedorPremium(RestClient.builder(), p));
    }

    @Test
    void elPlanGratisUsaElModeloLocal() {
        responder("/api/chat", 200, "{\"message\":{\"content\":\" ¿Qué parte es? \"}}");
        SelectorIA.Respuesta r = selector("clave").responder(PlanIA.GRATIS, SOLICITUD);
        assertThat(r.texto()).isEqualTo("¿Qué parte es?");
        assertThat(r.proveedor().origen()).isEqualTo(Origen.IA_LOCAL);
        assertThat(recibido.get("/api/chat")).contains("\"stream\":false", "modelo-local", "Eres un tutor");
        assertThat(recibido.get("auth")).isEmpty();
    }

    @Test
    void elPlanPremiumEnviaLaClave() {
        responder("/v1/chat/completions", 200, "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}");
        assertThat(selector("clave").responder(PlanIA.PREMIUM, SOLICITUD).proveedor().origen()).isEqualTo(Origen.IA_PREMIUM);
        assertThat(recibido.get("auth")).isEqualTo("Bearer clave");
    }

    @Test
    void siElPremiumFallaRespondeElLocal() {
        responder("/v1/chat/completions", 500, "{}");
        responder("/api/chat", 200, "{\"message\":{\"content\":\"respaldo\"}}");
        assertThat(selector("clave").responder(PlanIA.PREMIUM, SOLICITUD).texto()).isEqualTo("respaldo");
    }

    @Test
    void sinClaveElPremiumUsaElLocal() {
        assertThat(selector("").principal(PlanIA.PREMIUM).origen()).isEqualTo(Origen.IA_LOCAL);
    }

    @Test
    void siNadieRespondeAvisa() {
        assertThatThrownBy(() -> selector("").responder(PlanIA.GRATIS, SOLICITUD)).isInstanceOf(IANoDisponibleException.class);
    }
}
