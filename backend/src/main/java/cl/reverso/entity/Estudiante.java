package cl.reverso.entity;

import jakarta.persistence.*;

/** Estudiante que enseña a Robi. Sus cursos se registran en {@link Inscripcion}. */
@Entity
@Table(name = "estudiantes")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Estudiante extends Usuario {

    /** Robot elegido (E29). Es null hasta que el estudiante elige por primera vez. */
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Companero companero;

    @Column(name = "nombre_companero", length = 20)
    private String nombreCompanero;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Tratamiento tratamiento;

    protected Estudiante() { }

    public Estudiante(String nombre, String email, String passwordHash) {
        super(nombre, email, passwordHash);
    }

    /** Elige o cambia el robot; si no le pone nombre, usa el nombre del robot. */
    public void elegirCompanero(Companero companero, String nombre, Tratamiento tratamiento) {
        this.companero = companero;
        this.nombreCompanero = nombre == null || nombre.isBlank() ? companero.getNombrePorDefecto() : nombre.trim();
        this.tratamiento = tratamiento;
    }

    public Companero getCompanero() { return companero; }
    public String getNombreCompanero() { return nombreCompanero; }
    public Tratamiento getTratamiento() { return tratamiento; }

    @Override
    public Rol getRol() { return Rol.ESTUDIANTE; }
}
