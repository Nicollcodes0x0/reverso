package cl.reverso.entity;

import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import jakarta.persistence.*;

/** Curso de un docente (por ejemplo «7° A»). Los estudiantes se unen con su código. */
@Entity
@Table(name = "cursos")
public class Curso extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    /** Código que el docente comparte con sus estudiantes para inscribirse. */
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false)
    private int anio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id")
    private Docente docente;

    /** Eliminación lógica: el curso sale de los listados pero se puede restaurar. */
    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean eliminado = false;

    @Column(name = "eliminado_en")
    private Instant eliminadoEn;

    protected Curso() { }

    public Curso(String nombre, String codigo, int anio, Docente docente) {
        this.nombre = nombre;
        this.codigo = codigo.toUpperCase();
        this.anio = anio;
        this.docente = docente;
    }

    public void actualizar(String nombre, int anio) {
        this.nombre = nombre.trim();
        this.anio = anio;
    }

    public void eliminar() {
        this.eliminado = true;
        this.eliminadoEn = Instant.now();
    }

    public void restaurar() {
        this.eliminado = false;
        this.eliminadoEn = null;
    }

    public boolean perteneceA(Long docenteId) { return docente.getId().equals(docenteId); }

    public boolean isEliminado() { return eliminado; }
    public Instant getEliminadoEn() { return eliminadoEn; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCodigo() { return codigo; }
    public int getAnio() { return anio; }
    public Docente getDocente() { return docente; }
}
