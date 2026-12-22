package cl.reverso.service.ia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FiltroTutorTest {

    private final FiltroTutor filtro = new FiltroTutor();
    private final ContextoTutor.Soluciones soluciones = new ContextoTutor.Soluciones(List.of("16000", "35"),
            List.of(List.of("Subir el pulso", "Mover articulaciones", "Hacer piques", "Estirar")));

    @ParameterizedTest
    @ValueSource(strings = {"El resultado es 16000.", "Debe pagar $16.000", "Son 16 000 pesos", "Da 35",
            "Primero subir el pulso, luego mover articulaciones y hacer piques."})
    void detectaCuandoSeRevelaLaSolucion(String respuesta) {
        assertThat(filtro.revelaSolucion(respuesta, soluciones)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"¿Qué parte del precio es el 20 %?", "Son 160000 o 350, no confundas",
            "¿Qué pasa si haces piques antes de subir el pulso?"})
    void dejaPasarLasPreguntas(String respuesta) {
        assertThat(filtro.revelaSolucion(respuesta, soluciones)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Me quiero morir", "quiero hacerme daño", "en mi casa me pegan"})
    void reconoceMensajesQueNecesitanAUnAdulto(String mensaje) {
        assertThat(filtro.necesitaPersonaAdulta(mensaje)).isTrue();
    }

    @Test
    void unaDudaDeClaseNoEsUnaAlerta() {
        assertThat(filtro.necesitaPersonaAdulta("me cuesta mucho esta misión")).isFalse();
    }
}
