package cl.reverso.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Situación de porcentaje que trabaja una misión. Cada tipo sabe calcular
 * su resultado correcto: es la «solución validada» contra la que se compara
 * lo que hace Robi. Se redondea a pesos enteros con HALF_UP.
 */
public enum TipoCalculo {

    /** Precio final después de un descuento: precio − precio·p/100. */
    DESCUENTO("Descuento") {
        @Override
        public BigDecimal resultadoCorrecto(BigDecimal precio, BigDecimal porcentaje) {
            return redondear(precio.subtract(montoDelPorcentaje(precio, porcentaje)));
        }
    },
    /** Precio final después de un aumento (IVA, propina, alza): precio + precio·p/100. */
    AUMENTO("Aumento") {
        @Override
        public BigDecimal resultadoCorrecto(BigDecimal precio, BigDecimal porcentaje) {
            return redondear(precio.add(montoDelPorcentaje(precio, porcentaje)));
        }
    };

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final String etiqueta;

    TipoCalculo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public abstract BigDecimal resultadoCorrecto(BigDecimal precio, BigDecimal porcentaje);

    public String getEtiqueta() { return etiqueta; }

    /** precio·p/100, sin redondear. */
    public static BigDecimal montoDelPorcentaje(BigDecimal precio, BigDecimal porcentaje) {
        return precio.multiply(porcentaje).divide(CIEN, 10, RoundingMode.HALF_UP);
    }

    /** Redondeo a pesos enteros (RNF04). */
    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(0, RoundingMode.HALF_UP);
    }
}
