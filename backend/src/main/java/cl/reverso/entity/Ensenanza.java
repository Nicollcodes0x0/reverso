package cl.reverso.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lo que un estudiante hace en una misión: su respuesta inicial, las versiones
 * de lo que le enseñó a Robi y el caso de transferencia final.
 * Hay una sola enseñanza por estudiante y misión.
 */
@Entity
@Table(name = "ensenanzas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"estudiante_id", "mision_id"}))
public class Ensenanza extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mision_id")
    private Mision mision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEnsenanza estado = EstadoEnsenanza.EN_PROGRESO;

    /** Respuesta numérica (misiones de cálculo). */
    @Column(name = "respuesta_inicial", precision = 14, scale = 2)
    private BigDecimal respuestaInicial;

    /** Orden de tarjetas elegido, como «12,15,13» (misiones de secuencia). */
    @Column(name = "orden_inicial", length = 200)
    private String ordenInicial;

    @Column(name = "explicacion_inicial", nullable = false, length = 500)
    private String explicacionInicial;

    @Column(name = "inicial_correcta", nullable = false)
    private boolean inicialCorrecta;

    @Column(name = "total_versiones", nullable = false)
    private int totalVersiones;

    @Column(name = "respuesta_transferencia", precision = 14, scale = 2)
    private BigDecimal respuestaTransferencia;

    @Column(name = "orden_transferencia", length = 200)
    private String ordenTransferencia;

    @Column(name = "transferencia_correcta")
    private Boolean transferenciaCorrecta;

    @Column(length = 800)
    private String reflexion;

    @Column(name = "completada_en")
    private Instant completadaEn;

    protected Ensenanza() { }

    public Ensenanza(Estudiante estudiante, Mision mision, BigDecimal respuestaInicial,
                     String explicacionInicial, boolean inicialCorrecta) {
        this.estudiante = estudiante;
        this.mision = mision;
        this.respuestaInicial = respuestaInicial;
        this.explicacionInicial = explicacionInicial.trim();
        this.inicialCorrecta = inicialCorrecta;
    }

    /** Misión de secuencia: el estudiante respondió el caso inicial ordenando tarjetas. */
    public static Ensenanza conOrden(Estudiante estudiante, Mision mision, List<Long> orden,
                                     String explicacionInicial, boolean inicialCorrecta) {
        Ensenanza e = new Ensenanza(estudiante, mision, null, explicacionInicial, inicialCorrecta);
        e.ordenInicial = unir(orden);
        return e;
    }

    /** Registra una nueva versión probada y devuelve su número correlativo. */
    public int registrarVersion(boolean correcta) {
        totalVersiones++;
        if (correcta) {
            estado = EstadoEnsenanza.CORRECTA;
        }
        return totalVersiones;
    }

    public void completar(BigDecimal respuesta, boolean correcta, String reflexion) {
        this.respuestaTransferencia = respuesta;
        this.transferenciaCorrecta = correcta;
        this.reflexion = reflexion.trim();
        this.estado = EstadoEnsenanza.COMPLETADA;
        this.completadaEn = Instant.now();
    }

    /** Cierre de una misión de secuencia. */
    public void completarConOrden(List<Long> orden, boolean correcta, String reflexion) {
        completar(null, correcta, reflexion);
        this.ordenTransferencia = unir(orden);
    }

    private static String unir(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private static List<Long> separar(String texto) {
        return texto == null || texto.isBlank() ? List.of()
                : Arrays.stream(texto.split(",")).map(Long::valueOf).toList();
    }

    public List<Long> getOrdenInicial() { return separar(ordenInicial); }
    public List<Long> getOrdenTransferencia() { return separar(ordenTransferencia); }

    public Long getId() { return id; }
    public Estudiante getEstudiante() { return estudiante; }
    public Mision getMision() { return mision; }
    public EstadoEnsenanza getEstado() { return estado; }
    public BigDecimal getRespuestaInicial() { return respuestaInicial; }
    public String getExplicacionInicial() { return explicacionInicial; }
    public boolean isInicialCorrecta() { return inicialCorrecta; }
    public int getTotalVersiones() { return totalVersiones; }
    public BigDecimal getRespuestaTransferencia() { return respuestaTransferencia; }
    public Boolean getTransferenciaCorrecta() { return transferenciaCorrecta; }
    public String getReflexion() { return reflexion; }
    public Instant getCompletadaEn() { return completadaEn; }
}
