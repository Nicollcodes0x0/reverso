package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.entity.Desafio;
import cl.reverso.entity.Mision;
import cl.reverso.entity.TipoEnsenanza;

import java.math.BigDecimal;
import java.util.List;

/**
 * Patrón Strategy: cada tipo de enseñanza (cálculo, secuencia…) sabe cómo Robi ejecuta
 * lo que le enseñaron y cómo se corrige una respuesta. {@code EnsenanzaServiceImpl}
 * elige la estrategia según {@link Mision#getTipoEnsenanza()} y el resto del flujo
 * (estados, versiones, indicadores) es común. Agregar un tipo nuevo para la Eva 3
 * (por ejemplo, clasificación) es agregar una implementación, sin tocar el servicio.
 */
public interface EjecutorEnsenanza {

    TipoEnsenanza tipo();

    /**
     * Robi prueba la enseñanza en todos los casos de prueba de la misión.
     *
     * @throws cl.reverso.exception.ReglaNegocioException si la solicitud no trae lo que este tipo necesita
     */
    PruebaRobi probar(Mision mision, ProbarRequest solicitud);

    /**
     * Corrige la respuesta del estudiante a un caso (inicial o de transferencia).
     *
     * @throws cl.reverso.exception.ReglaNegocioException si falta el dato que corresponde al tipo
     */
    boolean corregir(Desafio caso, BigDecimal numero, List<Long> orden);
}
