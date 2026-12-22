package cl.reverso.repository;

import cl.reverso.entity.UsoIA;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface UsoIARepository extends JpaRepository<UsoIA, Long> {

    Optional<UsoIA> findByUsuarioIdAndFecha(Long usuarioId, LocalDate fecha);

    /** Bloquea la fila mientras se descuenta: dos pestañas a la vez no pueden saltarse el límite. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsoIA u where u.usuarioId = :usuarioId and u.fecha = :fecha")
    Optional<UsoIA> bloquear(@Param("usuarioId") Long usuarioId, @Param("fecha") LocalDate fecha);
}
