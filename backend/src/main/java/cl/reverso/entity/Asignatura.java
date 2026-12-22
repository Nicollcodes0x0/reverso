package cl.reverso.entity;

import jakarta.persistence.*;

/**
 * Asignatura del currículum (Matemática, Artes Visuales, Educación Física, Danza…).
 * Es un catálogo: cada misión pertenece a una asignatura y la interfaz usa su color e ícono.
 */
@Entity
@Table(name = "asignaturas")
public class Asignatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código corto, coincide con el prefijo de los OA del Mineduc (MA, LE, AR, EF…). */
    @Column(nullable = false, unique = true, length = 4)
    private String codigo;

    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    /** Color de la asignatura en formato #RRGGBB (tarjetas y chips). */
    @Column(nullable = false, length = 7)
    private String color;

    @Column(nullable = false, length = 8)
    private String icono;

    protected Asignatura() { }

    public Asignatura(String codigo, String nombre, String color, String icono) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.color = color;
        this.icono = icono;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getColor() { return color; }
    public String getIcono() { return icono; }
}
