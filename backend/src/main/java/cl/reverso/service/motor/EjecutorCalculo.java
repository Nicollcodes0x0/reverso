package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.PasoForm;
import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.dto.ensenanza.ResultadoPruebaDto;
import cl.reverso.entity.*;
import cl.reverso.exception.ReglaNegocioException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/** Estrategia de las misiones de cálculo: Robi ejecuta operaciones con BigDecimal. */
@Component
public class EjecutorCalculo implements EjecutorEnsenanza {

    private final EjecutorProcedimientoService ejecutor;
    private final DetectorPatronService detector;

    public EjecutorCalculo(EjecutorProcedimientoService ejecutor, DetectorPatronService detector) {
        this.ejecutor = ejecutor;
        this.detector = detector;
    }

    @Override
    public TipoEnsenanza tipo() {
        return TipoEnsenanza.CALCULO;
    }

    @Override
    public PruebaRobi probar(Mision mision, ProbarRequest solicitud) {
        List<PasoForm> pasos = solicitud.pasos();
        if (pasos == null || pasos.isEmpty()) {
            throw new ReglaNegocioException("pasos", "Enséñale al menos un paso a Robi.");
        }
        ejecutor.validarEstructura(pasos);

        Set<TipoPatron> activos = mision.getPatrones().stream().map(PatronError::getTipo)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TipoPatron.class)));
        List<ResultadoPruebaDto.TrazaCaso> casos = new ArrayList<>();
        boolean todosCorrectos = true;
        TipoPatron patron = null;
        String errorEjecucion = null;
        Integer pasoConError = null;
        BigDecimal primerResultado = null;

        for (Desafio caso : mision.getDesafios()) {
            if (caso.getTipo() != TipoDesafio.PRUEBA) {
                continue;
            }
            ResultadoEjecucion r = ejecutor.ejecutar(pasos, caso.getPrecio(), caso.getPorcentaje());
            boolean correcto = !r.tieneError() && coincide(r.resultado(), caso.getResultadoEsperado());
            todosCorrectos &= correcto;
            if (primerResultado == null) {
                primerResultado = r.resultado();
            }
            if (!correcto && patron == null && errorEjecucion == null) {
                errorEjecucion = r.error();
                pasoConError = r.tieneError() ? r.pasos().size() + 1 : null;
                patron = detector.detectar(r.resultado(), mision.getTipoCalculo(), caso.getPrecio(),
                        caso.getPorcentaje(), activos).orElse(null);
            }
            casos.add(new ResultadoPruebaDto.TrazaCaso(caso.getId(), caso.getEnunciado(),
                    r.pasos().stream().map(p -> new ResultadoPruebaDto.PasoTraza(p.orden(), p.operacion(),
                            p.operandoA(), p.valorA(), p.operandoB(), p.valorB(), p.resultado())).toList(),
                    r.resultado(), List.of(), correcto, r.error()));
        }

        List<Paso> aGuardar = new ArrayList<>();
        for (int i = 0; i < pasos.size(); i++) {
            PasoForm p = pasos.get(i);
            aGuardar.add(new Paso(i + 1, p.operacion(), p.operandoA().trim(), p.operandoB().trim()));
        }
        return new PruebaRobi(todosCorrectos, casos, patron, todosCorrectos ? null : pasoConError,
                mensaje(todosCorrectos, errorEjecucion), primerResultado, aGuardar);
    }

    @Override
    public boolean corregir(Desafio caso, BigDecimal numero, List<Long> orden) {
        if (numero == null) {
            throw new ReglaNegocioException("respuesta", "Escribe tu respuesta.");
        }
        return coincide(numero, caso.getResultadoEsperado());
    }

    /** Se compara en pesos enteros: 16000 y 16000,4 cuentan como la misma respuesta. */
    public static boolean coincide(BigDecimal respuesta, BigDecimal esperado) {
        return respuesta != null && TipoCalculo.redondear(respuesta).compareTo(esperado) == 0;
    }

    private static String mensaje(boolean correcta, String errorEjecucion) {
        if (correcta) {
            return "¡Lo logré! Con tus pasos pagué lo justo en todos los casos.";
        }
        if (errorEjecucion != null) {
            return "Me confundí: " + errorEjecucion;
        }
        return "Hice exactamente lo que me enseñaste, pero el total no calza. ¿Me ayudas a encontrar el error?";
    }
}
