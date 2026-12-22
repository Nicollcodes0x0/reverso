package cl.reverso.service.impl;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.mision.DesafioForm;
import cl.reverso.dto.mision.MisionDetalleDto;
import cl.reverso.dto.mision.MisionForm;
import cl.reverso.dto.mision.MisionResumenDto;
import cl.reverso.dto.mision.PatronForm;
import cl.reverso.dto.mision.ResumenMisionDto;
import cl.reverso.dto.mision.TarjetaForm;
import cl.reverso.entity.*;
import cl.reverso.exception.AccesoDenegadoException;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.CursoRepository;
import cl.reverso.repository.DocenteRepository;
import cl.reverso.repository.EnsenanzaRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.VersionEnsenanzaRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.HistorialService;
import cl.reverso.service.MisionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Reglas de negocio de las misiones. Aquí (y no en el controlador ni en el
 * frontend) se decide qué es una misión válida y qué cambios de estado se permiten.
 */
@Service
@Transactional(readOnly = true)
public class MisionServiceImpl implements MisionService {

    static final int MAX_CASOS_PRUEBA = 3;
    static final int MIN_TARJETAS = 3;
    static final int MAX_TARJETAS = 8;
    static final int MAX_DISTRACTORES = 3;

    private final MisionRepository misiones;
    private final AsignaturaRepository asignaturas;
    private final CursoRepository cursos;
    private final DocenteRepository docentes;
    private final EnsenanzaRepository ensenanzas;
    private final VersionEnsenanzaRepository versiones;
    private final InscripcionRepository inscripciones;
    private final HistorialService historial;
    private final UsuarioActual usuarioActual;

    public MisionServiceImpl(MisionRepository misiones, AsignaturaRepository asignaturas, CursoRepository cursos,
                             DocenteRepository docentes, EnsenanzaRepository ensenanzas,
                             VersionEnsenanzaRepository versiones, InscripcionRepository inscripciones,
                             HistorialService historial, UsuarioActual usuarioActual) {
        this.misiones = misiones;
        this.asignaturas = asignaturas;
        this.cursos = cursos;
        this.docentes = docentes;
        this.ensenanzas = ensenanzas;
        this.versiones = versiones;
        this.inscripciones = inscripciones;
        this.historial = historial;
        this.usuarioActual = usuarioActual;
    }

    // ---------------------------------------------------------------- consultas

    @Override
    public PaginaDto<MisionResumenDto> listar(String texto, EstadoMision estado, Pageable pageable) {
        String patron = texto == null || texto.isBlank() ? "%" : "%" + texto.trim().toLowerCase() + "%";
        Page<Mision> pagina = misiones.buscarDelDocente(usuarioActual.id(), patron, estado, pageable);
        // Dos consultas agrupadas para toda la página: estudiantes por curso y completadas por misión.
        Set<Long> cursoIds = pagina.stream().map(m -> m.getCurso().getId()).collect(Collectors.toSet());
        Set<Long> misionIds = pagina.stream().map(Mision::getId).collect(Collectors.toSet());
        Map<Long, Long> porCurso = cursoIds.isEmpty() ? Map.of() : inscripciones.contarPorCurso(cursoIds).stream()
                .collect(Collectors.toMap(InscripcionRepository.Conteo::getId, InscripcionRepository.Conteo::getTotal));
        Map<Long, Long> completadas = misionIds.isEmpty() ? Map.of() : ensenanzas.completadasPorMision(misionIds).stream()
                .collect(Collectors.toMap(InscripcionRepository.Conteo::getId, InscripcionRepository.Conteo::getTotal));
        return PaginaDto.de(pagina, m -> MisionMapper.resumen(m,
                porCurso.getOrDefault(m.getCurso().getId(), 0L), completadas.getOrDefault(m.getId(), 0L)));
    }

    @Override
    public MisionDetalleDto obtener(Long id) {
        Mision mision = buscarPropia(id);
        return detalle(mision, ensenanzas.existsByMisionId(id));
    }

    @Override
    public PaginaDto<MisionResumenDto> papelera(Pageable pageable) {
        return PaginaDto.de(misiones.findByDocenteIdAndEliminadaTrue(usuarioActual.id(), pageable),
                MisionMapper::resumen);
    }

    // ---------------------------------------------------------------- escritura

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto crear(MisionForm form) {
        Long docenteId = usuarioActual.id();
        Curso curso = validar(form, docenteId, null);
        Mision mision = new Mision(docentes.getReferenceById(docenteId), curso);
        aplicarFormulario(mision, form, curso, false);
        mision = misiones.save(mision);
        anotar(mision, AccionCambio.CREAR, null);
        return detalle(mision, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto actualizar(Long id, MisionForm form) {
        Mision mision = buscarPropia(id);
        if (form.version() != null && !form.version().equals(mision.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Mision.class, id);
        }
        Curso curso = validar(form, mision.getDocente().getId(), id);
        boolean tieneEnsenanzas = ensenanzas.existsByMisionId(id);
        if (tieneEnsenanzas && cambianLosCasos(mision, form)) {
            throw ReglaNegocioException.duplicado("desafios",
                    "Hay estudiantes trabajando en esta misión: puedes cambiar los textos, pero no los números, "
                            + "el orden de las tarjetas ni el tipo de misión. Si necesitas otros casos, crea una misión nueva.");
        }
        String cambios = cambiosDe(mision, form, curso);
        aplicarFormulario(mision, form, curso, tieneEnsenanzas);
        anotar(mision, AccionCambio.EDITAR, cambios);
        misiones.flush(); // fuerza el control de @Version dentro de la transacción
        return detalle(mision, tieneEnsenanzas);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Mision mision = buscarPropia(id);
        mision.eliminar();
        anotar(mision, AccionCambio.ELIMINAR, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto restaurar(Long id) {
        Mision mision = misiones.findByIdAndEliminadaTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La misión no está en la papelera."));
        verificarDueno(mision);
        if (misiones.existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalse(mision.getDocente().getId(),
                mision.getTitulo())) {
            throw ReglaNegocioException.duplicado("titulo",
                    "Ya tienes otra misión activa llamada «" + mision.getTitulo() + "». Cámbiale el título antes de restaurar.");
        }
        if (mision.getCurso().isEliminado()) {
            throw ReglaNegocioException.estadoInvalido("El curso de esta misión está en la papelera. Restaura primero el curso.");
        }
        mision.restaurar();
        anotar(mision, AccionCambio.RESTAURAR, null);
        return obtener(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto publicar(Long id) {
        Mision mision = buscarPropia(id);
        if (mision.getEstado() == EstadoMision.PUBLICADA) {
            throw ReglaNegocioException.estadoInvalido("La misión ya está publicada.");
        }
        if (mision.getPatrones().isEmpty()) {
            throw ReglaNegocioException.estadoInvalido(
                    "Agrega al menos un patrón de error con su pregunta guía antes de publicar: "
                            + "es lo que ayuda al estudiante cuando Robi se equivoca.");
        }
        if (mision.getCurso().isEliminado()) {
            throw ReglaNegocioException.estadoInvalido("El curso de esta misión está en la papelera. Edita la misión y elige otro.");
        }
        mision.publicar();
        anotar(mision, AccionCambio.PUBLICAR, "Visible para " + mision.getCurso().getNombre());
        return detalle(mision, ensenanzas.existsByMisionId(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto archivar(Long id) {
        Mision mision = buscarPropia(id);
        if (mision.getEstado() != EstadoMision.PUBLICADA) {
            throw ReglaNegocioException.estadoInvalido("Solo se puede archivar una misión publicada.");
        }
        mision.archivar();
        anotar(mision, AccionCambio.ARCHIVAR, null);
        return detalle(mision, ensenanzas.existsByMisionId(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionDetalleDto volverABorrador(Long id) {
        Mision mision = buscarPropia(id);
        if (mision.getEstado() == EstadoMision.BORRADOR) {
            throw ReglaNegocioException.estadoInvalido("La misión ya está en borrador.");
        }
        if (ensenanzas.existsByMisionId(id)) {
            throw ReglaNegocioException.estadoInvalido(
                    "No puedes volver a borrador una misión que tus estudiantes ya empezaron. Puedes archivarla.");
        }
        mision.volverABorrador();
        anotar(mision, AccionCambio.VOLVER_A_BORRADOR, null);
        return detalle(mision, false);
    }

    // ---------------------------------------------------------------- indicadores

    @Override
    public ResumenMisionDto resumen(Long id) {
        Mision mision = buscarPropia(id);
        List<Ensenanza> lista = ensenanzas.findByMisionConEstudiante(id);
        long estudiantesCurso = inscripciones.countByCursoId(mision.getCurso().getId());
        long iniciaron = lista.size();
        long correctas = lista.stream().filter(e -> e.getEstado() != EstadoEnsenanza.EN_PROGRESO).count();
        long completaron = lista.stream().filter(e -> e.getEstado() == EstadoEnsenanza.COMPLETADA).count();
        long inicialesOk = lista.stream().filter(Ensenanza::isInicialCorrecta).count();
        long transferenciasOk = lista.stream().filter(e -> Boolean.TRUE.equals(e.getTransferenciaCorrecta())).count();

        double aciertoInicial = porcentaje(inicialesOk, iniciaron);
        double aciertoTransferencia = porcentaje(transferenciasOk, completaron);
        double promedioVersiones = iniciaron == 0 ? 0
                : redondear1(lista.stream().mapToInt(Ensenanza::getTotalVersiones).average().orElse(0));

        Map<Long, TipoPatron> ultimoPatron = versiones.ultimoPatronPorEnsenanza(id).stream()
                .collect(Collectors.toMap(VersionEnsenanzaRepository.UltimoPatron::getEnsenanzaId,
                        VersionEnsenanzaRepository.UltimoPatron::getPatron, (a, b) -> a));

        List<ResumenMisionDto.PatronFrecuente> patrones = versiones.contarPatronesPorMision(id).stream()
                .map(c -> new ResumenMisionDto.PatronFrecuente(c.getPatron(), c.getPatron().getDescripcion(),
                        c.getEstudiantes()))
                .toList();

        List<ResumenMisionDto.EvidenciaEstudiante> evidencia = lista.stream()
                .map(e -> new ResumenMisionDto.EvidenciaEstudiante(e.getEstudiante().getNombre(), e.getEstado(),
                        e.getTotalVersiones(), e.isInicialCorrecta(), e.getTransferenciaCorrecta(),
                        ultimoPatron.get(e.getId()), e.getExplicacionInicial(), e.getReflexion()))
                .toList();

        return new ResumenMisionDto(id, mision.getTitulo(), estudiantesCurso, iniciaron, correctas, completaron,
                porcentaje(completaron, estudiantesCurso), aciertoInicial, aciertoTransferencia,
                completaron == 0 ? 0 : redondear1(aciertoTransferencia - aciertoInicial),
                promedioVersiones, patrones, evidencia);
    }

    static double porcentaje(long parte, long total) {
        return total == 0 ? 0 : redondear1(parte * 100.0 / total);
    }

    private static double redondear1(double valor) {
        return Math.round(valor * 10) / 10.0;
    }

    private MisionDetalleDto detalle(Mision mision, boolean tieneEnsenanzas) {
        return MisionMapper.detalle(mision, tieneEnsenanzas, inscripciones.countByCursoId(mision.getCurso().getId()));
    }

    private void anotar(Mision mision, AccionCambio accion, String detalle) {
        historial.registrar(mision.getDocente().getId(), TipoRecursoAuditado.MISION, mision.getId(),
                mision.getTitulo(), accion, detalle);
    }

    /** Resumen «antes → después» de los datos generales; los casos solo se mencionan. */
    private String cambiosDe(Mision m, MisionForm form, Curso curso) {
        String generales = new Cambios()
                .comparar("Título", m.getTitulo(), form.titulo().trim())
                .comparar("Objetivo", m.getObjetivo(), form.objetivo().trim())
                .comparar("Código OA", m.getCodigoOA(), form.codigoOA().trim().toUpperCase())
                .comparar("Contexto", m.getContexto(), form.contexto().trim())
                .comparar("Curso", m.getCurso().getNombre(), curso.getNombre())
                .comparar("Cómo enseña", m.getTipoEnsenanza().getDescripcion(), form.tipoEnsenanza().getDescripcion())
                .texto();
        return generales != null ? generales : "Se guardaron los casos, patrones o pistas (datos generales iguales).";
    }

    // ---------------------------------------------------------------- reglas

    private Mision buscarPropia(Long id) {
        Mision mision = misiones.findWithDetalleByIdAndEliminadaFalse(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La misión no existe o fue eliminada."));
        verificarDueno(mision);
        return mision;
    }

    /** La verificación de dueño se hace aquí, no solo ocultando botones en el frontend. */
    private void verificarDueno(Mision mision) {
        if (!mision.perteneceA(usuarioActual.id())) {
            throw new AccesoDenegadoException("Esta misión pertenece a otro docente.");
        }
    }

    /**
     * Reglas que Bean Validation no puede revisar porque cruzan datos.
     *
     * @return el curso validado (pertenece al docente)
     */
    Curso validar(MisionForm form, Long docenteId, Long idActual) {
        Curso curso = cursos.findByIdAndDocenteIdAndEliminadoFalse(form.cursoId(), docenteId)
                .orElseThrow(() -> new ReglaNegocioException("cursoId", "Elige uno de tus cursos."));

        String titulo = form.titulo().trim();
        boolean duplicado = idActual == null
                ? misiones.existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalse(docenteId, titulo)
                : misiones.existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalseAndIdNot(docenteId, titulo, idActual);
        if (duplicado) {
            throw ReglaNegocioException.duplicado("titulo", "Ya tienes una misión con este título.");
        }

        if (!asignaturas.existsById(form.asignaturaId())) {
            throw new ReglaNegocioException("asignaturaId", "Elige una asignatura de la lista.");
        }
        validarCantidadDeCasos(form.desafios());
        if (form.tipoEnsenanza() == TipoEnsenanza.CALCULO) {
            if (form.tipoCalculo() == null) {
                throw new ReglaNegocioException("tipoCalculo", "Elige si la misión es de descuento o de aumento.");
            }
            validarCoherenciaDeCasos(form);
        } else {
            validarTarjetas(form);
        }
        validarPatrones(form);
        return curso;
    }

    /**
     * Misiones de secuencia: cada caso necesita entre 3 y 8 tarjetas válidas (en orden)
     * y hasta 3 distractores, sin textos repetidos.
     */
    private void validarTarjetas(MisionForm form) {
        if (form.desafios().stream().filter(d -> d.tipo() == TipoDesafio.PRUEBA).count() != 1) {
            throw new ReglaNegocioException("desafios",
                    "Una misión de secuencia necesita exactamente 1 caso de prueba (el que Robi sigue en el taller).");
        }
        for (int i = 0; i < form.desafios().size(); i++) {
            List<TarjetaForm> tarjetas = form.desafios().get(i).tarjetasOVacio();
            long validas = tarjetas.stream().filter(t -> !t.distractor()).count();
            long distractores = tarjetas.size() - validas;
            if (validas < MIN_TARJETAS || validas > MAX_TARJETAS) {
                throw new ReglaNegocioException("desafios[" + i + "].tarjetas",
                        "Cada caso necesita entre " + MIN_TARJETAS + " y " + MAX_TARJETAS + " pasos válidos.");
            }
            if (distractores > MAX_DISTRACTORES) {
                throw new ReglaNegocioException("desafios[" + i + "].tarjetas",
                        "Usa como máximo " + MAX_DISTRACTORES + " pasos distractores por caso.");
            }
            Set<String> textos = new HashSet<>();
            for (int j = 0; j < tarjetas.size(); j++) {
                if (!textos.add(tarjetas.get(j).texto().trim().toLowerCase())) {
                    throw new ReglaNegocioException("desafios[" + i + "].tarjetas[" + j + "].texto",
                            "Esta tarjeta repite el texto de otra del mismo caso.");
                }
            }
        }
    }

    private void validarCantidadDeCasos(List<DesafioForm> desafios) {
        Map<TipoDesafio, Long> porTipo = desafios.stream()
                .collect(Collectors.groupingBy(DesafioForm::tipo, Collectors.counting()));
        long iniciales = porTipo.getOrDefault(TipoDesafio.INICIAL, 0L);
        long pruebas = porTipo.getOrDefault(TipoDesafio.PRUEBA, 0L);
        long transferencias = porTipo.getOrDefault(TipoDesafio.TRANSFERENCIA, 0L);
        if (iniciales != 1 || transferencias != 1 || pruebas < 1 || pruebas > MAX_CASOS_PRUEBA) {
            throw new ReglaNegocioException("desafios",
                    "La misión necesita 1 caso inicial, entre 1 y " + MAX_CASOS_PRUEBA
                            + " casos de prueba y 1 caso de transferencia.");
        }
    }

    private void validarCoherenciaDeCasos(MisionForm form) {
        Set<String> combinaciones = new HashSet<>();
        for (int i = 0; i < form.desafios().size(); i++) {
            DesafioForm d = form.desafios().get(i);
            if (d.precio() == null) {
                throw new ReglaNegocioException("desafios[" + i + "].precio", "Escribe el precio del caso.");
            }
            if (d.porcentaje() == null) {
                throw new ReglaNegocioException("desafios[" + i + "].porcentaje", "Escribe el porcentaje del caso.");
            }
            if (form.tipoCalculo() == TipoCalculo.DESCUENTO && d.porcentaje().compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new ReglaNegocioException("desafios[" + i + "].porcentaje",
                        "Un descuento no puede ser mayor que 100 %.");
            }
            String clave = d.precio().stripTrailingZeros().toPlainString() + "|"
                    + d.porcentaje().stripTrailingZeros().toPlainString();
            if (!combinaciones.add(clave)) {
                throw new ReglaNegocioException("desafios[" + i + "].precio",
                        "Este caso repite el precio y el porcentaje de otro. Usa datos distintos para "
                                + "comprobar que se entendió el procedimiento.");
            }
            if (d.tipo() == TipoDesafio.PRUEBA) {
                validarQueLosErroresSeDistingan(form, d, i);
            }
        }
    }

    /**
     * Si con estos números un error típico da el mismo resultado que la respuesta
     * correcta, Robi «acertaría» con un procedimiento malo. Se rechaza el caso.
     */
    private void validarQueLosErroresSeDistingan(MisionForm form, DesafioForm d, int indice) {
        BigDecimal correcto = form.tipoCalculo().resultadoCorrecto(d.precio(), d.porcentaje());
        for (PatronForm patron : form.patronesOVacio()) {
            if (patron.tipo().aplicaA(TipoEnsenanza.CALCULO) && patron.tipo().resultadoErroneo(form.tipoCalculo(), d.precio(), d.porcentaje()).compareTo(correcto) == 0) {
                throw new ReglaNegocioException("desafios[" + indice + "].precio",
                        "Con estos números el error «" + patron.tipo().getDescripcion().toLowerCase()
                                + "» da el mismo resultado que la respuesta correcta. Cambia el precio o el porcentaje.");
            }
        }
    }

    private void validarPatrones(MisionForm form) {
        Set<TipoPatron> vistos = EnumSet.noneOf(TipoPatron.class);
        List<PatronForm> patrones = form.patronesOVacio();
        for (int i = 0; i < patrones.size(); i++) {
            if (!vistos.add(patrones.get(i).tipo())) {
                throw new ReglaNegocioException("patrones[" + i + "].tipo", "Este patrón de error ya está agregado.");
            }
            if (!patrones.get(i).tipo().aplicaA(form.tipoEnsenanza())) {
                throw new ReglaNegocioException("patrones[" + i + "].tipo",
                        "Este patrón de error no corresponde a una misión de tipo «"
                                + form.tipoEnsenanza().getDescripcion().toLowerCase() + "».");
            }
        }
    }

    private boolean cambianLosCasos(Mision mision, MisionForm form) {
        if (mision.getTipoEnsenanza() != form.tipoEnsenanza() || mision.getTipoCalculo() != form.tipoCalculo()
                || mision.getDesafios().size() != form.desafios().size()) {
            return true;
        }
        List<DesafioForm> ordenados = ordenarPorTipo(form.desafios());
        for (int i = 0; i < ordenados.size(); i++) {
            Desafio actual = mision.getDesafios().get(i);
            DesafioForm nuevo = ordenados.get(i);
            if (actual.getTipo() != nuevo.tipo()) {
                return true;
            }
            if (form.tipoEnsenanza() == TipoEnsenanza.CALCULO) {
                if (actual.getPrecio().compareTo(nuevo.precio()) != 0
                        || actual.getPorcentaje().compareTo(nuevo.porcentaje()) != 0) {
                    return true;
                }
            } else if (!estructuraDeTarjetas(actual).equals(nuevo.tarjetasOVacio().stream()
                    .map(TarjetaForm::distractor).toList())) {
                return true;
            }
        }
        return false;
    }

    /** Qué tarjetas son distractores, en el orden en que se crearon (sirve para comparar estructuras). */
    private static List<Boolean> estructuraDeTarjetas(Desafio d) {
        return d.getTarjetas().stream()
                .sorted(Comparator.comparing(TarjetaPaso::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(TarjetaPaso::esDistractor).toList();
    }

    private void aplicarFormulario(Mision mision, MisionForm form, Curso curso, boolean soloTextos) {
        mision.actualizarDatos(form.titulo(), form.objetivo(), form.codigoOA(), form.contexto(),
                asignaturas.getReferenceById(form.asignaturaId()), form.tipoEnsenanza(), form.tipoCalculo(), curso);
        List<DesafioForm> ordenados = ordenarPorTipo(form.desafios());
        if (soloTextos) {
            // Hay estudiantes trabajando: se corrigen textos en el lugar para no cambiar los ids de las tarjetas.
            for (int i = 0; i < ordenados.size(); i++) {
                mision.getDesafios().get(i).cambiarTextos(ordenados.get(i).enunciado(),
                        ordenados.get(i).tarjetasOVacio().stream().map(TarjetaForm::texto).toList());
            }
        } else {
            List<Desafio> desafios = new ArrayList<>();
            for (int i = 0; i < ordenados.size(); i++) {
                DesafioForm d = ordenados.get(i);
                desafios.add(form.tipoEnsenanza() == TipoEnsenanza.CALCULO
                        ? new Desafio(d.tipo(), i + 1, d.enunciado(), d.precio(), d.porcentaje(),
                        form.tipoCalculo().resultadoCorrecto(d.precio(), d.porcentaje()))
                        : new Desafio(d.tipo(), i + 1, d.enunciado(), tarjetas(d, form.titulo())));
            }
            mision.reemplazarDesafios(desafios);
        }
        Map<TipoPatron, String> patrones = new LinkedHashMap<>();
        form.patronesOVacio().forEach(p -> patrones.put(p.tipo(), p.preguntaGuia()));
        mision.sincronizarPatrones(patrones);
        mision.reemplazarRecursos(form.recursosOVacio().stream()
                .map(r -> new RecursoApoyo(r.titulo(), r.tipo(), r.contenido())).toList());
    }

    /**
     * Crea las tarjetas: las válidas reciben su orden correcto según el orden del formulario y todas
     * reciben una posición barajada (semilla fija por caso), para que el estudiante no vea la solución.
     */
    static List<TarjetaPaso> tarjetas(DesafioForm d, String semilla) {
        List<TarjetaForm> forms = d.tarjetasOVacio();
        List<Integer> posiciones = new ArrayList<>();
        for (int i = 0; i < forms.size(); i++) {
            posiciones.add(i);
        }
        Random azar = new Random((semilla + "|" + d.enunciado()).hashCode());
        do {
            Collections.shuffle(posiciones, azar);
        } while (forms.size() > 2 && estaOrdenada(posiciones));
        List<TarjetaPaso> tarjetas = new ArrayList<>();
        int orden = 1;
        for (int i = 0; i < forms.size(); i++) {
            TarjetaForm t = forms.get(i);
            tarjetas.add(new TarjetaPaso(t.texto(), t.distractor() ? null : orden++, posiciones.get(i)));
        }
        return tarjetas;
    }

    private static boolean estaOrdenada(List<Integer> posiciones) {
        for (int i = 0; i < posiciones.size(); i++) {
            if (posiciones.get(i) != i) {
                return false;
            }
        }
        return true;
    }

    /** Orden pedagógico: inicial, pruebas (en el orden enviado) y transferencia. */
    private static List<DesafioForm> ordenarPorTipo(List<DesafioForm> desafios) {
        return desafios.stream().sorted(Comparator.comparing(DesafioForm::tipo, Comparator.comparingInt(Enum::ordinal)))
                .toList();
    }
}
