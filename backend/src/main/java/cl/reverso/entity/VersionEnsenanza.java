package cl.reverso.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Cada vez que el estudiante presiona «Probar» se guarda una versión con sus
 * pasos, el resultado de Robi y el patrón de error detectado (si hubo).
 * Así el estudiante y el docente ven la evolución del razonamiento.
 */
@Entity
@Table(name = "versiones_ensenanza",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ensenanza_id", "numero"}))
public class VersionEnsenanza extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ensenanza_id")
    private Ensenanza ensenanza;

    @Column(nullable = false)
    private int numero;

    @Column(length = 500)
    private String justificacion;

    @Column(nullable = false)
    private boolean correcta;

    /** Resultado de Robi en el primer caso de prueba (para mostrarlo en el historial). */
    @Column(name = "resultado_obtenido", precision = 14, scale = 0)
    private BigDecimal resultadoObtenido;

    @Enumerated(EnumType.STRING)
    @Column(name = "patron_detectado", length = 40)
    private TipoPatron patronDetectado;

    @OneToMany(mappedBy = "version", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<Paso> pasos = new ArrayList<>();

    protected VersionEnsenanza() { }

    public VersionEnsenanza(Ensenanza ensenanza, int numero, String justificacion, boolean correcta,
                            BigDecimal resultadoObtenido, TipoPatron patronDetectado) {
        this.ensenanza = ensenanza;
        this.numero = numero;
        this.justificacion = justificacion == null || justificacion.isBlank() ? null : justificacion.trim();
        this.correcta = correcta;
        this.resultadoObtenido = resultadoObtenido;
        this.patronDetectado = patronDetectado;
    }

    public void agregarPaso(Paso paso) {
        paso.asignarVersion(this);
        pasos.add(paso);
    }

    public Long getId() { return id; }
    public Ensenanza getEnsenanza() { return ensenanza; }
    public int getNumero() { return numero; }
    public String getJustificacion() { return justificacion; }
    public boolean isCorrecta() { return correcta; }
    public BigDecimal getResultadoObtenido() { return resultadoObtenido; }
    public TipoPatron getPatronDetectado() { return patronDetectado; }
    public List<Paso> getPasos() { return pasos; }
}
