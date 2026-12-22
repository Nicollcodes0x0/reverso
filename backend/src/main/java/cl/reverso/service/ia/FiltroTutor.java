package cl.reverso.service.ia;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas de seguridad del tutor que no dependen del modelo: reconocer un mensaje que necesita a una
 * persona adulta y descartar una respuesta que revele la solución.
 */
@Component
public class FiltroTutor {

    /** Dos tarjetas sueltas pueden ser parte de una pregunta; tres en orden ya son la solución. */
    private static final int TARJETAS_EN_ORDEN = 3;

    private static final Pattern RIESGO = Pattern.compile(
            "suicid|me quiero morir|quiero morir|no quiero vivir|matarme|hacerme dano|me hago dano|cortarme|"
                    + "autolesi|me pegan|me golpea|abus(a|o|an|aron) de mi|me toca(n|ron)? sin");

    public boolean necesitaPersonaAdulta(String mensaje) {
        return RIESGO.matcher(normalizar(mensaje)).find();
    }

    public boolean revelaSolucion(String respuesta, ContextoTutor.Soluciones soluciones) {
        String sinSeparadores = respuesta.replaceAll("(?<=\\d)[.,\\s](?=\\d{3}(?!\\d))", "");
        boolean cifra = soluciones.resultados().stream()
                .anyMatch(r -> Pattern.compile("(?<!\\d)" + r + "(?!\\d)").matcher(sinSeparadores).find());
        return cifra || soluciones.pasos().stream().anyMatch(pasos -> nombraEnOrden(respuesta, pasos));
    }

    private static boolean nombraEnOrden(String respuesta, List<String> pasos) {
        String texto = normalizar(respuesta);
        int desde = 0;
        int seguidas = 0;
        for (String paso : pasos) {
            int pos = texto.indexOf(normalizar(paso), desde);
            if (pos >= 0) {
                seguidas++;
                desde = pos + 1;
            }
        }
        return seguidas >= Math.min(TARJETAS_EN_ORDEN, pasos.size());
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
