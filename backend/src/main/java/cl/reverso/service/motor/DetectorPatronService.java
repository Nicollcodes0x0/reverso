package cl.reverso.service.motor;

import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoPatron;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;

/** Reconoce qué error típico explica un resultado incorrecto de Robi. */
public interface DetectorPatronService {

    /**
     * @param obtenido resultado final de Robi (ya redondeado)
     * @param activos  patrones que el docente activó en la misión
     * @return el patrón cuyo resultado erróneo coincide con lo obtenido, si existe
     */
    Optional<TipoPatron> detectar(BigDecimal obtenido, TipoCalculo tipo, BigDecimal precio,
                                  BigDecimal porcentaje, Collection<TipoPatron> activos);
}
