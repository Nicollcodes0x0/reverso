package cl.reverso.exception;

/** Ningún proveedor de IA pudo responder (apagado, sin configurar o demorado). Se responde 503. */
public class IANoDisponibleException extends RuntimeException {

    public IANoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
