package cl.reverso.entity;

import org.hibernate.annotations.ColumnDefault;


import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/** Docente que crea y publica misiones para sus cursos. */
@Entity
@Table(name = "docentes")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Docente extends Usuario {

    @Column(length = 60)
    private String asignatura;

    /** Plan de IA: cubre al docente y a los estudiantes de sus cursos (los menores nunca pagan). */
    @Enumerated(EnumType.STRING)
    @Column(name = "plan_ia", nullable = false, length = 10)
    @ColumnDefault("'GRATIS'")
    private PlanIA planIA = PlanIA.GRATIS;

    protected Docente() { }

    public Docente(String nombre, String email, String passwordHash, String asignatura) {
        super(nombre, email, passwordHash);
        this.asignatura = asignatura;
    }

    @Override
    public Rol getRol() { return Rol.DOCENTE; }

    public void cambiarPlan(PlanIA plan) { this.planIA = plan; }

    public PlanIA getPlanIA() { return planIA; }
    public String getAsignatura() { return asignatura; }
}
