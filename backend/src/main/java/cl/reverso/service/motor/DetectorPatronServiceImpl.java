package cl.reverso.service.motor;

import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.entity.TipoPatron;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;

/**
 * Compara el resultado de Robi con lo que produciría cada patrón de error.
 * No interpreta texto: es una regla determinista y fácil de probar.
 */
@Service
public class DetectorPatronServiceImpl implements DetectorPatronService {

    @Override
    public Optional<TipoPatron> detectar(BigDecimal obtenido, TipoCalculo tipo, BigDecimal precio,
                                         BigDecimal porcentaje, Collection<TipoPatron> activos) {
        if (obtenido == null || obtenido.compareTo(tipo.resultadoCorrecto(precio, porcentaje)) == 0) {
            return Optional.empty();
        }
        return activos.stream()
                .filter(patron -> patron.aplicaA(TipoEnsenanza.CALCULO))
                .filter(patron -> obtenido.compareTo(patron.resultadoErroneo(tipo, precio, porcentaje)) == 0)
                .findFirst();
    }
}
