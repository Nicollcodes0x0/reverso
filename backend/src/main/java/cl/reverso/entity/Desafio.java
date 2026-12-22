package cl.reverso.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Un caso de la misión.
 * <ul>
 *   <li>CALCULO: precio y porcentaje. El resultado esperado no lo escribe el docente: lo calcula
 *       el servicio con {@link TipoCalculo}, así nunca hay una «solución» mal tipeada.</li>
 *   <li>SECUENCIA: un banco de {@link TarjetaPaso} con el orden válido y posibles distractores.</li>
 * </ul>
 */
@Entity
@Table(name = "desafios")
public class Desafio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mision_id")
    private Mision mision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDesafio tipo;

    @Column(nullable = false)
    private int orden;

    @Column(nullable = false, length = 300)
    private String enunciado;

    @Column(precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(precision = 6, scale = 2)
    private BigDecimal porcentaje;

    @Column(name = "resultado_esperado", precision = 14, scale = 0)
    private BigDecimal resultadoEsperado;

    @OneToMany(mappedBy = "desafio", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("posicion ASC")
    private List<TarjetaPaso> tarjetas = new ArrayList<>();

    protected Desafio() { }

    public Desafio(TipoDesafio tipo, int orden, String enunciado, BigDecimal precio,
                   BigDecimal porcentaje, BigDecimal resultadoEsperado) {
        this.tipo = tipo;
        this.orden = orden;
        this.enunciado = enunciado.trim();
        this.precio = precio;
        this.porcentaje = porcentaje;
        this.resultadoEsperado = resultadoEsperado;
    }

    /** Desafío de secuencia: solo enunciado y tarjetas. */
    public Desafio(TipoDesafio tipo, int orden, String enunciado, List<TarjetaPaso> tarjetas) {
        this.tipo = tipo;
        this.orden = orden;
        this.enunciado = enunciado.trim();
        tarjetas.forEach(t -> { t.asignarDesafio(this); this.tarjetas.add(t); });
    }

    void asignarMision(Mision mision) { this.mision = mision; }

    /** Cambia solo los textos (se permite aunque haya estudiantes trabajando en la misión). */
    public void cambiarTextos(String enunciado, List<String> textosTarjetas) {
        this.enunciado = enunciado.trim();
        List<TarjetaPaso> porOrdenDeCreacion = tarjetas.stream()
                .sorted(Comparator.comparing(TarjetaPaso::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        for (int i = 0; i < porOrdenDeCreacion.size() && i < textosTarjetas.size(); i++) {
            porOrdenDeCreacion.get(i).cambiarTexto(textosTarjetas.get(i));
        }
    }

    /** Ids de las tarjetas válidas en el orden correcto (sin distractores). */
    public List<Long> ordenCorrecto() {
        return tarjetas.stream().filter(t -> !t.esDistractor())
                .sorted(Comparator.comparing(TarjetaPaso::getOrdenCorrecto))
                .map(TarjetaPaso::getId).toList();
    }

    public Long getId() { return id; }
    public Mision getMision() { return mision; }
    public TipoDesafio getTipo() { return tipo; }
    public int getOrden() { return orden; }
    public String getEnunciado() { return enunciado; }
    public BigDecimal getPrecio() { return precio; }
    public BigDecimal getPorcentaje() { return porcentaje; }
    public BigDecimal getResultadoEsperado() { return resultadoEsperado; }
    public List<TarjetaPaso> getTarjetas() { return tarjetas; }
}
