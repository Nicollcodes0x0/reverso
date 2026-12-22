package cl.reverso.service.impl;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.historial.RegistroCambioDto;
import cl.reverso.entity.AccionCambio;
import cl.reverso.entity.RegistroCambio;
import cl.reverso.entity.TipoRecursoAuditado;
import cl.reverso.repository.RegistroCambioRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.HistorialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Implementación de {@link HistorialService}. */
@Service
@Transactional(readOnly = true)
public class HistorialServiceImpl implements HistorialService {

    private final RegistroCambioRepository registros;
    private final UsuarioActual usuarioActual;

    public HistorialServiceImpl(RegistroCambioRepository registros, UsuarioActual usuarioActual) {
        this.registros = registros;
        this.usuarioActual = usuarioActual;
    }

    /** MANDATORY: el registro y el cambio comparten transacción, así nunca queda uno sin el otro. */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Long docenteId, TipoRecursoAuditado tipo, Long recursoId, String nombre,
                          AccionCambio accion, String detalle) {
        registros.save(new RegistroCambio(docenteId, tipo, recursoId, nombre, accion, detalle));
    }

    @Override
    public PaginaDto<RegistroCambioDto> listar(TipoRecursoAuditado tipo, Pageable pageable) {
        Long docenteId = usuarioActual.id();
        Page<RegistroCambio> pagina = tipo == null
                ? registros.findByDocenteId(docenteId, pageable)
                : registros.findByDocenteIdAndTipoRecurso(docenteId, tipo, pageable);
        return PaginaDto.de(pagina, RegistroCambioDto::de);
    }
}
