package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.PasoForm;

import java.math.BigDecimal;
import java.util.List;

/**
 * El «cerebro» de Robi: interpreta los pasos que enseñó el estudiante y los
 * ejecuta sobre los datos de un caso. Es la regla de negocio central del
 * producto y por eso vive en el backend, no en el navegador.
 */
public interface EjecutorProcedimientoService {

    /**
     * Revisa que cada referencia «paso:N» apunte a un paso anterior.
     *
     * @throws cl.reverso.exception.ReglaNegocioException con el campo exacto del error
     */
    void validarEstructura(List<PasoForm> pasos);

    /** Ejecuta los pasos con BigDecimal sobre el precio y el porcentaje de un caso. */
    ResultadoEjecucion ejecutar(List<PasoForm> pasos, BigDecimal precio, BigDecimal porcentaje);
}
