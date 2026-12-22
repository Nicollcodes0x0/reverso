package cl.reverso.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recurso principal del módulo de innovación: una misión en la que el
 * estudiante le enseña a Robi algo de una asignatura (calcular un descuento,
 * mezclar colores, un calentamiento, los pasos de un baile…).
 * Las transiciones de estado se hacen con métodos de dominio para que
 * nunca quede en un estado incoherente.
 */
@Entity
@Table(name = "misiones", indexes = {
        @Index(name = "idx_mision_docente_estado", columnList = "docente_id, estado"),
        @Index(name = "idx_mision_curso_estado", columnList = "curso_id, estado")
})
public class Mision extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String titulo;

    @Column(nullable = false, length = 200)
    private String objetivo;

    /** Objetivo de aprendizaje del currículum, por ejemplo «MA07 OA 04». */
    @Column(name = "codigo_oa", nullable = false, length = 15)
    private String codigoOA;

    /** Historia que da sentido a la misión (dónde está Robi y qué necesita). */
    @Column(nullable = false, length = 600)
    private String contexto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignatura_id")
    private Asignatura asignatura;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ensenanza", nullable = false, length = 20)
    private TipoEnsenanza tipoEnsenanza = TipoEnsenanza.CALCULO;

    /** Solo en misiones de cálculo: descuento o aumento. */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_calculo", length = 20)
    private TipoCalculo tipoCalculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoMision estado = EstadoMision.BORRADOR;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id")
    private Docente docente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    /**
     * Composición: los desafíos no existen sin su misión (cascade + orphanRemoval).
     * Las tres colecciones son Set: si una fuera List («bag»), el JOIN del
     * EntityGraph de detalle la llenaría con filas repetidas (producto cartesiano).
     */
    @OneToMany(mappedBy = "mision", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private Set<Desafio> desafios = new LinkedHashSet<>();

    @OneToMany(mappedBy = "mision", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private Set<PatronError> patrones = new LinkedHashSet<>();

    @OneToMany(mappedBy = "mision", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private Set<RecursoApoyo> recursos = new LinkedHashSet<>();

    /** Eliminación lógica: la misión sale de los listados pero se puede restaurar. */
    @Column(nullable = false)
    private boolean eliminada = false;

    @Column(name = "eliminada_en")
    private Instant eliminadaEn;

    /** Bloqueo optimista: evita que una edición pise otra hecha al mismo tiempo. */
    @Version
    private Long version;

    protected Mision() { }

    public Mision(Docente docente, Curso curso) {
        this.docente = docente;
        this.curso = curso;
    }

    /** Actualiza los datos generales (no toca estado ni hijos). */
    public void actualizarDatos(String titulo, String objetivo, String codigoOA, String contexto,
                                Asignatura asignatura, TipoEnsenanza tipoEnsenanza, TipoCalculo tipoCalculo,
                                Curso curso) {
        this.titulo = titulo.trim();
        this.objetivo = objetivo.trim();
        this.codigoOA = codigoOA.trim().toUpperCase();
        this.contexto = contexto.trim();
        this.asignatura = asignatura;
        this.tipoEnsenanza = tipoEnsenanza;
        this.tipoCalculo = tipoEnsenanza == TipoEnsenanza.CALCULO ? tipoCalculo : null;
        this.curso = curso;
    }

    public void reemplazarDesafios(List<Desafio> nuevos) {
        desafios.clear();
        nuevos.forEach(d -> { d.asignarMision(this); desafios.add(d); });
    }

    /**
     * Actualiza los patrones en el lugar (por tipo) en vez de borrar y volver a
     * insertar: Hibernate ejecuta los INSERT antes que los DELETE y la
     * restricción única (mision_id, tipo) fallaría al reeditar.
     */
    public void sincronizarPatrones(Map<TipoPatron, String> preguntasPorTipo) {
        patrones.removeIf(p -> !preguntasPorTipo.containsKey(p.getTipo()));
        preguntasPorTipo.forEach((tipo, pregunta) -> patrones.stream()
                .filter(p -> p.getTipo() == tipo)
                .findFirst()
                .ifPresentOrElse(p -> p.cambiarPregunta(pregunta), () -> {
                    PatronError nuevo = new PatronError(tipo, pregunta);
                    nuevo.asignarMision(this);
                    patrones.add(nuevo);
                }));
    }

    public void reemplazarRecursos(List<RecursoApoyo> nuevos) {
        recursos.clear();
        nuevos.forEach(r -> { r.asignarMision(this); recursos.add(r); });
    }

    public void publicar() { this.estado = EstadoMision.PUBLICADA; }

    public void archivar() { this.estado = EstadoMision.ARCHIVADA; }

    public void volverABorrador() { this.estado = EstadoMision.BORRADOR; }

    public void eliminar() {
        this.eliminada = true;
        this.eliminadaEn = Instant.now();
    }

    public void restaurar() {
        this.eliminada = false;
        this.eliminadaEn = null;
    }

    public boolean perteneceA(Long docenteId) {
        return docente.getId().equals(docenteId);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getObjetivo() { return objetivo; }
    public String getCodigoOA() { return codigoOA; }
    public String getContexto() { return contexto; }
    public Asignatura getAsignatura() { return asignatura; }
    public TipoEnsenanza getTipoEnsenanza() { return tipoEnsenanza; }
    public TipoCalculo getTipoCalculo() { return tipoCalculo; }
    public EstadoMision getEstado() { return estado; }
    public Docente getDocente() { return docente; }
    public Curso getCurso() { return curso; }
    /** Desafíos en orden pedagógico (inicial, pruebas, transferencia). */
    public List<Desafio> getDesafios() {
        return desafios.stream().sorted(Comparator.comparingInt(Desafio::getOrden)).toList();
    }
    public Set<PatronError> getPatrones() { return patrones; }
    public Set<RecursoApoyo> getRecursos() { return recursos; }
    public boolean isEliminada() { return eliminada; }
    public Instant getEliminadaEn() { return eliminadaEn; }
    public Long getVersion() { return version; }
}
