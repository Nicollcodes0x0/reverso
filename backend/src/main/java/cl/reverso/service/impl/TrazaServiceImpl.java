package cl.reverso.service.impl;

import cl.reverso.document.TrazaRobi;
import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ia.TrazaDto;
import cl.reverso.repository.mongo.TrazaRobiRepository;
import cl.reverso.service.MisionService;
import cl.reverso.service.TrazaService;
import cl.reverso.service.evento.PruebaRealizada;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Implementación de {@link TrazaService}. La traza se escribe después de confirmar la transacción de
 * PostgreSQL y es un dato secundario: si MongoDB está caído se anota en el log y el estudiante sigue.
 */
@Service
public class TrazaServiceImpl implements TrazaService {

    private static final Logger log = LoggerFactory.getLogger(TrazaServiceImpl.class);

    private final TrazaRobiRepository trazas;
    private final MisionService misiones;
    private final ObjectMapper mapper;

    public TrazaServiceImpl(TrazaRobiRepository trazas, MisionService misiones, ObjectMapper mapper) {
        this.trazas = trazas;
        this.misiones = misiones;
        this.mapper = mapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void guardar(PruebaRealizada e) {
        try {
            List<Map<String, Object>> casos = mapper.convertValue(e.casos(), new TypeReference<>() { });
            trazas.save(new TrazaRobi(null, e.misionId(), e.estudianteId(), e.estudiante(), e.version(),
                    e.correcta(), e.patron(), casos, Instant.now()));
        } catch (DataAccessException ex) {
            log.warn("No se guardó la traza de la misión {}: MongoDB no responde.", e.misionId());
        }
    }

    @Override
    public PaginaDto<TrazaDto> deMision(Long misionId, Pageable pageable) {
        misiones.obtener(misionId); // verifica que exista y que sea del docente
        return PaginaDto.de(trazas.findByMisionId(misionId, pageable), TrazaDto::de);
    }
}
