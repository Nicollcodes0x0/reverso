package cl.reverso.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/** Cuántas consultas a la IA hizo un usuario en un día. Sirve para aplicar el límite de su plan. */
@Entity
@Table(name = "usos_ia", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "fecha"}))
public class UsoIA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private int cantidad;

    protected UsoIA() { }

    public UsoIA(Long usuarioId, LocalDate fecha) {
        this.usuarioId = usuarioId;
        this.fecha = fecha;
    }

    public void sumar() { cantidad++; }

    public void devolver() { cantidad = Math.max(0, cantidad - 1); }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public LocalDate getFecha() { return fecha; }
    public int getCantidad() { return cantidad; }
}
