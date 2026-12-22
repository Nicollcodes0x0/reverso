package cl.reverso.service.impl;

import cl.reverso.dto.mision.DesafioForm;
import cl.reverso.dto.mision.MisionForm;
import cl.reverso.dto.mision.PatronForm;
import cl.reverso.dto.mision.TarjetaForm;
import cl.reverso.entity.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Objetos de prueba reutilizables para los tests de servicios. */
final class Fixtures {

    private Fixtures() { }

    static Docente docente(long id) {
        Docente d = new Docente("Profe " + id, "profe" + id + "@test.cl", "hash", "Matemática");
        ReflectionTestUtils.setField(d, "id", id);
        return d;
    }

    static Estudiante estudiante(long id) {
        Estudiante e = new Estudiante("Alumno " + id, "alumno" + id + "@test.cl", "hash");
        ReflectionTestUtils.setField(e, "id", id);
        return e;
    }

    static Curso curso(long id, Docente d) {
        Curso c = new Curso("7° A", "7A-TEST" + id, 2026, d);
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    static Asignatura asignatura(long id, String codigo) {
        Asignatura a = new Asignatura(codigo, "Asignatura " + codigo, "#7C5CFF", "★");
        ReflectionTestUtils.setField(a, "id", id);
        return a;
    }

    static MisionForm form(String titulo, TipoCalculo tipo, List<DesafioForm> desafios) {
        return new MisionForm(titulo, "Calcular descuentos explicando los pasos", "MA07 OA 04",
                "Robi va a la feria y necesita pagar lo justo por su mochila.", 1L, TipoEnsenanza.CALCULO, tipo, 10L,
                desafios,
                List.of(new PatronForm(TipoPatron.PORCENTAJE_COMO_PESOS, "¿Son pesos o una parte del precio?")),
                List.of(), null);
    }

    static List<DesafioForm> casos(int... precioYPorcentaje) {
        List<DesafioForm> lista = new ArrayList<>();
        int n = precioYPorcentaje.length / 2;
        for (int i = 0; i < n; i++) {
            TipoDesafio tipo = i == 0 ? TipoDesafio.INICIAL : i == n - 1 ? TipoDesafio.TRANSFERENCIA : TipoDesafio.PRUEBA;
            lista.add(new DesafioForm(tipo, "Enunciado del caso número " + (i + 1),
                    BigDecimal.valueOf(precioYPorcentaje[2 * i]), BigDecimal.valueOf(precioYPorcentaje[2 * i + 1])));
        }
        return lista;
    }

    /** Formulario de una misión de secuencia (Artes): cada caso con 3 pasos válidos y 1 distractor. */
    static MisionForm formSecuencia(String titulo, List<DesafioForm> desafios) {
        return new MisionForm(titulo, "Mezclar colores secundarios", "AR07 OA 04",
                "Robi quiere pintar un mural en Valparaíso y no sabe mezclar colores.", 2L, TipoEnsenanza.SECUENCIA,
                null, 10L, desafios,
                List.of(new PatronForm(TipoPatron.INVIERTE_ORDEN, "¿Qué paso va primero?")), List.of(), null);
    }

    static DesafioForm casoSecuencia(TipoDesafio tipo, String prefijo) {
        return new DesafioForm(tipo, "Caso de secuencia " + prefijo + " del ejemplo", null, null, List.of(
                new TarjetaForm(prefijo + " uno", false), new TarjetaForm(prefijo + " dos", false),
                new TarjetaForm(prefijo + " tres", false), new TarjetaForm(prefijo + " sobra", true)));
    }

    /**
     * Misión de secuencia publicada. Ids de tarjetas: inicial 101-104, prueba 201-204, transferencia 301-304;
     * en cada caso las tres primeras son el orden válido y la cuarta es un distractor.
     */
    static Mision misionSecuencia(long id, Docente d, Curso c) {
        Mision m = new Mision(d, c);
        m.actualizarDatos("Mezclar colores", "Mezclar colores secundarios", "AR07 OA 04",
                "Robi quiere pintar un mural", asignatura(2L, "AR"), TipoEnsenanza.SECUENCIA, null, c);
        m.reemplazarDesafios(List.of(
                desafioSecuencia(TipoDesafio.INICIAL, 1, 100),
                desafioSecuencia(TipoDesafio.PRUEBA, 2, 200),
                desafioSecuencia(TipoDesafio.TRANSFERENCIA, 3, 300)));
        m.sincronizarPatrones(Map.of(TipoPatron.INVIERTE_ORDEN, "¿Qué paso va primero?",
                TipoPatron.USA_DISTRACTOR, "¿Cuál sobra?"));
        m.publicar();
        ReflectionTestUtils.setField(m, "id", id);
        ReflectionTestUtils.setField(m, "version", 0L);
        return m;
    }

    private static Desafio desafioSecuencia(TipoDesafio tipo, int orden, long base) {
        List<TarjetaPaso> tarjetas = new ArrayList<>();
        String[] textos = {"Primero", "Segundo", "Tercero", "Distractor"};
        int[] posiciones = {2, 0, 3, 1};
        for (int i = 0; i < 4; i++) {
            TarjetaPaso t = new TarjetaPaso(textos[i] + " " + base, i < 3 ? i + 1 : null, posiciones[i]);
            ReflectionTestUtils.setField(t, "id", base + i + 1);
            tarjetas.add(t);
        }
        Desafio d = new Desafio(tipo, orden, "Caso " + orden + " de secuencia", tarjetas);
        ReflectionTestUtils.setField(d, "id", base);
        return d;
    }

    /** Misión publicada con casos 18000/20 (inicial), 20000/20 (prueba) y 45000/25 (transferencia). */
    static Mision misionPublicada(long id, Docente d, Curso c) {
        Mision m = new Mision(d, c);
        m.actualizarDatos("Comprar con presupuesto", "Calcular descuentos", "MA07 OA 04",
                "Robi necesita comprar una mochila", asignatura(1L, "MA"), TipoEnsenanza.CALCULO,
                TipoCalculo.DESCUENTO, c);
        m.reemplazarDesafios(List.of(
                desafio(TipoDesafio.INICIAL, 1, 18000, 20),
                desafio(TipoDesafio.PRUEBA, 2, 20000, 20),
                desafio(TipoDesafio.TRANSFERENCIA, 3, 45000, 25)));
        m.sincronizarPatrones(Map.of(TipoPatron.PORCENTAJE_COMO_PESOS, "¿Son pesos o una parte?"));
        m.publicar();
        ReflectionTestUtils.setField(m, "id", id);
        ReflectionTestUtils.setField(m, "version", 0L);
        return m;
    }

    private static Desafio desafio(TipoDesafio tipo, int orden, int precio, int porcentaje) {
        BigDecimal p = BigDecimal.valueOf(precio);
        BigDecimal pct = BigDecimal.valueOf(porcentaje);
        return new Desafio(tipo, orden, "Caso " + orden + " del ejemplo", p, pct,
                TipoCalculo.DESCUENTO.resultadoCorrecto(p, pct));
    }
}
