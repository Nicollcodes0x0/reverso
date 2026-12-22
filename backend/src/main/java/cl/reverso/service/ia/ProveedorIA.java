package cl.reverso.service.ia;

import cl.reverso.document.ConversacionTutor.Origen;

/** Un modelo de lenguaje (patrón Strategy). Agregar otro proveedor es crear otra implementación. */
public interface ProveedorIA {

    /** Nombre que se muestra en la interfaz. */
    String nombre();

    Origen origen();

    boolean configurado();

    /**
     * @return texto de la respuesta
     * @throws org.springframework.web.client.RestClientException si el proveedor no responde o rechaza la solicitud
     */
    String responder(SolicitudIA solicitud);
}
