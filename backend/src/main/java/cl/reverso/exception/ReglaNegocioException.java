package cl.reverso.exception;

import org.springframework.http.HttpStatus;

/**
 * Violación de una regla de negocio detectada en un servicio
 * (duplicado, estado incoherente, dato fuera de rango, etc.).
 * Si se indica {@code campo}, el frontend muestra el mensaje junto a ese campo.
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;
    private final HttpStatus estado;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        this(campo, mensaje, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public ReglaNegocioException(String campo, String mensaje, HttpStatus estado) {
        super(mensaje);
        this.campo = campo;
        this.estado = estado;
    }

    /** Atajo para recursos duplicados (409 Conflict). */
    public static ReglaNegocioException duplicado(String campo, String mensaje) {
        return new ReglaNegocioException(campo, mensaje, HttpStatus.CONFLICT);
    }

    /** Atajo para transiciones de estado no permitidas (409 Conflict). */
    public static ReglaNegocioException estadoInvalido(String mensaje) {
        return new ReglaNegocioException(null, mensaje, HttpStatus.CONFLICT);
    }

    public String getCampo() { return campo; }
    public HttpStatus getEstado() { return estado; }
}
