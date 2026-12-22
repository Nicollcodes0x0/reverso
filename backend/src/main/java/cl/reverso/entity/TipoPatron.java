package cl.reverso.entity;

import java.math.BigDecimal;

/**
 * Errores típicos que el docente puede activar en una misión. Cada patrón indica
 * a qué tipo de enseñanza aplica.
 * <ul>
 *   <li>CALCULO: cada patrón sabe qué resultado produciría ese error, así el detector lo
 *       reconoce comparando cifras, sin interpretar texto libre.</li>
 *   <li>SECUENCIA: el detector compara el orden enseñado con el orden válido
 *       (pasos invertidos, un paso omitido, un distractor o un orden distinto).</li>
 * </ul>
 */
public enum TipoPatron {

    PORCENTAJE_COMO_PESOS(TipoEnsenanza.CALCULO,
            "Suma o resta el % directo al precio",
            "¿El número del porcentaje representa pesos o una parte del precio?") {
        @Override
        public BigDecimal resultadoErroneo(TipoCalculo tipo, BigDecimal precio, BigDecimal porcentaje) {
            return TipoCalculo.redondear(tipo == TipoCalculo.DESCUENTO
                    ? precio.subtract(porcentaje) : precio.add(porcentaje));
        }
    },
    SOLO_CALCULA_EL_PORCENTAJE(TipoEnsenanza.CALCULO,
            "Confunde la parte con el total",
            "Robi encontró cuánto es el porcentaje. ¿Eso es lo que se paga al final?") {
        @Override
        public BigDecimal resultadoErroneo(TipoCalculo tipo, BigDecimal precio, BigDecimal porcentaje) {
            return TipoCalculo.redondear(TipoCalculo.montoDelPorcentaje(precio, porcentaje));
        }
    },
    OPERACION_INVERTIDA(TipoEnsenanza.CALCULO,
            "Suma cuando debía restar (o al revés)",
            "Si hay un descuento, ¿el precio debería subir o bajar? ¿Y con un aumento?") {
        @Override
        public BigDecimal resultadoErroneo(TipoCalculo tipo, BigDecimal precio, BigDecimal porcentaje) {
            BigDecimal monto = TipoCalculo.montoDelPorcentaje(precio, porcentaje);
            return TipoCalculo.redondear(tipo == TipoCalculo.DESCUENTO
                    ? precio.add(monto) : precio.subtract(monto));
        }
    },
    OLVIDA_DIVIDIR_POR_CIEN(TipoEnsenanza.CALCULO,
            "Olvida dividir por 100",
            "¿Qué le pasa al porcentaje antes de multiplicar? ¿Uso 25 o 0,25?") {
        @Override
        public BigDecimal resultadoErroneo(TipoCalculo tipo, BigDecimal precio, BigDecimal porcentaje) {
            BigDecimal monto = precio.multiply(porcentaje);
            return TipoCalculo.redondear(tipo == TipoCalculo.DESCUENTO
                    ? precio.subtract(monto) : precio.add(monto));
        }
    },

    INVIERTE_ORDEN(TipoEnsenanza.SECUENCIA,
            "Invierte dos pasos seguidos",
            "Robi hizo dos pasos al revés. ¿Cuál tiene que pasar primero y por qué?"),
    OMITE_PASO(TipoEnsenanza.SECUENCIA,
            "Se salta un paso del procedimiento",
            "A Robi le faltó algo entre un paso y otro. ¿Qué paso no le enseñaste?"),
    USA_DISTRACTOR(TipoEnsenanza.SECUENCIA,
            "Incluye un paso que no corresponde",
            "Uno de los pasos que le enseñaste a Robi no es parte de este procedimiento. ¿Cuál sobra?"),
    ORDEN_INCORRECTO(TipoEnsenanza.SECUENCIA,
            "Ordena los pasos de otra manera",
            "Piensa qué tiene que estar listo antes de cada paso. ¿Con cuál se empieza?");

    private final TipoEnsenanza tipoEnsenanza;
    private final String descripcion;
    private final String preguntaSugerida;

    TipoPatron(TipoEnsenanza tipoEnsenanza, String descripcion, String preguntaSugerida) {
        this.tipoEnsenanza = tipoEnsenanza;
        this.descripcion = descripcion;
        this.preguntaSugerida = preguntaSugerida;
    }

    /**
     * Resultado que obtendría un estudiante que comete este error en un cálculo.
     * Los patrones de secuencia no producen un número y devuelven {@code null}.
     */
    public BigDecimal resultadoErroneo(TipoCalculo tipo, BigDecimal precio, BigDecimal porcentaje) {
        return null;
    }

    public boolean aplicaA(TipoEnsenanza tipo) { return tipoEnsenanza == tipo; }

    public TipoEnsenanza getTipoEnsenanza() { return tipoEnsenanza; }
    public String getDescripcion() { return descripcion; }
    public String getPreguntaSugerida() { return preguntaSugerida; }
}
