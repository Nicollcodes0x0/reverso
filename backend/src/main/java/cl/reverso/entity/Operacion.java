package cl.reverso.entity;

/** Operaciones que Robi sabe hacer en un paso. */
public enum Operacion {
    SUMAR("+"),
    RESTAR("−"),
    MULTIPLICAR("×"),
    DIVIDIR("÷");

    private final String simbolo;

    Operacion(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() { return simbolo; }
}
