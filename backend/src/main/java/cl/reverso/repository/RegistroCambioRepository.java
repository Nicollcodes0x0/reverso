package cl.reverso.repository;

import cl.reverso.entity.RegistroCambio;
import cl.reverso.entity.TipoRecursoAuditado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroCambioRepository extends JpaRepository<RegistroCambio, Long> {

    Page<RegistroCambio> findByDocenteId(Long docenteId, Pageable pageable);

    Page<RegistroCambio> findByDocenteIdAndTipoRecurso(Long docenteId, TipoRecursoAuditado tipo, Pageable pageable);
}
