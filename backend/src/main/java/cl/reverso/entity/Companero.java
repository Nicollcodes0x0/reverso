package cl.reverso.entity;

/** El robot con el que aprende el estudiante. Tienen las mismas habilidades; solo cambia el aspecto. */
public enum Companero {
    ROBI("Robi"),
    RUBI("Rubí");

    private final String nombrePorDefecto;

    Companero(String nombrePorDefecto) { this.nombrePorDefecto = nombrePorDefecto; }

    public String getNombrePorDefecto() { return nombrePorDefecto; }
}
