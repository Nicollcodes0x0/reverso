package cl.reverso.entity;

import jakarta.persistence.*;

/**
 * Un paso que el estudiante le enseña a Robi.
 * <ul>
 *   <li>CALCULO: una operación con dos operandos. Un operando puede ser un dato del caso
 *       («precio», «porcentaje»), el resultado de un paso anterior («paso:2») o un número («100»).</li>
 *   <li>SECUENCIA: una tarjeta del banco. Se guarda el id y una copia del texto, para que el
 *       historial se lea igual aunque el docente corrija una errata después.</li>
 * </ul>
 */
@Entity
@Table(name = "pasos")
public class Paso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "version_id")
    private VersionEnsenanza version;

    @Column(nullable = false)
    private int orden;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private Operacion operacion;

    @Column(name = "operando_a", length = 20)
    private String operandoA;

    @Column(name = "operando_b", length = 20)
    private String operandoB;

    @Column(name = "tarjeta_id")
    private Long tarjetaId;

    @Column(length = 120)
    private String texto;

    protected Paso() { }

    public Paso(int orden, Operacion operacion, String operandoA, String operandoB) {
        this.orden = orden;
        this.operacion = operacion;
        this.operandoA = operandoA;
        this.operandoB = operandoB;
    }

    /** Paso de una misión de secuencia. */
    public static Paso deTarjeta(int orden, Long tarjetaId, String texto) {
        Paso p = new Paso();
        p.orden = orden;
        p.tarjetaId = tarjetaId;
        p.texto = texto;
        return p;
    }

    void asignarVersion(VersionEnsenanza version) { this.version = version; }

    public Long getId() { return id; }
    public VersionEnsenanza getVersion() { return version; }
    public int getOrden() { return orden; }
    public Operacion getOperacion() { return operacion; }
    public String getOperandoA() { return operandoA; }
    public String getOperandoB() { return operandoB; }
    public Long getTarjetaId() { return tarjetaId; }
    public String getTexto() { return texto; }
}
