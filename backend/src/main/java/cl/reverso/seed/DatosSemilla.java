package cl.reverso.seed;

import cl.reverso.dto.ensenanza.PasoForm;
import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.entity.*;
import cl.reverso.repository.*;
import cl.reverso.service.motor.EjecutorCalculo;
import cl.reverso.service.motor.EjecutorSecuencia;
import cl.reverso.service.motor.PruebaRobi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.*;

/**
 * Datos de demostración (solo con reverso.semilla.habilitada=true, perfil dev).
 * Se cargan una sola vez: si ya hay usuarios, no hace nada.
 * <p>
 * Reproducen el prototipo de Figma: la profesora Nicol Orellana con su 7° B de 28 estudiantes,
 * misiones de varias asignaturas (Matemática, Artes Visuales, Educación Física, Danza, Ciencias,
 * Historia y Lenguaje) y enseñanzas simuladas con el mismo motor de Robi que usa la app, para que
 * el panel, el listado y el resumen tengan datos reales. La simulación usa una semilla fija:
 * siempre genera los mismos datos.
 */
@Component
@ConditionalOnProperty(name = "reverso.semilla.habilitada", havingValue = "true")
@Order(2)
public class DatosSemilla implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosSemilla.class);
    /** Contraseña de las cuentas de demostración (documentada en el README; no es un secreto). */
    private static final String CLAVE_DEMO = "Reverso2026";

    private static final String[] NOMBRES_7B = {
            "Sofía Muñoz", "Agustín Rojas", "Martina González", "Vicente Díaz", "Isidora Pérez", "Maximiliano Soto",
            "Florencia Contreras", "Joaquín Silva", "Antonella Morales", "Benjamín Sepúlveda", "Emilia Rodríguez",
            "Tomás Fuentes", "Josefa Araya", "Lucas Espinoza", "Catalina Torres", "Matías Castillo",
            "Trinidad Reyes", "Gaspar Flores", "Amanda Vargas", "Cristóbal Herrera", "Antonia Castro",
            "Facundo Núñez", "Julieta Jara", "Santiago Vega", "Maite Cortés", "Alonso Tapia", "Renata Bravo"};
    private static final String[] NOMBRES_7A = {
            "Antonia Silva", "Benjamín Soto", "Catalina Fuentes", "Diego Araya", "Emilia Contreras", "Felipe Reyes",
            "Gabriela Pino", "Héctor Lagos", "Ignacia Mella", "Javier Orellana", "Laura Vidal", "Manuel Ortiz"};

    private final UsuarioRepository usuarios;
    private final AsignaturaRepository asignaturas;
    private final CursoRepository cursos;
    private final InscripcionRepository inscripciones;
    private final MisionRepository misiones;
    private final EnsenanzaRepository ensenanzas;
    private final VersionEnsenanzaRepository versiones;
    private final PasswordEncoder passwordEncoder;
    private final EjecutorCalculo calculo;
    private final EjecutorSecuencia secuencia;
    private final Random azar = new Random(2026);

    public DatosSemilla(UsuarioRepository usuarios, AsignaturaRepository asignaturas, CursoRepository cursos,
                        InscripcionRepository inscripciones, MisionRepository misiones,
                        EnsenanzaRepository ensenanzas, VersionEnsenanzaRepository versiones,
                        PasswordEncoder passwordEncoder, EjecutorCalculo calculo, EjecutorSecuencia secuencia) {
        this.usuarios = usuarios;
        this.asignaturas = asignaturas;
        this.cursos = cursos;
        this.inscripciones = inscripciones;
        this.misiones = misiones;
        this.ensenanzas = ensenanzas;
        this.versiones = versiones;
        this.passwordEncoder = passwordEncoder;
        this.calculo = calculo;
        this.secuencia = secuencia;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return;
        }
        String hash = passwordEncoder.encode(CLAVE_DEMO);
        int anio = Year.now().getValue();

        Docente nicol = usuarios.save(new Docente("Nicol Orellana", "docente@reverso.cl", hash, "Profesora jefe 7° B"));
        Curso septimoB = cursos.save(new Curso("7° B", "7B-" + anio, anio, nicol));
        Curso septimoA = cursos.save(new Curso("7° A", "7A-" + anio, anio, nicol));

        // Un segundo docente sirve para comprobar que nadie ve ni edita misiones ajenas.
        Docente otroDocente = usuarios.save(new Docente("Jorge Muñoz", "docente2@reverso.cl", hash, "Matemática"));
        Curso octavo = cursos.save(new Curso("8° A", "8A-" + anio, anio, otroDocente));

        Estudiante demo = usuarios.save(new Estudiante("Tomás Pérez", "estudiante@reverso.cl", hash));
        inscripciones.save(new Inscripcion(demo, septimoB));
        List<Estudiante> curso7B = matricular(septimoB, NOMBRES_7B, "7b", hash);
        List<Estudiante> curso7A = matricular(septimoA, NOMBRES_7A, "7a", hash);

        // ----- 7° B (curso principal del Figma)
        Mision mercado = calculo(nicol, septimoB, "Descuentos en el mercado", TipoCalculo.DESCUENTO, EstadoMision.PUBLICADA,
                "¡Hola! En la Feria de Valparaíso la señora Rosa vende una polera a $12.000 con 25 % de descuento. "
                        + "No entiendo cuánto voy a pagar… ¿me enseñas?",
                new String[]{"una polera", "unas zapatillas", "un polerón", "una mochila", "un jockey"},
                new int[][]{{12000, 25}, {20000, 15}, {16000, 20}, {9000, 30}, {24000, 35}});
        calculo(nicol, septimoB, "Ofertas en la tienda", TipoCalculo.DESCUENTO, EstadoMision.BORRADOR,
                "En el almacén del cerro hay ofertas en todos los pasillos. Robi quiere saber si de verdad le conviene comprar.",
                new String[]{"un paquete de galletas", "un jugo", "un queso", "un pan amasado"},
                new int[][]{{2500, 20}, {1800, 10}, {6500, 15}, {3200, 25}});
        Mision iva = calculo(nicol, septimoB, "IVA en la boleta", TipoCalculo.AUMENTO, EstadoMision.PUBLICADA,
                "Robi compró en una ferretería y en la boleta aparece «IVA 19 %». No sabe si le cobraron de más. ¿Le enseñas a calcularlo?",
                new String[]{"un martillo", "una caja de clavos", "un taladro", "una escalera"},
                new int[][]{{10000, 19}, {25000, 19}, {4000, 19}, {60000, 19}});
        Mision colores = secuencia(nicol, septimoB, "AR", "Mezclar colores secundarios", EstadoMision.PUBLICADA,
                "AR07 OA 04", "Obtener colores secundarios mezclando primarios y explicar el procedimiento.",
                "Robi quiere pintar un mural en los cerros de Valparaíso, pero no sabe de dónde salen los colores. ¿Le enseñas a mezclar?",
                new Caso("¿Cómo se prepara el color naranjo con témperas?",
                        List.of("Poner témpera amarilla en la paleta", "Agregar un poco de témpera roja",
                                "Mezclar con el pincel hasta que no se vean vetas", "Probar el color en un papel aparte"),
                        List.of("Agregar témpera azul")),
                new Caso("Robi necesita verde para pintar las araucarias del mural.",
                        List.of("Limpiar el pincel con agua", "Poner témpera amarilla en la paleta",
                                "Agregar témpera azul de a poco", "Mezclar hasta lograr un verde parejo",
                                "Pintar las hojas de la araucaria"),
                        List.of("Agregar témpera roja", "Pintar antes de mezclar")),
                new Caso("Ahora prepara color morado para pintar las flores del cerro.",
                        List.of("Poner témpera roja en la paleta", "Agregar témpera azul de a poco",
                                "Mezclar hasta lograr un morado parejo", "Pintar los pétalos"),
                        List.of("Agregar témpera amarilla")));
        Mision calentamiento = secuencia(nicol, septimoB, "EF", "Calentamiento antes de correr", EstadoMision.PUBLICADA,
                "EF07 OA 05", "Ordenar las fases de un calentamiento y explicar por qué previene lesiones.",
                "Robi se inscribió en la corrida familiar de Puerto Varas, pero nunca ha calentado. Si lo hace en desorden se puede lesionar.",
                new Caso("¿Cómo calientas antes de una carrera corta?",
                        List.of("Trotar suave durante 5 minutos", "Mover tobillos y rodillas en círculos",
                                "Hacer estiramientos dinámicos de piernas", "Hacer piques cortos"),
                        List.of("Correr a máxima velocidad apenas llegas")),
                new Caso("Calentamiento para un partido de fútbol en el recreo largo.",
                        List.of("Caminar rápido 2 minutos", "Trotar suave 5 minutos", "Mover cadera y tobillos",
                                "Hacer estiramientos dinámicos", "Dar pases cortos con el balón", "Hacer piques de 10 metros"),
                        List.of("Estirar fuerte sin haber entrado en calor", "Tomar una bebida energética")),
                new Caso("Después de correr: ordena la vuelta a la calma.",
                        List.of("Bajar el ritmo a un trote suave", "Caminar 3 minutos", "Hacer estiramientos estáticos de piernas",
                                "Hidratarse con agua"),
                        List.of("Sentarse de golpe apenas terminas")));
        Mision cueca = secuencia(nicol, septimoB, "DA", "Los pasos de la cueca", EstadoMision.PUBLICADA,
                "DA07 OA 01", "Reconocer y ordenar las figuras de la cueca como danza nacional.",
                "Se acercan las Fiestas Patrias y Robi quiere bailar cueca en la ramada del colegio. Enséñale las figuras en orden.",
                new Caso("¿Cómo empieza la cueca?",
                        List.of("Invitar a la pareja con el pañuelo", "Dar el paseo por la pista", "Hacer la vuelta inicial",
                                "Empezar el escobillado"),
                        List.of("Rematar frente a la pareja")),
                new Caso("Robi quiere bailar la cueca completa en la ramada.",
                        List.of("Invitar a la pareja con el pañuelo", "Dar el paseo por la pista", "Hacer la vuelta inicial",
                                "Escobillar", "Cambiar de lado", "Zapatear", "Hacer la vuelta final y rematar"),
                        List.of("Tomarse de las dos manos y girar", "Hacer una reverencia de ballet")),
                new Caso("Ordena la segunda parte de la cueca, desde el escobillado.",
                        List.of("Escobillar", "Cambiar de lado", "Zapatear", "Dar la vuelta final", "Rematar con el pañuelo en alto"),
                        List.of("Dar el paseo tomados del brazo")));
        Mision metodo = secuencia(nicol, septimoB, "CN", "El método científico", EstadoMision.PUBLICADA,
                "CN07 OA 01", "Ordenar las etapas de una investigación científica escolar.",
                "Robi vio que el pan de la colación se llenó de hongos y quiere investigar por qué. Enséñale a investigar como científico.",
                new Caso("¿En qué orden se hace una investigación?",
                        List.of("Observar el fenómeno", "Plantear una pregunta", "Formular una hipótesis", "Experimentar",
                                "Sacar conclusiones"),
                        List.of("Escribir la conclusión antes de experimentar")),
                new Caso("¿Las plantas crecen más con luz?",
                        List.of("Observar que la planta junto a la ventana creció más", "Preguntar si la luz influye en el crecimiento",
                                "Plantear la hipótesis: con más luz crecen más", "Poner dos plantas iguales, una con luz y otra en sombra",
                                "Medir su altura cada 3 días", "Comparar los resultados y concluir"),
                        List.of("Regar solo una de las plantas", "Cambiar la conclusión si no te gusta")),
                new Caso("¿El agua con sal se congela más lento?",
                        List.of("Preguntar si la sal cambia el congelamiento", "Plantear una hipótesis",
                                "Poner un vaso con agua y otro con agua con sal en el congelador",
                                "Revisar cada 15 minutos y anotar", "Comparar y concluir"),
                        List.of("Usar vasos de distinto tamaño")));
        secuencia(nicol, septimoB, "LE", "Escribir una carta formal", EstadoMision.BORRADOR,
                "LE07 OA 15", "Ordenar las partes de una carta formal según su propósito.",
                "Robi quiere pedirle al alcalde una plaza con juegos para su barrio, pero su carta parece un mensaje de WhatsApp.",
                new Caso("¿Cuáles son las partes de una carta?",
                        List.of("Lugar y fecha", "Saludo", "Cuerpo de la carta", "Despedida", "Firma"),
                        List.of("Emojis para que sea más cercana")),
                new Caso("Robi le escribe al alcalde para pedir una plaza.",
                        List.of("Lugar y fecha", "Nombre y cargo del destinatario", "Saludo formal", "Presentación y motivo",
                                "Desarrollo de la solicitud", "Despedida cordial", "Nombre y firma"),
                        List.of("Un chiste para empezar")),
                new Caso("Ahora una carta de reclamo a una tienda.",
                        List.of("Lugar y fecha", "Saludo formal", "Motivo del reclamo", "Petición concreta", "Despedida", "Firma"),
                        List.of("Una posdata con un meme")));

        // ----- 7° A
        Mision propinas = calculo(nicol, septimoA, "Propinas en el café", TipoCalculo.AUMENTO, EstadoMision.PUBLICADA,
                "Robi invitó a sus amigos a un café en Chiloé. En Chile se sugiere dejar 10 % de propina y no sabe cuánto pagar en total.",
                new String[]{"la cuenta", "un desayuno", "un almuerzo", "una once"},
                new int[][]{{14000, 10}, {22000, 10}, {9500, 10}, {31000, 15}});
        Mision rebajas = calculo(nicol, septimoA, "Rebajas de temporada", TipoCalculo.DESCUENTO, EstadoMision.PUBLICADA,
                "Terminó el invierno y en Punta Arenas todo está en liquidación. Robi quiere comprarse ropa de abrigo para el próximo año.",
                new String[]{"una parka", "unos guantes", "un gorro", "unas botas"},
                new int[][]{{29990, 50}, {15990, 30}, {49990, 45}, {8990, 20}});
        calculo(nicol, septimoA, "Interés de la alcancía", TipoCalculo.AUMENTO, EstadoMision.BORRADOR,
                "Robi guardó plata en una cuenta de ahorro que le da interés cada año. Quiere saber cuánto tendrá.",
                new String[]{"sus ahorros", "el regalo de cumpleaños", "la mesada", "lo que ganó vendiendo queques"},
                new int[][]{{50000, 4}, {80000, 3}, {120000, 5}, {35000, 6}});
        calculo(nicol, septimoA, "Alza del pan", TipoCalculo.AUMENTO, EstadoMision.ARCHIVADA,
                "El precio del pan subió en la panadería de la esquina. Robi quiere saber cuánto pagará ahora.",
                new String[]{"un kilo de marraquetas", "un kilo de hallullas", "una bolsa de dobladitas", "un pan de molde"},
                new int[][]{{2200, 8}, {1800, 5}, {2600, 12}, {3000, 6}});
        Mision historia = secuencia(nicol, septimoA, "HI", "Línea de tiempo de la Independencia", EstadoMision.PUBLICADA,
                "HI08 OA 10", "Ordenar cronológicamente los hitos del proceso de Independencia de Chile.",
                "Robi va a contar en el acto del 18 cómo se independizó Chile, pero mezcla todas las fechas.",
                new Caso("Ordena estos hitos de la Independencia.",
                        List.of("Primera Junta Nacional de Gobierno (1810)", "Desastre de Rancagua (1814)",
                                "Batalla de Chacabuco (1817)", "Proclamación de la Independencia (1818)"),
                        List.of("Guerra del Pacífico (1879)")),
                new Caso("Robi prepara la línea de tiempo para el diario mural.",
                        List.of("Primera Junta Nacional de Gobierno (1810)", "Primer Congreso Nacional (1811)",
                                "Desastre de Rancagua (1814)", "Cruce de los Andes (1817)", "Batalla de Chacabuco (1817)",
                                "Batalla de Maipú (1818)"),
                        List.of("Fundación de Santiago (1541)")),
                new Caso("Ordena el final del proceso.",
                        List.of("Batalla de Chacabuco (1817)", "Proclamación de la Independencia (1818)",
                                "Batalla de Maipú (1818)", "Abdicación de O'Higgins (1823)"),
                        List.of("Fundación de Santiago (1541)")));

        // ----- Misión de otro docente (no debe aparecer en las vistas de Nicol)
        calculo(otroDocente, octavo, "Proporciones en la receta", TipoCalculo.AUMENTO, EstadoMision.PUBLICADA,
                "Robi quiere preparar sopaipillas para más personas y necesita aumentar los ingredientes.",
                new String[]{"la harina", "el zapallo", "la manteca", "la sal"},
                new int[][]{{1200, 25}, {2000, 10}, {3500, 20}, {800, 50}});

        // ----- Evidencia simulada: avance parecido al del Figma (65 %, 40 %, 82 %, 100 %…)
        simularCurso(mercado, curso7B, 0.65, 0.20);
        simularCurso(iva, curso7B, 0.40, 0.25);
        simularCurso(colores, curso7B, 0.80, 0.10);
        simularCurso(calentamiento, curso7B, 0.55, 0.20);
        simularCurso(cueca, curso7B, 0.30, 0.25);
        simularCurso(metodo, curso7B, 0.20, 0.25);
        simularCurso(propinas, curso7A, 0.82, 0.10);
        simularCurso(rebajas, curso7A, 1.0, 0);
        simularCurso(historia, curso7A, 0.50, 0.20);
        // El estudiante demo ya completó una misión (para ver el estado «Completada» en su mundo).
        simular(demo, colores, true, true);

        log.info("Datos semilla cargados: docente@reverso.cl y estudiante@reverso.cl (código de curso 7B-{})", anio);
    }

    // ---------------------------------------------------------------- catálogo y usuarios


    private Asignatura asignatura(String codigo) {
        return asignaturas.findByCodigo(codigo).orElseThrow();
    }

    private List<Estudiante> matricular(Curso curso, String[] nombres, String prefijo, String hash) {
        List<Estudiante> lista = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            Estudiante e = usuarios.save(new Estudiante(nombres[i], prefijo + "." + (i + 1) + "@reverso.cl", hash));
            inscripciones.save(new Inscripcion(e, curso));
            lista.add(e);
        }
        return lista;
    }

    // ---------------------------------------------------------------- misiones

    /** Casos: el primero es el inicial, el último el de transferencia y el resto de prueba. */
    private Mision calculo(Docente docente, Curso curso, String titulo, TipoCalculo tipo, EstadoMision estado,
                           String contexto, String[] objetos, int[][] casos) {
        Mision m = new Mision(docente, curso);
        String verbo = tipo == TipoCalculo.DESCUENTO ? "con descuento" : "con el aumento";
        m.actualizarDatos(titulo, "Calcular el precio final " + verbo + " explicando cada paso del procedimiento.",
                "MA07 OA 04", contexto, asignatura("MA"), TipoEnsenanza.CALCULO, tipo, curso);
        List<Desafio> desafios = new ArrayList<>();
        for (int i = 0; i < casos.length; i++) {
            TipoDesafio tipoDesafio = i == 0 ? TipoDesafio.INICIAL
                    : i == casos.length - 1 ? TipoDesafio.TRANSFERENCIA : TipoDesafio.PRUEBA;
            BigDecimal precio = BigDecimal.valueOf(casos[i][0]);
            BigDecimal porcentaje = BigDecimal.valueOf(casos[i][1]);
            String objeto = objetos[i % objetos.length];
            String enunciado = Character.toUpperCase(objeto.charAt(0)) + objeto.substring(1)
                    + (objeto.startsWith("unas ") || objeto.startsWith("unos ") ? " cuestan $" : " cuesta $")
                    + String.format("%,d", casos[i][0]).replace(',', '.') + " y tiene un "
                    + (tipo == TipoCalculo.DESCUENTO ? "descuento" : "recargo") + " de " + casos[i][1]
                    + " %. ¿Cuánto paga Robi?";
            desafios.add(new Desafio(tipoDesafio, i + 1, enunciado, precio, porcentaje,
                    tipo.resultadoCorrecto(precio, porcentaje)));
        }
        m.reemplazarDesafios(desafios);
        Map<TipoPatron, String> patrones = new LinkedHashMap<>();
        for (TipoPatron p : TipoPatron.values()) {
            if (p.aplicaA(TipoEnsenanza.CALCULO)) {
                patrones.put(p, p.getPreguntaSugerida());
            }
        }
        m.sincronizarPatrones(patrones);
        m.reemplazarRecursos(List.of(new RecursoApoyo("¿Qué es un porcentaje?", TipoRecurso.TEXTO,
                "Un porcentaje es una parte de 100. El 20 % de un precio es 20 de cada 100 pesos: "
                        + "se calcula multiplicando el precio por 20 y dividiendo por 100.")));
        return guardar(m, estado);
    }

    /** Un caso de secuencia: enunciado, pasos válidos en orden y distractores. */
    private record Caso(String enunciado, List<String> pasos, List<String> distractores) { }

    private Mision secuencia(Docente docente, Curso curso, String codigoAsignatura, String titulo, EstadoMision estado,
                             String codigoOA, String objetivo, String contexto, Caso inicial, Caso prueba, Caso transferencia) {
        Mision m = new Mision(docente, curso);
        m.actualizarDatos(titulo, objetivo, codigoOA, contexto, asignatura(codigoAsignatura), TipoEnsenanza.SECUENCIA,
                null, curso);
        Caso[] casos = {inicial, prueba, transferencia};
        TipoDesafio[] tipos = {TipoDesafio.INICIAL, TipoDesafio.PRUEBA, TipoDesafio.TRANSFERENCIA};
        List<Desafio> desafios = new ArrayList<>();
        for (int i = 0; i < casos.length; i++) {
            desafios.add(new Desafio(tipos[i], i + 1, casos[i].enunciado(), tarjetas(casos[i], titulo)));
        }
        m.reemplazarDesafios(desafios);
        Map<TipoPatron, String> patrones = new LinkedHashMap<>();
        for (TipoPatron p : TipoPatron.values()) {
            if (p.aplicaA(TipoEnsenanza.SECUENCIA)) {
                patrones.put(p, p.getPreguntaSugerida());
            }
        }
        m.sincronizarPatrones(patrones);
        m.reemplazarRecursos(List.of(new RecursoApoyo("Antes de ordenar", TipoRecurso.TEXTO,
                "Lee todas las tarjetas. Pregúntate qué tiene que estar listo antes de cada paso y descarta las que no son parte del procedimiento.")));
        return guardar(m, estado);
    }

    private static List<TarjetaPaso> tarjetas(Caso caso, String semilla) {
        List<String> textos = new ArrayList<>(caso.pasos());
        textos.addAll(caso.distractores());
        List<Integer> posiciones = new ArrayList<>();
        for (int i = 0; i < textos.size(); i++) {
            posiciones.add(i);
        }
        Collections.shuffle(posiciones, new Random((semilla + caso.enunciado()).hashCode()));
        List<TarjetaPaso> lista = new ArrayList<>();
        for (int i = 0; i < textos.size(); i++) {
            lista.add(new TarjetaPaso(textos.get(i), i < caso.pasos().size() ? i + 1 : null, posiciones.get(i)));
        }
        return lista;
    }

    private Mision guardar(Mision m, EstadoMision estado) {
        switch (estado) {
            case PUBLICADA -> m.publicar();
            case ARCHIVADA -> { m.publicar(); m.archivar(); }
            default -> { }
        }
        return misiones.save(m);
    }

    // ---------------------------------------------------------------- evidencia simulada

    /**
     * Simula un curso: una fracción completa la misión, otra queda a medio camino y el resto no empieza.
     * Cerca de la mitad le enseña algo con error primero (así aparecen los patrones en el panel).
     */
    private void simularCurso(Mision mision, List<Estudiante> estudiantes, double completan, double enProgreso) {
        int total = estudiantes.size();
        int nCompletan = (int) Math.round(total * completan);
        int nProgreso = (int) Math.round(total * enProgreso);
        for (int i = 0; i < total && i < nCompletan + nProgreso; i++) {
            simular(estudiantes.get(i), mision, i < nCompletan, azar.nextDouble() < 0.4);
        }
    }

    private void simular(Estudiante estudiante, Mision mision, boolean completar, boolean inicialCorrecta) {
        Desafio inicial = mision.getDesafios().get(0);
        Desafio transferencia = mision.getDesafios().get(mision.getDesafios().size() - 1);
        Ensenanza ens;
        if (mision.getTipoEnsenanza() == TipoEnsenanza.CALCULO) {
            BigDecimal respuesta = inicialCorrecta ? inicial.getResultadoEsperado()
                    : inicial.getPrecio().subtract(inicial.getPorcentaje());
            ens = new Ensenanza(estudiante, mision, respuesta,
                    inicialCorrecta ? "Saqué el porcentaje del precio y lo apliqué." : "Le resté el número del porcentaje al precio.",
                    inicialCorrecta);
        } else {
            List<Long> correcto = inicial.ordenCorrecto();
            ens = Ensenanza.conOrden(estudiante, mision, inicialCorrecta ? correcto : invertir(correcto, 0),
                    inicialCorrecta ? "Pensé qué tenía que estar listo antes de cada paso." : "Los ordené como me acordaba.",
                    inicialCorrecta);
        }
        ensenanzas.save(ens);

        boolean conError = azar.nextDouble() < 0.55;
        boolean terminaBien = completar || azar.nextBoolean();
        List<ProbarRequest> intentos = new ArrayList<>();
        if (conError || !terminaBien) {
            intentos.add(intentoConError(mision));
        }
        if (terminaBien) {
            intentos.add(intentoCorrecto(mision));
        }
        for (ProbarRequest intento : intentos) {
            PruebaRobi r = mision.getTipoEnsenanza() == TipoEnsenanza.CALCULO
                    ? calculo.probar(mision, intento) : secuencia.probar(mision, intento);
            int numero = ens.registrarVersion(r.correcta());
            VersionEnsenanza v = new VersionEnsenanza(ens, numero, intento.justificacion(), r.correcta(),
                    r.primerResultado(), r.patron());
            r.pasos().forEach(v::agregarPaso);
            versiones.save(v);
        }

        if (completar && ens.getEstado() == EstadoEnsenanza.CORRECTA) {
            boolean transferenciaOk = azar.nextDouble() < 0.85;
            String reflexion = "Aprendí que el orden de los pasos importa: Robi hace exactamente lo que le digo.";
            if (mision.getTipoEnsenanza() == TipoEnsenanza.CALCULO) {
                ens.completar(transferenciaOk ? transferencia.getResultadoEsperado()
                        : transferencia.getPrecio(), transferenciaOk,
                        "Entendí que el porcentaje es una parte del precio y no pesos. Primero calculo cuánto es y después lo aplico.");
            } else {
                List<Long> correcto = transferencia.ordenCorrecto();
                ens.completarConOrden(transferenciaOk ? correcto : invertir(correcto, 1), transferenciaOk, reflexion);
            }
        }
    }

    private ProbarRequest intentoCorrecto(Mision m) {
        if (m.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA) {
            return ProbarRequest.conTarjetas(prueba(m).ordenCorrecto(), "Seguí el orden en que se hace de verdad.");
        }
        Operacion aplicar = m.getTipoCalculo() == TipoCalculo.DESCUENTO ? Operacion.RESTAR : Operacion.SUMAR;
        return ProbarRequest.conPasos(List.of(
                new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
                new PasoForm(Operacion.DIVIDIR, "paso:1", "100"),
                new PasoForm(aplicar, "precio", "paso:2")), "Primero saco cuánto es el porcentaje y después lo aplico.");
    }

    private ProbarRequest intentoConError(Mision m) {
        int tipo = azar.nextInt(10);
        if (m.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA) {
            Desafio d = prueba(m);
            List<Long> correcto = d.ordenCorrecto();
            List<Long> intento;
            if (tipo < 4) {
                intento = invertir(correcto, azar.nextInt(correcto.size() - 1));
            } else if (tipo < 7) {
                intento = new ArrayList<>(correcto);
                intento.remove(azar.nextInt(intento.size()));
            } else {
                intento = new ArrayList<>(correcto);
                Long distractor = d.getTarjetas().stream().filter(TarjetaPaso::esDistractor).map(TarjetaPaso::getId)
                        .findFirst().orElseThrow();
                intento.add(azar.nextInt(intento.size()), distractor);
            }
            return ProbarRequest.conTarjetas(intento, null);
        }
        Operacion aplicar = m.getTipoCalculo() == TipoCalculo.DESCUENTO ? Operacion.RESTAR : Operacion.SUMAR;
        Operacion contraria = aplicar == Operacion.RESTAR ? Operacion.SUMAR : Operacion.RESTAR;
        List<PasoForm> pasos;
        if (tipo < 4) {          // olvida dividir por 100 (el más común en el Figma)
            pasos = List.of(new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
                    new PasoForm(aplicar, "precio", "paso:1"));
        } else if (tipo < 7) {   // suma o resta el % directo
            pasos = List.of(new PasoForm(aplicar, "precio", "porcentaje"));
        } else if (tipo < 9) {   // confunde la parte con el total
            pasos = List.of(new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
                    new PasoForm(Operacion.DIVIDIR, "paso:1", "100"));
        } else {                 // operación invertida
            pasos = List.of(new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
                    new PasoForm(Operacion.DIVIDIR, "paso:1", "100"), new PasoForm(contraria, "precio", "paso:2"));
        }
        return ProbarRequest.conPasos(pasos, null);
    }

    private static Desafio prueba(Mision m) {
        return m.getDesafios().stream().filter(d -> d.getTipo() == TipoDesafio.PRUEBA).findFirst().orElseThrow();
    }

    private static List<Long> invertir(List<Long> orden, int i) {
        List<Long> copia = new ArrayList<>(orden);
        Collections.swap(copia, i, i + 1);
        return copia;
    }
}
