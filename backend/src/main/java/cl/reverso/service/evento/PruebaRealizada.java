package cl.reverso.service.evento;

import cl.reverso.dto.ensenanza.ResultadoPruebaDto;

import java.util.List;

/** Un estudiante probó una enseñanza y la versión quedó guardada en PostgreSQL. */
public record PruebaRealizada(Long misionId, Long estudianteId, String estudiante, int version, boolean correcta,
                              String patron, List<ResultadoPruebaDto.TrazaCaso> casos) {
}
