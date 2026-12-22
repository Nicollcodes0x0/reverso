package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ensenanza.MisionDisponibleDto;
import cl.reverso.dto.ensenanza.MisionEstudianteDto;
import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.dto.ensenanza.RespuestaInicialRequest;
import cl.reverso.dto.ensenanza.ResultadoFinalDto;
import cl.reverso.dto.ensenanza.ResultadoPruebaDto;
import cl.reverso.dto.ensenanza.TransferenciaRequest;
import org.springframework.data.domain.Pageable;

/**
 * Flujo del estudiante en una misión: caso inicial → enseñar y probar con Robi
 * (las veces que necesite) → caso de transferencia y reflexión.
 */
public interface EnsenanzaService {

    PaginaDto<MisionDisponibleDto> misionesDisponibles(Pageable pageable);

    MisionEstudianteDto detalle(Long misionId);

    MisionEstudianteDto registrarInicial(Long misionId, RespuestaInicialRequest solicitud);

    ResultadoPruebaDto probar(Long misionId, ProbarRequest solicitud);

    ResultadoFinalDto entregarTransferencia(Long misionId, TransferenciaRequest solicitud);
}
