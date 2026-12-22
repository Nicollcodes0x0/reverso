package cl.reverso.entity;

import jakarta.persistence.*;

/**
 * Usuario base. Herencia JOINED: los datos comunes viven en la tabla usuarios
 * y cada rol tiene su propia tabla, así Estudiante y Docente no arrastran
 * columnas nulas del otro (lo que sí pasaría con SINGLE_TABLE).
 */
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private boolean activo = true;

    protected Usuario() { }

    protected Usuario(String nombre, String email, String passwordHash) {
        this.nombre = nombre;
        this.email = email.toLowerCase();
        this.passwordHash = passwordHash;
    }

    /** Rol que representa la subclase concreta. */
    public abstract Rol getRol();

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActivo() { return activo; }
}
