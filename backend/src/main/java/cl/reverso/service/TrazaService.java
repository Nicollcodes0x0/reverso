package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ia.TrazaDto;
import org.springframework.data.domain.Pageable;

/** Trazas de Robi guardadas en MongoDB. */
public interface TrazaService {

    /** Trazas de una misión del docente autenticado, de la más nueva a la más antigua. */
    PaginaDto<TrazaDto> deMision(Long misionId, Pageable pageable);
}
