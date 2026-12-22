package cl.reverso.exception;

/** El usuario está autenticado pero el recurso no le pertenece. Se responde 403. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
