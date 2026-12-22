package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.dto.ensenanza.ResultadoPruebaDto;
import cl.reverso.entity.*;
import cl.reverso.exception.ReglaNegocioException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Estrategia de las misiones de secuencia (Artes, Educación Física, Danza, Ciencias…):
 * Robi sigue las tarjetas en el orden enseñado y el servicio las compara con el orden válido.
 */
@Component
public class EjecutorSecuencia implements EjecutorEnsenanza {

    static final String CORRECTO = "CORRECTO";
    static final String FUERA_DE_ORDEN = "FUERA_DE_ORDEN";
    static final String DISTRACTOR = "DISTRACTOR";
    static final String FALTA = "FALTA";

    @Override
    public TipoEnsenanza tipo() {
        return TipoEnsenanza.SECUENCIA;
    }

    @Override
    public PruebaRobi probar(Mision mision, ProbarRequest solicitud) {
        Set<TipoPatron> activos = mision.getPatrones().stream().map(PatronError::getTipo)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TipoPatron.class)));
        List<ResultadoPruebaDto.TrazaCaso> casos = new ArrayList<>();
        boolean todosCorrectos = true;
        TipoPatron patron = null;
        Integer pasoConError = null;
        List<Paso> aGuardar = List.of();

        for (Desafio caso : mision.getDesafios()) {
            if (caso.getTipo() != TipoDesafio.PRUEBA) {
                continue;
            }
            List<Long> enviados = validar(caso, solicitud.tarjetas(), "tarjetas");
            Evaluacion ev = evaluar(caso, enviados);
            todosCorrectos &= ev.correcta();
            if (!ev.correcta() && pasoConError == null) {
                pasoConError = ev.primerError();
                patron = ev.patron() != null && activos.contains(ev.patron()) ? ev.patron() : null;
            }
            casos.add(new ResultadoPruebaDto.TrazaCaso(caso.getId(), caso.getEnunciado(), List.of(), null,
                    ev.traza(), ev.correcta(), null));
            if (aGuardar.isEmpty()) {
                Map<Long, TarjetaPaso> porId = porId(caso);
                aGuardar = new ArrayList<>();
                for (int i = 0; i < enviados.size(); i++) {
                    aGuardar.add(Paso.deTarjeta(i + 1, enviados.get(i), porId.get(enviados.get(i)).getTexto()));
                }
            }
        }
        String mensaje = todosCorrectos
                ? "¡Lo logré! Seguí tus pasos uno por uno y todo resultó."
                : "Seguí tus pasos al pie de la letra y me confundí en el paso " + pasoConError + ". ¿Me ayudas?";
        return new PruebaRobi(todosCorrectos, casos, patron, pasoConError, mensaje, null, aGuardar);
    }

    @Override
    public boolean corregir(Desafio caso, BigDecimal numero, List<Long> orden) {
        return evaluar(caso, validar(caso, orden, "orden")).correcta();
    }

    /** Las tarjetas deben ser del banco de este caso, sin repetirse. */
    static List<Long> validar(Desafio caso, List<Long> enviados, String campo) {
        if (enviados == null || enviados.isEmpty()) {
            throw new ReglaNegocioException(campo, "Elige y ordena al menos una tarjeta.");
        }
        Set<Long> delBanco = porId(caso).keySet();
        Set<Long> vistos = new HashSet<>();
        for (Long id : enviados) {
            if (!delBanco.contains(id)) {
                throw new ReglaNegocioException(campo, "Una de las tarjetas no pertenece a este caso.");
            }
            if (!vistos.add(id)) {
                throw new ReglaNegocioException(campo, "Usaste la misma tarjeta dos veces.");
            }
        }
        return enviados;
    }

    /**
     * Compara lo enseñado con el orden válido, paso a paso, y reconoce el patrón de error:
     * un distractor tiene prioridad, luego un paso omitido, luego dos pasos seguidos invertidos,
     * y si no, un orden distinto.
     */
    static Evaluacion evaluar(Desafio caso, List<Long> enviados) {
        List<Long> correcto = caso.ordenCorrecto();
        Map<Long, TarjetaPaso> porId = porId(caso);
        List<ResultadoPruebaDto.TarjetaTraza> traza = new ArrayList<>();
        Integer primerError = null;
        for (int i = 0; i < enviados.size(); i++) {
            TarjetaPaso t = porId.get(enviados.get(i));
            String estado = t.esDistractor() ? DISTRACTOR
                    : i < correcto.size() && correcto.get(i).equals(t.getId()) ? CORRECTO : FUERA_DE_ORDEN;
            if (!CORRECTO.equals(estado) && primerError == null) {
                primerError = i + 1;
            }
            traza.add(new ResultadoPruebaDto.TarjetaTraza(i + 1, t.getId(), t.getTexto(), estado));
        }
        List<Long> faltantes = correcto.stream().filter(id -> !enviados.contains(id)).toList();
        for (Long id : faltantes) {
            traza.add(new ResultadoPruebaDto.TarjetaTraza(null, id, porId.get(id).getTexto(), FALTA));
        }
        if (primerError == null && !faltantes.isEmpty()) {
            primerError = enviados.size() + 1;
        }
        boolean ok = enviados.equals(correcto);
        return new Evaluacion(ok, ok ? null : patron(enviados, correcto, porId, faltantes), ok ? null : primerError, traza);
    }

    private static TipoPatron patron(List<Long> enviados, List<Long> correcto, Map<Long, TarjetaPaso> porId,
                                     List<Long> faltantes) {
        if (enviados.stream().anyMatch(id -> porId.get(id).esDistractor())) {
            return TipoPatron.USA_DISTRACTOR;
        }
        if (!faltantes.isEmpty()) {
            return TipoPatron.OMITE_PASO;
        }
        List<Integer> distintos = new ArrayList<>();
        for (int i = 0; i < correcto.size(); i++) {
            if (!correcto.get(i).equals(enviados.get(i))) {
                distintos.add(i);
            }
        }
        if (distintos.size() == 2 && distintos.get(1) == distintos.get(0) + 1) {
            return TipoPatron.INVIERTE_ORDEN;
        }
        return TipoPatron.ORDEN_INCORRECTO;
    }

    private static Map<Long, TarjetaPaso> porId(Desafio caso) {
        return caso.getTarjetas().stream().collect(Collectors.toMap(TarjetaPaso::getId, Function.identity()));
    }

    /** Resultado de comparar una secuencia con la válida. */
    record Evaluacion(boolean correcta, TipoPatron patron, Integer primerError,
                      List<ResultadoPruebaDto.TarjetaTraza> traza) { }
}
