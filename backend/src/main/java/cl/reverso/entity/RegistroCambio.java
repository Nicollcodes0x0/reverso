package cl.reverso.entity;

import jakarta.persistence.*;

/**
 * Una línea del historial: qué se hizo, sobre qué recurso y qué cambió.
 * Quién y cuándo salen de los campos de auditoría heredados ({@code creadoPor}, {@code creadoEn}).
 * Se guarda en la misma transacción que el cambio: si uno falla, no queda ninguno.
 */
@Entity
@Table(name = "registros_cambio", indexes = @Index(name = "idx_registro_docente", columnList = "docente_id, creado_en"))
public class RegistroCambio extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Docente que puede ver este registro. */
    @Column(name = "docente_id", nullable = false)
    private Long docenteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_recurso", nullable = false, length = 12)
    private TipoRecursoAuditado tipoRecurso;

    @Column(name = "recurso_id", nullable = false)
    private Long recursoId;

    @Column(name = "nombre_recurso", nullable = false, length = 80)
    private String nombreRecurso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccionCambio accion;

    @Column(length = 1000)
    private String detalle;

    protected RegistroCambio() { }

    public RegistroCambio(Long docenteId, TipoRecursoAuditado tipoRecurso, Long recursoId, String nombreRecurso,
                          AccionCambio accion, String detalle) {
        this.docenteId = docenteId;
        this.tipoRecurso = tipoRecurso;
        this.recursoId = recursoId;
        this.nombreRecurso = nombreRecurso;
        this.accion = accion;
        this.detalle = detalle == null || detalle.length() <= 1000 ? detalle : detalle.substring(0, 997) + "...";
    }

    public Long getId() { return id; }
    public Long getDocenteId() { return docenteId; }
    public TipoRecursoAuditado getTipoRecurso() { return tipoRecurso; }
    public Long getRecursoId() { return recursoId; }
    public String getNombreRecurso() { return nombreRecurso; }
    public AccionCambio getAccion() { return accion; }
    public String getDetalle() { return detalle; }
}
