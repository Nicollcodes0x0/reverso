package cl.reverso.service.ia;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/** Cliente HTTP con tiempos de espera: una IA lenta no puede dejar colgado al servidor. */
final class ClienteHttp {

    private static final Duration CONEXION = Duration.ofSeconds(3);

    private ClienteHttp() { }

    static RestClient crear(RestClient.Builder builder, String url, Duration espera) {
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1).connectTimeout(CONEXION).build());
        fabrica.setReadTimeout(espera);
        return builder.clone().requestFactory(fabrica).baseUrl(url.replaceAll("/+$", "")).build();
    }
}
