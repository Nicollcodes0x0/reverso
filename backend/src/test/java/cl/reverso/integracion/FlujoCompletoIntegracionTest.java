package cl.reverso.integracion;

import cl.reverso.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Recorre por HTTP los casos que ejecutará el docente (sección 4.4 de la pauta),
 * con la seguridad, la validación y la base de datos reales (H2 en memoria).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FlujoCompletoIntegracionTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;

    private static final String MISION = """
            {"titulo":"%s","objetivo":"Calcular el precio con descuento","codigoOA":"MA07 OA 04",
             "contexto":"Robi va a la feria y quiere pagar lo justo por su mochila nueva.",
             "asignaturaId":1,"tipoEnsenanza":"CALCULO","tipoCalculo":"DESCUENTO","cursoId":%d,
             "desafios":[
               {"tipo":"INICIAL","enunciado":"Una mochila cuesta $18.000 con 20 %%","precio":18000,"porcentaje":20},
               {"tipo":"PRUEBA","enunciado":"Una mochila cuesta $20.000 con 20 %%","precio":20000,"porcentaje":20},
               {"tipo":"TRANSFERENCIA","enunciado":"Una chaqueta cuesta $45.000 con 25 %%","precio":45000,"porcentaje":25}],
             "patrones":[{"tipo":"PORCENTAJE_COMO_PESOS","preguntaGuia":"¿El 20 son pesos o una parte del precio?"}]%s}
            """;

    @Test
    void recorreLosCasosDelDocenteDePuntaAPunta() throws Exception {
        // Caso 1: registrar docente y estudiante, e iniciar sesión.
        JsonNode docente = leer(pub("/api/auth/registro", """
                {"nombre":"Profe Test","email":"profe@test.cl","password":"Clave1234","rol":"DOCENTE"}""")
                .andExpect(status().isCreated()));
        String tokenDocente = docente.get("token").asText();
        JsonNode cursos = leer(api(GET, "/api/docente/cursos", tokenDocente));
        long cursoId = cursos.get(0).get("id").asLong();
        String codigo = cursos.get(0).get("codigo").asText();

        pub("/api/auth/registro", """
                {"nombre":"Alumna Test","email":"alumna@test.cl","password":"Clave1234","rol":"ESTUDIANTE","codigoCurso":"%s"}"""
                .formatted(codigo)).andExpect(status().isCreated());
        String tokenEstudiante = leer(pub("/api/auth/login", """
                {"email":"alumna@test.cl","password":"Clave1234"}""").andExpect(status().isOk())).get("token").asText();
        pub("/api/auth/login", """
                {"email":"alumna@test.cl","password":"mala12345"}""").andExpect(status().isUnauthorized());

        // Caso 2: crear una misión con todos sus datos (queda en borrador).
        JsonNode creada = leer(api(POST, "/api/docente/misiones", MISION.formatted("Mochila", cursoId, ""), tokenDocente)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("BORRADOR")));
        long id = creada.get("id").asLong();

        // Regla: el borrador no es visible para el estudiante.
        api(GET, "/api/estudiante/misiones/" + id, tokenEstudiante).andExpect(status().isNotFound());

        // Caso 3: buscar y filtrar en el listado paginado y abrir el detalle.
        api(GET, "/api/docente/misiones?q=moch&estado=BORRADOR&page=0&size=10", tokenDocente)
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].titulo").value("Mochila"));
        api(GET, "/api/docente/misiones?estado=PUBLICADA", tokenDocente)
                .andExpect(jsonPath("$.totalElementos").value(0));
        api(GET, "/api/docente/misiones/" + id, tokenDocente)
                .andExpect(jsonPath("$.desafios[1].resultadoEsperado").value(16000));

        // Caso 4: editar y ver el cambio en el listado y el detalle.
        long version = creada.get("version").asLong();
        api(PUT, "/api/docente/misiones/" + id, MISION.formatted("Mochila nueva", cursoId, ",\"version\":" + version), tokenDocente)
                .andExpect(status().isOk());
        api(GET, "/api/docente/misiones?q=nueva", tokenDocente).andExpect(jsonPath("$.totalElementos").value(1));
        api(GET, "/api/docente/misiones/" + id, tokenDocente).andExpect(jsonPath("$.titulo").value("Mochila nueva"));
        // Editar con una versión antigua → conflicto.
        api(PUT, "/api/docente/misiones/" + id, MISION.formatted("Mochila", cursoId, ",\"version\":" + version), tokenDocente)
                .andExpect(status().isConflict());

        // Caso 6: duplicado e incoherente.
        api(POST, "/api/docente/misiones", MISION.formatted("mochila NUEVA", cursoId, ""), tokenDocente)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errores.titulo").exists());
        api(POST, "/api/docente/misiones", MISION.formatted("Otra", cursoId, "").replace("\"porcentaje\":25", "\"porcentaje\":120"), tokenDocente)
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errores['desafios[2].porcentaje']").exists());

        // Caso 7: formulario vacío → un mensaje por campo.
        api(POST, "/api/docente/misiones", "{}", tokenDocente)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").value("Este campo es obligatorio."))
                .andExpect(jsonPath("$.errores.codigoOA").exists());

        // Caso 10: el estudiante usa la misión publicada de principio a fin.
        api(POST, "/api/docente/misiones/" + id + "/publicar", "", tokenDocente).andExpect(status().isOk());
        api(GET, "/api/estudiante/misiones", tokenEstudiante).andExpect(jsonPath("$.contenido[0].miEstado").value("NO_INICIADA"));
        api(POST, "/api/estudiante/misiones/" + id + "/inicial", """
                {"respuesta":17980,"explicacion":"le resté 20"}""", tokenEstudiante).andExpect(status().isCreated());
        api(POST, "/api/estudiante/misiones/" + id + "/probar", """
                {"pasos":[{"operacion":"RESTAR","operandoA":"precio","operandoB":"porcentaje"}]}""", tokenEstudiante)
                .andExpect(jsonPath("$.correcta").value(false))
                .andExpect(jsonPath("$.patronDetectado").value("PORCENTAJE_COMO_PESOS"));
        api(POST, "/api/estudiante/misiones/" + id + "/probar", """
                {"pasos":[{"operacion":"MULTIPLICAR","operandoA":"precio","operandoB":"porcentaje"},
                          {"operacion":"DIVIDIR","operandoA":"paso:1","operandoB":"100"},
                          {"operacion":"RESTAR","operandoA":"precio","operandoB":"paso:2"}]}""", tokenEstudiante)
                .andExpect(jsonPath("$.correcta").value(true));
        api(POST, "/api/estudiante/misiones/" + id + "/transferencia", """
                {"respuesta":33750,"reflexion":"El porcentaje es una parte del precio, no pesos."}""", tokenEstudiante)
                .andExpect(jsonPath("$.transferenciaCorrecta").value(true));
        api(GET, "/api/docente/misiones/" + id + "/resumen", tokenDocente)
                .andExpect(jsonPath("$.completaron").value(1))
                .andExpect(jsonPath("$.ganancia").value(100.0))
                .andExpect(jsonPath("$.patrones[0].tipo").value("PORCENTAJE_COMO_PESOS"));

        // Seguridad: el estudiante no entra a rutas de docente; sin token, 401.
        api(GET, "/api/docente/misiones", tokenEstudiante).andExpect(status().isForbidden());
        mvc.perform(get("/api/docente/misiones")).andExpect(status().isUnauthorized());

        // Caso 5: eliminar (lógico) → deja de aparecer; luego se restaura desde la papelera.
        api(DELETE, "/api/docente/misiones/" + id, tokenDocente).andExpect(status().isNoContent());
        api(GET, "/api/docente/misiones", tokenDocente).andExpect(jsonPath("$.totalElementos").value(0));
        api(GET, "/api/estudiante/misiones/" + id, tokenEstudiante).andExpect(status().isNotFound());
        api(GET, "/api/docente/misiones/papelera", tokenDocente).andExpect(jsonPath("$.totalElementos").value(1));
        api(POST, "/api/docente/misiones/" + id + "/restaurar", "", tokenDocente).andExpect(status().isOk());

        // Caso 8: ruta inexistente → 404 propio.
        api(GET, "/api/no-existe", tokenDocente).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("No encontrado"));
    }

    /** Misión de Artes Visuales (secuencia): ordenar tarjetas con un distractor. */
    private static final String MISION_SECUENCIA = """
            {"titulo":"Mezclar colores","objetivo":"Obtener colores secundarios","codigoOA":"AR07 OA 04",
             "contexto":"Robi quiere pintar un mural en Valparaíso y no sabe mezclar colores.",
             "asignaturaId":%d,"tipoEnsenanza":"SECUENCIA","cursoId":%d,
             "desafios":[
               {"tipo":"INICIAL","enunciado":"¿Cómo se prepara el naranjo?","tarjetas":[
                 {"texto":"Poner amarillo"},{"texto":"Agregar rojo"},{"texto":"Mezclar"},{"texto":"Agregar azul","distractor":true}]},
               {"tipo":"PRUEBA","enunciado":"Robi necesita verde para las araucarias","tarjetas":[
                 {"texto":"Limpiar el pincel"},{"texto":"Poner amarillo"},{"texto":"Agregar azul"},{"texto":"Mezclar parejo"},
                 {"texto":"Agregar rojo","distractor":true}]},
               {"tipo":"TRANSFERENCIA","enunciado":"Ahora prepara color morado","tarjetas":[
                 {"texto":"Poner rojo"},{"texto":"Agregar azul"},{"texto":"Mezclar parejo"},{"texto":"Agregar amarillo","distractor":true}]}],
             "patrones":[{"tipo":"INVIERTE_ORDEN","preguntaGuia":"¿Qué tiene que pasar primero?"},
                         {"tipo":"USA_DISTRACTOR","preguntaGuia":"¿Cuál de tus pasos no va?"}]}
            """;

    @Test
    void unaMisionDeSecuenciaFuncionaDePuntaAPunta() throws Exception {
        String tokenDocente = leer(pub("/api/auth/registro", """
                {"nombre":"Profe Artes","email":"artes@test.cl","password":"Clave1234","rol":"DOCENTE"}""")).get("token").asText();
        JsonNode curso = leer(api(GET, "/api/docente/cursos", tokenDocente)).get(0);
        JsonNode asignaturas = leer(api(GET, "/api/docente/asignaturas", tokenDocente));
        long artes = 0;
        for (JsonNode a : asignaturas) {
            if ("AR".equals(a.get("codigo").asText())) {
                artes = a.get("id").asLong();
            }
        }
        // Un patrón de cálculo no corresponde a una misión de secuencia.
        api(POST, "/api/docente/misiones", MISION_SECUENCIA.formatted(artes, curso.get("id").asLong())
                .replace("INVIERTE_ORDEN", "OLVIDA_DIVIDIR_POR_CIEN"), tokenDocente)
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errores['patrones[0].tipo']").exists());

        JsonNode creada = leer(api(POST, "/api/docente/misiones", MISION_SECUENCIA.formatted(artes, curso.get("id").asLong()),
                tokenDocente).andExpect(status().isCreated())
                .andExpect(jsonPath("$.asignatura.codigo").value("AR"))
                .andExpect(jsonPath("$.desafios[1].tarjetas[0].ordenCorrecto").value(1))
                .andExpect(jsonPath("$.desafios[1].tarjetas[4].ordenCorrecto").doesNotExist()));
        long id = creada.get("id").asLong();
        api(POST, "/api/docente/misiones/" + id + "/publicar", "", tokenDocente).andExpect(status().isOk());

        pub("/api/auth/registro", """
                {"nombre":"Alumno Artes","email":"alumno.artes@test.cl","password":"Clave1234","rol":"ESTUDIANTE","codigoCurso":"%s"}"""
                .formatted(curso.get("codigo").asText())).andExpect(status().isCreated());
        String tokenEstudiante = leer(pub("/api/auth/login", """
                {"email":"alumno.artes@test.cl","password":"Clave1234"}""")).get("token").asText();

        // El estudiante recibe las tarjetas sin el orden válido.
        JsonNode vista = leer(api(GET, "/api/estudiante/misiones/" + id, tokenEstudiante)
                .andExpect(jsonPath("$.tipoEnsenanza").value("SECUENCIA"))
                .andExpect(jsonPath("$.casosPrueba[0].tarjetas[0].ordenCorrecto").doesNotExist()));
        JsonNode detalle = leer(api(GET, "/api/docente/misiones/" + id, tokenDocente));
        long[] inicial = idsValidos(detalle.get("desafios").get(0));
        long[] prueba = idsValidos(detalle.get("desafios").get(1));
        long distractorPrueba = detalle.get("desafios").get(1).get("tarjetas").get(4).get("id").asLong();
        long[] transferencia = idsValidos(detalle.get("desafios").get(2));
        assertThat(vista.get("casosPrueba").get(0).get("tarjetas")).hasSize(5);

        api(POST, "/api/estudiante/misiones/" + id + "/inicial", """
                {"orden":[%d,%d,%d],"explicacion":"Primero el amarillo"}""".formatted(inicial[0], inicial[1], inicial[2]),
                tokenEstudiante).andExpect(status().isCreated());
        // Dos pasos invertidos → INVIERTE_ORDEN y la pregunta del docente, nunca la solución.
        api(POST, "/api/estudiante/misiones/" + id + "/probar", """
                {"tarjetas":[%d,%d,%d,%d]}""".formatted(prueba[0], prueba[2], prueba[1], prueba[3]), tokenEstudiante)
                .andExpect(jsonPath("$.correcta").value(false))
                .andExpect(jsonPath("$.patronDetectado").value("INVIERTE_ORDEN"))
                .andExpect(jsonPath("$.pasoConError").value(2))
                .andExpect(jsonPath("$.preguntaGuia").value("¿Qué tiene que pasar primero?"));
        // Un distractor → USA_DISTRACTOR.
        api(POST, "/api/estudiante/misiones/" + id + "/probar", """
                {"tarjetas":[%d,%d,%d,%d,%d]}""".formatted(prueba[0], prueba[1], distractorPrueba, prueba[2], prueba[3]),
                tokenEstudiante)
                .andExpect(jsonPath("$.patronDetectado").value("USA_DISTRACTOR"))
                .andExpect(jsonPath("$.casos[0].tarjetas[2].estado").value("DISTRACTOR"));
        api(POST, "/api/estudiante/misiones/" + id + "/probar", """
                {"tarjetas":[%d,%d,%d,%d]}""".formatted(prueba[0], prueba[1], prueba[2], prueba[3]), tokenEstudiante)
                .andExpect(jsonPath("$.correcta").value(true));
        api(POST, "/api/estudiante/misiones/" + id + "/transferencia", """
                {"orden":[%d,%d,%d],"reflexion":"Aprendí que el orden importa al mezclar colores."}"""
                .formatted(transferencia[0], transferencia[1], transferencia[2]), tokenEstudiante)
                .andExpect(jsonPath("$.transferenciaCorrecta").value(true));
        api(GET, "/api/docente/misiones/" + id + "/resumen", tokenDocente)
                .andExpect(jsonPath("$.completaron").value(1))
                .andExpect(jsonPath("$.patrones.length()").value(2));
        api(GET, "/api/docente/panel", tokenDocente)
                .andExpect(jsonPath("$.estudiantes").value(1))
                .andExpect(jsonPath("$.avancePromedio").value(100.0))
                .andExpect(jsonPath("$.explicaciones").value(3));
    }

    /** Ids de las tarjetas válidas de un desafío, en el orden correcto (el docente sí lo ve). */
    private static long[] idsValidos(JsonNode desafio) {
        java.util.List<long[]> pares = new java.util.ArrayList<>();
        for (JsonNode t : desafio.get("tarjetas")) {
            if (!t.get("ordenCorrecto").isNull()) {
                pares.add(new long[]{t.get("ordenCorrecto").asLong(), t.get("id").asLong()});
            }
        }
        return pares.stream().sorted(java.util.Comparator.comparingLong(p -> p[0])).mapToLong(p -> p[1]).toArray();
    }

    @Test
    void otroDocenteNoPuedeVerNiEditarUnaMisionAjena() throws Exception {
        String tokenA = leer(pub("/api/auth/registro", """
                {"nombre":"Profe A","email":"a@test.cl","password":"Clave1234","rol":"DOCENTE"}""")).get("token").asText();
        long cursoA = leer(api(GET, "/api/docente/cursos", tokenA)).get(0).get("id").asLong();
        long id = leer(api(POST, "/api/docente/misiones", MISION.formatted("Ajena", cursoA, ""), tokenA)).get("id").asLong();

        String tokenB = leer(pub("/api/auth/registro", """
                {"nombre":"Profe B","email":"b@test.cl","password":"Clave1234","rol":"DOCENTE"}""")).get("token").asText();
        api(GET, "/api/docente/misiones/" + id, tokenB).andExpect(status().isForbidden());
        api(DELETE, "/api/docente/misiones/" + id, tokenB).andExpect(status().isForbidden());
    }

    @Test
    void registroConCodigoInvalidoNoDejaUsuarioHuerfano() throws Exception {
        long antes = usuarios.count();
        pub("/api/auth/registro", """
                {"nombre":"Sin Curso","email":"sincurso@test.cl","password":"Clave1234","rol":"ESTUDIANTE","codigoCurso":"NOEXISTE"}""")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errores.codigoCurso").exists());
        assertThat(usuarios.count()).isEqualTo(antes);
    }

    @Test
    void registroDuplicadoMuestraElErrorJuntoAlCorreo() throws Exception {
        String cuerpo = """
                {"nombre":"Repetida","email":"rep@test.cl","password":"Clave1234","rol":"DOCENTE"}""";
        pub("/api/auth/registro", cuerpo).andExpect(status().isCreated());
        pub("/api/auth/registro", cuerpo).andExpect(status().isConflict()).andExpect(jsonPath("$.errores.email").exists());
        pub("/api/auth/registro", """
                {"nombre":"X","email":"no-es-correo","password":"corta","rol":"DOCENTE"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void elEstudianteEligeASuRobotYSoloElEstudiantePuede() throws Exception {
        String tokenDocente = leer(pub("/api/auth/registro", """
                {"nombre":"Profe Robots","email":"robots@test.cl","password":"Clave1234","rol":"DOCENTE"}""")).get("token").asText();
        String codigo = leer(api(GET, "/api/docente/cursos", tokenDocente)).get(0).get("codigo").asText();
        String token = leer(pub("/api/auth/registro", """
                {"nombre":"Sofía Díaz","email":"sofia@test.cl","password":"Clave1234","rol":"ESTUDIANTE","codigoCurso":"%s"}"""
                .formatted(codigo))).get("token").asText();

        api(GET, "/api/estudiante/perfil", token).andExpect(status().isOk())
                .andExpect(jsonPath("$.companero").doesNotExist());
        api(PUT, "/api/estudiante/perfil/companero", """
                {"companero":"RUBI","nombre":"R2","tratamiento":"ELLA"}""", token)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.nombre").exists());
        api(PUT, "/api/estudiante/perfil/companero", """
                {"companero":"RUBI","nombre":"","tratamiento":"ELLA"}""", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companero").value("RUBI"))
                .andExpect(jsonPath("$.nombreCompanero").value("Rubí"));
        api(GET, "/api/estudiante/perfil", tokenDocente).andExpect(status().isForbidden());
    }

    /** POST sin token (registro e inicio de sesión). */
    private ResultActions pub(String url, String cuerpo) throws Exception {
        return mvc.perform(request(POST, url).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions api(HttpMethod metodo, String url, String token) throws Exception {
        return api(metodo, url, "", token);
    }

    private ResultActions api(HttpMethod metodo, String url, String cuerpo, String token) throws Exception {
        return mvc.perform(request(metodo, url).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private JsonNode leer(ResultActions resultado) throws Exception {
        return json.readTree(resultado.andReturn().getResponse().getContentAsString());
    }
}
