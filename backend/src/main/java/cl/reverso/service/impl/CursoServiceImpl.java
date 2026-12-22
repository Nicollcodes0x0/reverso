package cl.reverso.service.impl;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.curso.CursoDetalleDto;
import cl.reverso.dto.curso.CursoForm;
import cl.reverso.dto.curso.EstudianteCursoDto;
import cl.reverso.entity.AccionCambio;
import cl.reverso.entity.Curso;
import cl.reverso.entity.EstadoMision;
import cl.reverso.entity.TipoRecursoAuditado;
import cl.reverso.exception.AccesoDenegadoException;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.CursoRepository;
import cl.reverso.repository.DocenteRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.CursoService;
import cl.reverso.service.GeneradorCodigoCurso;
import cl.reverso.service.HistorialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Implementación de {@link CursoService}. */
@Service
@Transactional(readOnly = true)
public class CursoServiceImpl implements CursoService {

    private final CursoRepository cursos;
    private final DocenteRepository docentes;
    private final InscripcionRepository inscripciones;
    private final MisionRepository misiones;
    private final GeneradorCodigoCurso generadorCodigo;
    private final HistorialService historial;
    private final UsuarioActual usuarioActual;

    public CursoServiceImpl(CursoRepository cursos, DocenteRepository docentes, InscripcionRepository inscripciones,
                            MisionRepository misiones, GeneradorCodigoCurso generadorCodigo,
                            HistorialService historial, UsuarioActual usuarioActual) {
        this.cursos = cursos;
        this.docentes = docentes;
        this.inscripciones = inscripciones;
        this.misiones = misiones;
        this.generadorCodigo = generadorCodigo;
        this.historial = historial;
        this.usuarioActual = usuarioActual;
    }

    @Override
    public PaginaDto<CursoDetalleDto> listar(String texto, Pageable pageable) {
        return conConteo(cursos.buscarDelDocente(usuarioActual.id(), Textos.patron(texto), pageable));
    }

    @Override
    public PaginaDto<CursoDetalleDto> papelera(Pageable pageable) {
        return conConteo(cursos.findByDocenteIdAndEliminadoTrue(usuarioActual.id(), pageable));
    }

    /** Cuenta los estudiantes de toda la página con una sola consulta (evita N+1). */
    private PaginaDto<CursoDetalleDto> conConteo(Page<Curso> pagina) {
        List<Long> ids = pagina.getContent().stream().map(Curso::getId).toList();
        Map<Long, Long> conteo = ids.isEmpty() ? Map.of() : inscripciones.contarPorCurso(ids).stream()
                .collect(Collectors.toMap(InscripcionRepository.Conteo::getId, InscripcionRepository.Conteo::getTotal));
        return PaginaDto.de(pagina, c -> CursoDetalleDto.de(c, conteo.getOrDefault(c.getId(), 0L)));
    }

    @Override
    public CursoDetalleDto obtener(Long id) {
        return detalle(buscarPropio(id, false));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CursoDetalleDto crear(CursoForm form) {
        Long docenteId = usuarioActual.id();
        String nombre = form.nombre().trim();
        if (cursos.existsByDocenteIdAndAnioAndNombreIgnoreCaseAndEliminadoFalse(docenteId, form.anio(), nombre)) {
            throw duplicado(form.anio());
        }
        Curso curso = cursos.save(new Curso(nombre, generadorCodigo.nuevo(), form.anio(),
                docentes.getReferenceById(docenteId)));
        anotar(curso, AccionCambio.CREAR, null);
        return CursoDetalleDto.de(curso, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CursoDetalleDto actualizar(Long id, CursoForm form) {
        Curso curso = buscarPropio(id, false);
        String nombre = form.nombre().trim();
        if (cursos.existsByDocenteIdAndAnioAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(usuarioActual.id(),
                form.anio(), nombre, id)) {
            throw duplicado(form.anio());
        }
        String cambios = new Cambios().comparar("Nombre", curso.getNombre(), nombre)
                .comparar("Año", curso.getAnio(), form.anio()).texto();
        curso.actualizar(nombre, form.anio());
        if (cambios != null) {
            anotar(curso, AccionCambio.EDITAR, cambios);
        }
        cursos.flush();
        return detalle(curso);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Curso curso = buscarPropio(id, false);
        if (misiones.existsByCursoIdAndEstadoAndEliminadaFalse(id, EstadoMision.PUBLICADA)) {
            throw ReglaNegocioException.estadoInvalido("Este curso tiene misiones publicadas. "
                    + "Archívalas o elimínalas antes, para que tus estudiantes no pierdan su trabajo.");
        }
        curso.eliminar();
        anotar(curso, AccionCambio.ELIMINAR, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CursoDetalleDto restaurar(Long id) {
        Curso curso = buscarPropio(id, true);
        if (cursos.existsByDocenteIdAndAnioAndNombreIgnoreCaseAndEliminadoFalse(usuarioActual.id(),
                curso.getAnio(), curso.getNombre())) {
            throw duplicado(curso.getAnio());
        }
        curso.restaurar();
        anotar(curso, AccionCambio.RESTAURAR, null);
        return detalle(curso);
    }

    @Override
    public PaginaDto<EstudianteCursoDto> estudiantes(Long cursoId, String texto, Pageable pageable) {
        if (cursoId != null) {
            buscarPropio(cursoId, false);
        }
        return PaginaDto.de(inscripciones.buscarDelDocente(usuarioActual.id(), cursoId, Textos.patron(texto), pageable),
                i -> new EstudianteCursoDto(i.getEstudiante().getId(), i.getEstudiante().getNombre(),
                        i.getCurso().getNombre(), i.getFechaIngreso()));
    }

    private CursoDetalleDto detalle(Curso curso) {
        return CursoDetalleDto.de(curso, inscripciones.countByCursoId(curso.getId()));
    }

    private Curso buscarPropio(Long id, boolean eliminado) {
        Curso curso = cursos.findById(id).orElseThrow(CursoServiceImpl::noExiste);
        if (!curso.perteneceA(usuarioActual.id())) {
            throw new AccesoDenegadoException("Este curso pertenece a otro docente.");
        }
        if (curso.isEliminado() != eliminado) {
            throw noExiste();
        }
        return curso;
    }

    private static RecursoNoEncontradoException noExiste() {
        return new RecursoNoEncontradoException("El curso no existe o fue eliminado.");
    }

    private static ReglaNegocioException duplicado(int anio) {
        return ReglaNegocioException.duplicado("nombre", "Ya tienes un curso con este nombre en " + anio + ".");
    }

    private void anotar(Curso curso, AccionCambio accion, String detalle) {
        historial.registrar(curso.getDocente().getId(), TipoRecursoAuditado.CURSO, curso.getId(), curso.getNombre(),
                accion, detalle);
    }
}
