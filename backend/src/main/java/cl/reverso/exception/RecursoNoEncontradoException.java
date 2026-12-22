package cl.reverso.exception;

/** Se lanza cuando un recurso no existe o el usuario no puede verlo. Se responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
