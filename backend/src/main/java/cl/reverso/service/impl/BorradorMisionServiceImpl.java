package cl.reverso.service.impl;

import cl.reverso.dto.ia.BorradorMisionDto;
import cl.reverso.dto.ia.BorradorMisionRequest;
import cl.reverso.dto.mision.DesafioForm;
import cl.reverso.dto.mision.PatronForm;
import cl.reverso.dto.mision.TarjetaForm;
import cl.reverso.entity.Asignatura;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoDesafio;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.entity.TipoPatron;
import cl.reverso.exception.IANoDisponibleException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.service.BorradorMisionService;
import cl.reverso.service.CuotaIAService;
import cl.reverso.service.ia.SelectorIA;
import cl.reverso.service.ia.SolicitudIA;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Implementación de {@link BorradorMisionService}. La IA escribe los textos; los precios, porcentajes
 * y resultados los pone el servidor, porque un modelo de lenguaje puede equivocarse al calcular.
 */
@Service
public class BorradorMisionServiceImpl implements BorradorMisionService {

    private static final int MAX_TOKENS = 1100;
    private static final int MIN_PASOS = 3;
    private static final TipoDesafio[] CASOS = {TipoDesafio.INICIAL, TipoDesafio.PRUEBA, TipoDesafio.TRANSFERENCIA};
    private static final int[] PORCENTAJES = {10, 15, 20, 25, 30, 35, 40};

    private static final String INSTRUCCIONES = """
            Ayudas a docentes de Chile a crear misiones para estudiantes de 7° básico a 4° medio.
            En cada misión el estudiante le enseña un procedimiento a un robot llamado Robi.
            Escribe en español de Chile, con contenido correcto, seguro y adecuado para la edad.
            El contexto lo dice Robi en primera persona, en 2 o 3 frases, y le pide ayuda al estudiante. No saluda a Robi.
            Ejemplo: "Mañana corro con mis amigos en la plaza y no sé cómo preparar el cuerpo. ¿Me enseñas?"
            Responde solo con un JSON válido, sin texto antes ni después, con estos campos:
            """;

    private final AsignaturaRepository asignaturas;
    private final SelectorIA selector;
    private final CuotaIAService cuota;
    private final ObjectMapper mapper;

    public BorradorMisionServiceImpl(AsignaturaRepository asignaturas, SelectorIA selector, CuotaIAService cuota,
                                     ObjectMapper mapper) {
        this.asignaturas = asignaturas;
        this.selector = selector;
        this.cuota = cuota;
        this.mapper = mapper;
    }

    @Override
    public BorradorMisionDto proponer(BorradorMisionRequest s) {
        Asignatura asignatura = asignaturas.findById(s.asignaturaId())
                .orElseThrow(() -> new ReglaNegocioException("asignaturaId", "Elige una asignatura de la lista."));
        boolean calculo = s.tipoEnsenanza() == TipoEnsenanza.CALCULO;
        if (calculo && s.tipoCalculo() == null) {
            throw new ReglaNegocioException("tipoCalculo", "Elige si la misión es de descuento o de aumento.");
        }
        cuota.consumir();
        try {
            SelectorIA.Respuesta r = selector.responder(cuota.plan(), new SolicitudIA(
                    INSTRUCCIONES + (calculo ? FORMATO_CALCULO : FORMATO_SECUENCIA),
                    List.of(new SolicitudIA.Turno("user", "Asignatura: " + asignatura.getNombre() + "\nTema: " + s.tema().trim()
                            + (calculo ? "\nTipo: " + s.tipoCalculo().getEtiqueta() + " en porcentaje" : ""))),
                    calculo ? ESQUEMA_CALCULO : ESQUEMA_SECUENCIA, MAX_TOKENS));
            JsonNode json = leer(r.texto());
            List<DesafioForm> desafios = calculo ? casosDeCalculo(json, s.tipoCalculo()) : casosDeSecuencia(json);
            return new BorradorMisionDto(texto(json, "titulo", 80), texto(json, "objetivo", 200),
                    texto(json, "contexto", 600), s.asignaturaId(), s.tipoEnsenanza(),
                    calculo ? s.tipoCalculo() : null, desafios, patrones(s.tipoEnsenanza()), r.proveedor().nombre());
        } catch (IANoDisponibleException e) {
            cuota.devolver();
            throw e;
        }
    }

    private static final String FORMATO_CALCULO = """
            {"titulo": máximo 60 caracteres, "objetivo": qué aprenderá el estudiante,
             "contexto": situación, "objetos": 3 cosas distintas que se compran, con artículo, como "una mochila"}
            No escribas precios ni porcentajes en ningún campo, tampoco en el contexto.
            """;
    private static final String FORMATO_SECUENCIA = """
            {"titulo": máximo 60 caracteres, "objetivo": qué aprenderá el estudiante, "contexto": situación,
             "casos": 3 casos distintos del mismo tema, cada uno con
               {"enunciado": pregunta del caso, "pasos": 4 o 5 pasos de máximo 8 palabras, en el orden correcto,
                "distractor": un paso creíble, también corto, que NO corresponde}}
            El orden de los pasos debe ser único: cada paso necesita que el anterior esté hecho.
            """;

    private static final Map<String, Object> TEXTO = Map.of("type", "string");
    private static final Map<String, Object> ESQUEMA_CALCULO = objeto(Map.of("titulo", TEXTO, "objetivo", TEXTO,
            "contexto", TEXTO, "objetos", Map.of("type", "array", "items", TEXTO, "minItems", 3, "maxItems", 3)));
    private static final Map<String, Object> ESQUEMA_SECUENCIA = objeto(Map.of("titulo", TEXTO, "objetivo", TEXTO,
            "contexto", TEXTO, "casos", Map.of("type", "array", "minItems", 3, "maxItems", 3,
                    "items", objeto(Map.of("enunciado", TEXTO, "distractor", TEXTO,
                            "pasos", Map.of("type", "array", "items", TEXTO, "minItems", 4, "maxItems", 5))))));

    private static Map<String, Object> objeto(Map<String, Object> propiedades) {
        return Map.of("type", "object", "properties", propiedades, "required", List.copyOf(propiedades.keySet()));
    }

    /** Algunos modelos rodean el JSON con texto o con ```: se toma desde la primera llave hasta la última. */
    private JsonNode leer(String respuesta) {
        int inicio = respuesta.indexOf('{');
        int fin = respuesta.lastIndexOf('}');
        try {
            if (inicio >= 0 && fin > inicio) {
                return mapper.readTree(respuesta.substring(inicio, fin + 1));
            }
        } catch (JsonProcessingException e) {
            throw incompleto(e);
        }
        throw incompleto(null);
    }

    private static List<DesafioForm> casosDeCalculo(JsonNode json, TipoCalculo tipo) {
        List<String> objetos = textos(json.path("objetos"), 60);
        if (objetos.size() < CASOS.length) {
            throw incompleto(null);
        }
        List<DesafioForm> casos = new ArrayList<>();
        ThreadLocalRandom azar = ThreadLocalRandom.current();
        for (int i = 0; i < CASOS.length; i++) {
            // Rangos separados por caso: precios siempre distintos y múltiplos de $1.000.
            int precio = (5 + i * 15 + azar.nextInt(15)) * 1000;
            int porcentaje = tipo == TipoCalculo.AUMENTO && i == 1 ? 19 : PORCENTAJES[azar.nextInt(PORCENTAJES.length)];
            String enunciado = "Robi quiere comprar %s que cuesta $%s y tiene %d %% de %s. ¿Cuánto paga al final?"
                    .formatted(objetos.get(i), "%,d".formatted(precio).replace(',', '.'), porcentaje,
                            tipo == TipoCalculo.DESCUENTO ? "descuento" : "recargo");
            casos.add(new DesafioForm(CASOS[i], enunciado, BigDecimal.valueOf(precio), BigDecimal.valueOf(porcentaje)));
        }
        return casos;
    }

    private static List<DesafioForm> casosDeSecuencia(JsonNode json) {
        List<DesafioForm> casos = new ArrayList<>();
        for (int i = 0; i < CASOS.length; i++) {
            JsonNode caso = json.path("casos").path(i);
            List<String> pasos = textos(caso.path("pasos"), 120);
            if (pasos.size() < MIN_PASOS) {
                throw incompleto(null);
            }
            List<TarjetaForm> tarjetas = new ArrayList<>(pasos.stream().limit(MisionServiceImpl.MAX_TARJETAS)
                    .map(p -> new TarjetaForm(p, false)).toList());
            String distractor = caso.path("distractor").asText("").strip();
            if (distractor.length() >= 2 && pasos.stream().noneMatch(distractor::equalsIgnoreCase)) {
                tarjetas.add(new TarjetaForm(cortar(distractor, 120), true));
            }
            casos.add(new DesafioForm(CASOS[i], texto(caso, "enunciado", 300), null, null, tarjetas));
        }
        return casos;
    }

    private static List<PatronForm> patrones(TipoEnsenanza tipo) {
        return Arrays.stream(TipoPatron.values()).filter(p -> p.aplicaA(tipo))
                .map(p -> new PatronForm(p, p.getPreguntaSugerida())).toList();
    }

    private static List<String> textos(JsonNode lista, int max) {
        List<String> salida = new ArrayList<>();
        lista.forEach(n -> {
            String t = cortar(n.asText("").strip(), max);
            if (t.length() >= 2 && salida.stream().noneMatch(t::equalsIgnoreCase)) {
                salida.add(t);
            }
        });
        return salida;
    }

    private static String texto(JsonNode json, String campo, int max) {
        String t = json.path(campo).asText("").strip();
        if (t.isEmpty()) {
            throw incompleto(null);
        }
        return cortar(t, max);
    }

    private static String cortar(String t, int max) { return t.length() <= max ? t : t.substring(0, max).strip(); }

    private static IANoDisponibleException incompleto(Throwable causa) {
        return new IANoDisponibleException("La IA devolvió un borrador incompleto. Intenta de nuevo o cambia el tema.", causa);
    }
}
