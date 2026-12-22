package cl.reverso.entity;

/**
 * Cómo le enseña el estudiante a Robi en una misión. Cada tipo tiene su propio
 * ejecutor (patrón Strategy en {@code cl.reverso.service.motor}).
 */
public enum TipoEnsenanza {

    /** Robi ejecuta operaciones con datos numéricos (por ejemplo, porcentajes en Matemática). */
    CALCULO("Cálculo paso a paso"),

    /**
     * Robi sigue, al pie de la letra, una secuencia de tarjetas (un procedimiento o técnica):
     * mezclar colores, un calentamiento, los pasos de una cueca, el método científico…
     */
    SECUENCIA("Secuencia de pasos");

    private final String descripcion;

    TipoEnsenanza(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }
}
