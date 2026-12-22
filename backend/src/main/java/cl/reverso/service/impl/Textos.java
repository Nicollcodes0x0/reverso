package cl.reverso.service.impl;

/** Utilidades de texto para las búsquedas. */
final class Textos {

    private Textos() { }

    /** Patrón LIKE en minúsculas; «%» si no se busca nada (así la consulta nunca recibe null). */
    static String patron(String texto) {
        return texto == null || texto.isBlank() ? "%" : "%" + texto.trim().toLowerCase() + "%";
    }
}
