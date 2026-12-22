package cl.reverso.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Campos de auditoría comunes (quién y cuándo creó o modificó un registro).
 * Spring Data Auditing los completa solo; el usuario sale del token JWT
 * mediante {@link cl.reverso.config.AuditoriaConfig}.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadAuditable {

    @CreatedDate
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @CreatedBy
    @Column(name = "creado_por", length = 120, updatable = false)
    private String creadoPor;

    @LastModifiedDate
    @Column(name = "actualizado_en")
    private Instant actualizadoEn;

    @LastModifiedBy
    @Column(name = "actualizado_por", length = 120)
    private String actualizadoPor;

    public Instant getCreadoEn() { return creadoEn; }
    public String getCreadoPor() { return creadoPor; }
    public Instant getActualizadoEn() { return actualizadoEn; }
    public String getActualizadoPor() { return actualizadoPor; }
}
