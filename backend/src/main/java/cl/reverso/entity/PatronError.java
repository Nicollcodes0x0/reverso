package cl.reverso.entity;

import jakarta.persistence.*;

/** Patrón de error activado en una misión, con la pregunta guía que verá el estudiante. */
@Entity
@Table(name = "patrones_error",
        uniqueConstraints = @UniqueConstraint(columnNames = {"mision_id", "tipo"}))
public class PatronError {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mision_id")
    private Mision mision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoPatron tipo;

    @Column(name = "pregunta_guia", nullable = false, length = 250)
    private String preguntaGuia;

    protected PatronError() { }

    public PatronError(TipoPatron tipo, String preguntaGuia) {
        this.tipo = tipo;
        this.preguntaGuia = preguntaGuia.trim();
    }

    void asignarMision(Mision mision) { this.mision = mision; }

    void cambiarPregunta(String preguntaGuia) { this.preguntaGuia = preguntaGuia.trim(); }

    public Long getId() { return id; }
    public Mision getMision() { return mision; }
    public TipoPatron getTipo() { return tipo; }
    public String getPreguntaGuia() { return preguntaGuia; }
}
