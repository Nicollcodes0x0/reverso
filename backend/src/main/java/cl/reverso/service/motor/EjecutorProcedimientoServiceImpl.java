package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.PasoForm;
import cl.reverso.entity.Operacion;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.exception.ReglaNegocioException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del intérprete de pasos. Usa BigDecimal con 20 dígitos de
 * precisión para no perder centavos en cálculos intermedios, y redondea a
 * pesos enteros solo el resultado final (RNF04).
 */
@Service
public class EjecutorProcedimientoServiceImpl implements EjecutorProcedimientoService {

    private static final MathContext PRECISION = new MathContext(20, RoundingMode.HALF_UP);
    private static final String PREFIJO_PASO = "paso:";

    @Override
    public void validarEstructura(List<PasoForm> pasos) {
        for (int i = 0; i < pasos.size(); i++) {
            validarReferencia(pasos.get(i).operandoA(), i, "operandoA");
            validarReferencia(pasos.get(i).operandoB(), i, "operandoB");
        }
    }

    private void validarReferencia(String operando, int indice, String campo) {
        if (operando.startsWith(PREFIJO_PASO)) {
            int referido = Integer.parseInt(operando.substring(PREFIJO_PASO.length()));
            int numeroDePaso = indice + 1;
            if (referido >= numeroDePaso) {
                throw new ReglaNegocioException("pasos[" + indice + "]." + campo,
                        "El paso " + numeroDePaso + " solo puede usar resultados de pasos anteriores.");
            }
        }
    }

    @Override
    public ResultadoEjecucion ejecutar(List<PasoForm> pasos, BigDecimal precio, BigDecimal porcentaje) {
        List<BigDecimal> resultados = new ArrayList<>();
        List<PasoEjecutado> traza = new ArrayList<>();
        for (int i = 0; i < pasos.size(); i++) {
            PasoForm paso = pasos.get(i);
            BigDecimal a = resolver(paso.operandoA(), precio, porcentaje, resultados);
            BigDecimal b = resolver(paso.operandoB(), precio, porcentaje, resultados);
            if (paso.operacion() == Operacion.DIVIDIR && b.signum() == 0) {
                return new ResultadoEjecucion(traza, null,
                        "En el paso " + (i + 1) + " me pediste dividir por cero y eso no se puede.");
            }
            BigDecimal resultado = operar(paso.operacion(), a, b);
            resultados.add(resultado);
            traza.add(new PasoEjecutado(i + 1, paso.operacion(), paso.operandoA(), mostrar(a),
                    paso.operandoB(), mostrar(b), mostrar(resultado)));
        }
        BigDecimal ultimo = resultados.get(resultados.size() - 1);
        return new ResultadoEjecucion(traza, TipoCalculo.redondear(ultimo), null);
    }

    private BigDecimal resolver(String operando, BigDecimal precio, BigDecimal porcentaje,
                                List<BigDecimal> resultados) {
        return switch (operando) {
            case "precio" -> precio;
            case "porcentaje" -> porcentaje;
            default -> operando.startsWith(PREFIJO_PASO)
                    ? resultados.get(Integer.parseInt(operando.substring(PREFIJO_PASO.length())) - 1)
                    : new BigDecimal(operando);
        };
    }

    private BigDecimal operar(Operacion operacion, BigDecimal a, BigDecimal b) {
        return switch (operacion) {
            case SUMAR -> a.add(b, PRECISION);
            case RESTAR -> a.subtract(b, PRECISION);
            case MULTIPLICAR -> a.multiply(b, PRECISION);
            case DIVIDIR -> a.divide(b, PRECISION);
        };
    }

    /** Valor legible para la traza: hasta 2 decimales y sin ceros sobrantes. */
    private BigDecimal mostrar(BigDecimal valor) {
        BigDecimal redondeado = valor.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return redondeado.scale() < 0 ? redondeado.setScale(0) : redondeado;
    }
}
