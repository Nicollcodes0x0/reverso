package cl.reverso.entity;

import jakarta.persistence.*;

/**
 * Tarjeta del banco de un desafío de secuencia. Si {@code ordenCorrecto} es nulo,
 * la tarjeta es un distractor: un paso que no corresponde al procedimiento.
 * {@code posicion} es el orden (barajado) en que se le muestra al estudiante.
 */
@Entity
@Table(name = "tarjetas_paso")
public class TarjetaPaso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "desafio_id")
    private Desafio desafio;

    @Column(nullable = false, length = 120)
    private String texto;

    @Column(name = "orden_correcto")
    private Integer ordenCorrecto;

    @Column(nullable = false)
    private int posicion;

    protected TarjetaPaso() { }

    public TarjetaPaso(String texto, Integer ordenCorrecto, int posicion) {
        this.texto = texto.trim();
        this.ordenCorrecto = ordenCorrecto;
        this.posicion = posicion;
    }

    void asignarDesafio(Desafio desafio) { this.desafio = desafio; }

    void cambiarTexto(String texto) { this.texto = texto.trim(); }

    public boolean esDistractor() { return ordenCorrecto == null; }

    public Long getId() { return id; }
    public Desafio getDesafio() { return desafio; }
    public String getTexto() { return texto; }
    public Integer getOrdenCorrecto() { return ordenCorrecto; }
    public int getPosicion() { return posicion; }
}
