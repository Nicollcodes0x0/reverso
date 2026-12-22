package cl.reverso.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Arma el texto «campo: antes → después» del historial, solo con los campos que cambiaron. */
final class Cambios {

    private static final int MAX = 80;
    private final List<String> lineas = new ArrayList<>();

    Cambios comparar(String campo, Object antes, Object despues) {
        if (!Objects.equals(antes, despues)) {
            lineas.add(campo + ": «" + corto(antes) + "» → «" + corto(despues) + "»");
        }
        return this;
    }

    String texto() {
        return lineas.isEmpty() ? null : String.join("\n", lineas);
    }

    private static String corto(Object valor) {
        String s = String.valueOf(valor);
        return s.length() <= MAX ? s : s.substring(0, MAX - 1) + "…";
    }
}
