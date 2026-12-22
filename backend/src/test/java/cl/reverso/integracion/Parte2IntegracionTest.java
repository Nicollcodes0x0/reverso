package cl.reverso.integracion;

import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.RegistroCambioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Casos de la Parte 2 (sección 5.7 de la pauta) por HTTP. El perfil test apunta MongoDB a un puerto
 * cerrado, así que toda esta clase corre además con la base NoSQL caída (caso 7).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Parte2IntegracionTest {

    private static final AtomicInteger SERIE = new AtomicInteger();
    private static final String APUNTE = """
            {"titulo":"%s","contenido":"Contenido del apunte","tipo":"IDEA","asignaturaId":1}""";
    private static final String MISION = """
            {"titulo":"%s","objetivo":"Calcular el precio con descuento","codigoOA":"MA07 OA 04",
             "contexto":"Robi va a la feria y quiere pagar lo justo por su mochila nueva.",
             "asignaturaId":1,"tipoEnsenanza":"CALCULO","tipoCalculo":"DESCUENTO","cursoId":%d,
             "desafios":[
               {"tipo":"INICIAL","enunciado":"Una mochila cuesta $18.000 con 20 %%","precio":18000,"porcentaje":20},
               {"tipo":"PRUEBA","enunciado":"Una mochila cuesta $20.000 con 20 %%","precio":20000,"porcentaje":20},
               {"tipo":"TRANSFERENCIA","enunciado":"Una chaqueta cuesta $45.000 con 25 %%","precio":45000,"porcentaje":25}],
             "patrones":[{"tipo":"PORCENTAJE_COMO_PESOS","preguntaGuia":"¿El 20 son pesos o una parte del precio?"}]}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired MisionRepository misiones;
    @MockitoSpyBean RegistroCambioRepository registros;

    private String docente;
    private String otroDocente;
    private String ana;
    private String beto;
    private long anaId;
    private long cursoId;

    @BeforeEach
    void cuentas() throws Exception {
        int n = SERIE.incrementAndGet();
        docente = registrar("Profe Uno", "p" + n + "@test.cl", "DOCENTE", "");
        otroDocente = registrar("Profe Dos", "q" + n + "@test.cl", "DOCENTE", "");
        JsonNode curso = leer(api(GET, "/api/docente/cursos", null, docente)).get(0);
        cursoId = curso.get("id").asLong();
        String codigo = ",\"codigoCurso\":\"" + curso.get("codigo").asText() + "\"";
        ana = registrar("Ana Test", "a" + n + "@test.cl", "ESTUDIANTE", codigo);
        beto = registrar("Beto Test", "b" + n + "@test.cl", "ESTUDIANTE", codigo);
        anaId = leer(api(GET, "/api/docente/cursos/estudiantes?q=ana", null, docente)).at("/contenido/0/id").asLong();
    }

    @Test
    void casos1y2_elEstudianteGestionaLoSuyoYNoLoAjeno() throws Exception {
        long id = crearApunte(ana, "Mi idea");
        api(PUT, "/api/estudiante/apuntes/" + id, APUNTE.formatted("Mi idea mejorada"), ana).andExpect(status().isOk());
        api(GET, "/api/estudiante/apuntes?q=MEJORADA&tipo=IDEA", null, ana).andExpect(jsonPath("$.totalElementos").value(1));

        api(GET, "/api/estudiante/apuntes/" + id, null, beto).andExpect(status().isForbidden());
        api(PUT, "/api/estudiante/apuntes/" + id, APUNTE.formatted("Hackeado"), beto).andExpect(status().isForbidden());
        api(DELETE, "/api/estudiante/apuntes/" + id, null, beto).andExpect(status().isForbidden());
        api(GET, "/api/estudiante/apuntes", null, beto).andExpect(jsonPath("$.totalElementos").value(0));

        api(DELETE, "/api/estudiante/apuntes/" + id, null, ana).andExpect(status().isNoContent());
        api(GET, "/api/estudiante/apuntes/" + id, null, ana).andExpect(status().isNotFound());
    }

    @Test
    void caso3_elEstudianteNoEntraALasRutasDelDocente() throws Exception {
        for (String ruta : new String[]{"/cursos/buscar", "/apuntes", "/historial", "/ia/conversaciones"}) {
            api(GET, "/api/docente" + ruta, null, ana).andExpect(status().isForbidden());
        }
        api(POST, "/api/docente/ia/premium", "{\"codigo\":\"CODIGO-PRUEBA\"}", ana).andExpect(status().isForbidden());
    }

    @Test
    void casos4y6_elDocenteCreaEnNombreEliminaRestauraYQuedaElHistorial() throws Exception {
        String form = "{\"estudianteId\":" + anaId + ",\"apunte\":" + APUNTE.formatted("Para Ana") + "}";
        long id = leer(api(POST, "/api/docente/apuntes", form, docente).andExpect(status().isCreated())
                .andExpect(jsonPath("$.creadoPorDocente").value(true))).get("id").asLong();
        api(GET, "/api/estudiante/apuntes", null, ana).andExpect(jsonPath("$.contenido[0].titulo").value("Para Ana"));
        api(DELETE, "/api/docente/apuntes/" + id, null, otroDocente).andExpect(status().isForbidden());

        api(DELETE, "/api/docente/apuntes/" + id, null, docente).andExpect(status().isNoContent());
        api(GET, "/api/docente/apuntes/papelera", null, docente).andExpect(jsonPath("$.totalElementos").value(1));
        api(POST, "/api/docente/apuntes/" + id + "/restaurar", "", docente).andExpect(status().isOk());

        api(GET, "/api/docente/historial?tipo=APUNTE", null, docente)
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.contenido[0].accion").value("RESTAURAR"))
                .andExpect(jsonPath("$.contenido[0].usuario").value(containsString("@test.cl")))
                .andExpect(jsonPath("$.contenido[0].fecha").exists());
        api(GET, "/api/docente/historial", null, otroDocente).andExpect(jsonPath("$.totalElementos").value(0));
    }

    @Test
    void elDocenteHaceCrudDeSusCursos() throws Exception {
        long id = leer(api(POST, "/api/docente/cursos", "{\"nombre\":\"2° medio B\",\"anio\":2026}", docente)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").value(containsString("RV-")))).get("id").asLong();
        api(POST, "/api/docente/cursos", "{\"nombre\":\"2° MEDIO b\",\"anio\":2026}", docente)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errores.nombre").exists());
        api(PUT, "/api/docente/cursos/" + id, "{\"nombre\":\"2° medio C\",\"anio\":2026}", docente).andExpect(status().isOk());
        api(GET, "/api/docente/cursos/buscar?q=medio c", null, docente).andExpect(jsonPath("$.totalElementos").value(1));
        api(PUT, "/api/docente/cursos/" + id, "{\"nombre\":\"Ajeno\",\"anio\":2026}", otroDocente).andExpect(status().isForbidden());
        api(DELETE, "/api/docente/cursos/" + id, null, docente).andExpect(status().isNoContent());
        api(GET, "/api/docente/cursos/" + id, null, docente).andExpect(status().isNotFound());
        api(POST, "/api/docente/cursos/" + id + "/restaurar", "", docente).andExpect(status().isOk());
    }

    @Test
    void unCursoConMisionPublicadaNoSeElimina() throws Exception {
        long mision = crearMision("Publicada");
        api(POST, "/api/docente/misiones/" + mision + "/publicar", "", docente).andExpect(status().isOk());
        api(DELETE, "/api/docente/cursos/" + cursoId, null, docente).andExpect(status().isConflict());
        api(POST, "/api/docente/misiones/" + mision + "/archivar", "", docente).andExpect(status().isOk());
        api(DELETE, "/api/docente/cursos/" + cursoId, null, docente).andExpect(status().isNoContent());
        api(POST, "/api/docente/misiones/" + mision + "/publicar", "", docente).andExpect(status().isConflict());
    }

    @Test
    void caso5_losValidadoresPropiosRespondenPorCampo() throws Exception {
        api(POST, "/api/estudiante/apuntes", APUNTE.formatted("Escríbeme a ana@correo.cl"), ana)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").value(containsString("no escribas RUT")));
    }

    @Test
    void siElHistorialFallaLaMisionTampocoSeGuarda() throws Exception {
        long antes = misiones.count();
        doThrow(new DataIntegrityViolationException("falla simulada")).when(registros).save(any());
        api(POST, "/api/docente/misiones", MISION.formatted("No debe quedar", cursoId), docente)
                .andExpect(status().is5xxServerError());
        assertThat(misiones.count()).isEqualTo(antes);
    }

    @Test
    void caso7_conMongoCaidoSoloFallaLoQueLoUsa() throws Exception {
        long mision = crearMision("Con Mongo caído");
        api(POST, "/api/docente/misiones/" + mision + "/publicar", "", docente).andExpect(status().isOk());
        String base = "/api/estudiante/misiones/" + mision;
        api(POST, base + "/tutor", "{\"mensaje\":\"hola\"}", ana).andExpect(status().isConflict()); // antes del caso inicial
        api(POST, base + "/inicial", "{\"respuesta\":17980,\"explicacion\":\"le resté 20\"}", ana).andExpect(status().isCreated());

        api(POST, base + "/tutor", "{\"mensaje\":\"no entiendo\"}", ana).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value(containsString("El resto de REVERSO sigue funcionando")));
        api(GET, "/api/docente/misiones/" + mision + "/trazas", null, docente).andExpect(status().isServiceUnavailable());

        // Probar con Robi escribe una traza en MongoDB: falla en silencio y la prueba queda guardada.
        api(POST, base + "/probar", """
                {"pasos":[{"operacion":"RESTAR","operandoA":"precio","operandoB":"porcentaje"}]}""", ana)
                .andExpect(status().is2xxSuccessful());
        api(GET, "/api/ia/estado", null, ana).andExpect(jsonPath("$.usadasHoy").value(0));
    }

    @Test
    void planPremiumConCodigoYLimiteDiario() throws Exception {
        api(POST, "/api/docente/ia/premium", "{\"codigo\":\"malo\"}", docente)
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errores.codigo").exists());
        api(GET, "/api/ia/estado", null, ana).andExpect(jsonPath("$.plan").value("GRATIS")).andExpect(jsonPath("$.limiteDiario").value(2));
        api(POST, "/api/docente/ia/premium", "{\"codigo\":\"CODIGO-PRUEBA\"}", docente).andExpect(jsonPath("$.plan").value("PREMIUM"));
        api(GET, "/api/ia/estado", null, ana).andExpect(jsonPath("$.plan").value("PREMIUM"));
        api(DELETE, "/api/docente/ia/premium", null, docente).andExpect(jsonPath("$.plan").value("GRATIS"));
        // La IA está apagada en las pruebas: avisa con 503 y devuelve la consulta.
        api(POST, "/api/docente/ia/borrador-mision", """
                {"tema":"ofertas de la feria","asignaturaId":1,"tipoEnsenanza":"CALCULO","tipoCalculo":"DESCUENTO"}""", docente)
                .andExpect(status().isServiceUnavailable());
        api(GET, "/api/ia/estado", null, docente).andExpect(jsonPath("$.usadasHoy").value(0));
    }

    // ---------------------------------------------------------------- ayudas

    private long crearApunte(String token, String titulo) throws Exception {
        return leer(api(POST, "/api/estudiante/apuntes", APUNTE.formatted(titulo), token)
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private long crearMision(String titulo) throws Exception {
        return leer(api(POST, "/api/docente/misiones", MISION.formatted(titulo, cursoId), docente)
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private String registrar(String nombre, String email, String rol, String extra) throws Exception {
        return leer(api(POST, "/api/auth/registro", """
                {"nombre":"%s","email":"%s","password":"Clave1234","rol":"%s"%s}""".formatted(nombre, email, rol, extra), null)
                .andExpect(status().isCreated())).get("token").asText();
    }

    private ResultActions api(HttpMethod metodo, String url, String cuerpo, String token) throws Exception {
        var peticion = request(metodo, url);
        if (cuerpo != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
        }
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(peticion);
    }

    private JsonNode leer(ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
    }
}
