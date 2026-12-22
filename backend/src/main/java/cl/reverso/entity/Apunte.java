package cl.reverso.entity;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Apunte del cuaderno de un estudiante: su recurso propio de aprendizaje.
 * Lo crea el estudiante o un docente de su curso en su nombre (queda en {@code creadoPor}).
 */
@Entity
@Table(name = "apuntes", indexes = @Index(name = "idx_apunte_estudiante", columnList = "estudiante_id, eliminado"))
public class Apunte extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_id")
    private Asignatura asignatura;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoApunte tipo;

    @Column(nullable = false, length = 80)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String contenido;

    @Column(nullable = false)
    private boolean eliminado = false;

    @Column(name = "eliminado_en")
    private Instant eliminadoEn;

    @Version
    private Long version;

    protected Apunte() { }

    public Apunte(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public void actualizar(String titulo, String contenido, TipoApunte tipo, Asignatura asignatura) {
        this.titulo = titulo.trim();
        this.contenido = contenido.trim();
        this.tipo = tipo;
        this.asignatura = asignatura;
    }

    public void eliminar() {
        this.eliminado = true;
        this.eliminadoEn = Instant.now();
    }

    public void restaurar() {
        this.eliminado = false;
        this.eliminadoEn = null;
    }

    public boolean perteneceA(Long estudianteId) { return estudiante.getId().equals(estudianteId); }

    public Long getId() { return id; }
    public Estudiante getEstudiante() { return estudiante; }
    public Asignatura getAsignatura() { return asignatura; }
    public TipoApunte getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getContenido() { return contenido; }
    public boolean isEliminado() { return eliminado; }
    public Instant getEliminadoEn() { return eliminadoEn; }
    public Long getVersion() { return version; }
}
