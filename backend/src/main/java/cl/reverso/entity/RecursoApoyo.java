package cl.reverso.entity;

import jakarta.persistence.*;

/** Material breve que el estudiante puede consultar antes de enseñar. */
@Entity
@Table(name = "recursos_apoyo")
public class RecursoApoyo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mision_id")
    private Mision mision;

    @Column(nullable = false, length = 80)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoRecurso tipo;

    @Column(nullable = false, length = 1000)
    private String contenido;

    protected RecursoApoyo() { }

    public RecursoApoyo(String titulo, TipoRecurso tipo, String contenido) {
        this.titulo = titulo.trim();
        this.tipo = tipo;
        this.contenido = contenido.trim();
    }

    void asignarMision(Mision mision) { this.mision = mision; }

    public Long getId() { return id; }
    public Mision getMision() { return mision; }
    public String getTitulo() { return titulo; }
    public TipoRecurso getTipo() { return tipo; }
    public String getContenido() { return contenido; }
}
