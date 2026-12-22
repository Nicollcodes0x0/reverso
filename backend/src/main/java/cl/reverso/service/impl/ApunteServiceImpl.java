package cl.reverso.service.impl;

import cl.reverso.dto.apunte.ApunteDocenteForm;
import cl.reverso.dto.apunte.ApunteDto;
import cl.reverso.dto.apunte.ApunteForm;
import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.entity.AccionCambio;
import cl.reverso.entity.Apunte;
import cl.reverso.entity.Asignatura;
import cl.reverso.entity.Estudiante;
import cl.reverso.entity.Rol;
import cl.reverso.entity.TipoApunte;
import cl.reverso.entity.TipoRecursoAuditado;
import cl.reverso.exception.AccesoDenegadoException;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.ApunteRepository;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.ApunteService;
import cl.reverso.service.HistorialService;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de {@link ApunteService}. */
@Service
@Transactional(readOnly = true)
public class ApunteServiceImpl implements ApunteService {

    private final ApunteRepository apuntes;
    private final EstudianteRepository estudiantes;
    private final AsignaturaRepository asignaturas;
    private final InscripcionRepository inscripciones;
    private final HistorialService historial;
    private final UsuarioActual usuarioActual;

    public ApunteServiceImpl(ApunteRepository apuntes, EstudianteRepository estudiantes,
                             AsignaturaRepository asignaturas, InscripcionRepository inscripciones,
                             HistorialService historial, UsuarioActual usuarioActual) {
        this.apuntes = apuntes;
        this.estudiantes = estudiantes;
        this.asignaturas = asignaturas;
        this.inscripciones = inscripciones;
        this.historial = historial;
        this.usuarioActual = usuarioActual;
    }

    @Override
    public PaginaDto<ApunteDto> misApuntes(String texto, TipoApunte tipo, Pageable pageable) {
        return PaginaDto.de(apuntes.buscarDelEstudiante(usuarioActual.id(), Textos.patron(texto), tipo, pageable),
                ApunteDto::de);
    }

    @Override
    public ApunteDto obtener(Long id) {
        return ApunteDto.de(buscarConPermiso(id, false));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApunteDto crearPropio(ApunteForm form) {
        Estudiante yo = estudiantes.findById(usuarioActual.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No encontramos tu perfil de estudiante."));
        return crear(yo, form, "");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApunteDto crearParaEstudiante(ApunteDocenteForm form) {
        if (!inscripciones.esEstudianteDelDocente(form.estudianteId(), usuarioActual.id())) {
            throw new ReglaNegocioException("estudianteId", "Elige un estudiante de tus cursos.");
        }
        Estudiante estudiante = estudiantes.findById(form.estudianteId())
                .orElseThrow(() -> new ReglaNegocioException("estudianteId", "Elige un estudiante de tus cursos."));
        return crear(estudiante, form.apunte(), "apunte.");
    }

    private ApunteDto crear(Estudiante estudiante, ApunteForm form, String prefijoCampo) {
        if (apuntes.existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalse(estudiante.getId(), form.titulo().trim())) {
            throw duplicado(prefijoCampo);
        }
        Apunte apunte = new Apunte(estudiante);
        apunte.actualizar(form.titulo(), form.contenido(), form.tipo(), asignatura(form, prefijoCampo));
        apuntes.save(apunte);
        anotar(apunte, AccionCambio.CREAR, "Cuaderno de " + estudiante.getNombre());
        return ApunteDto.de(apunte);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApunteDto actualizar(Long id, ApunteForm form) {
        Apunte apunte = buscarConPermiso(id, false);
        if (form.version() != null && !form.version().equals(apunte.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Apunte.class, id);
        }
        if (apuntes.existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalseAndIdNot(
                apunte.getEstudiante().getId(), form.titulo().trim(), id)) {
            throw duplicado("");
        }
        Asignatura asignatura = asignatura(form, "");
        String cambios = new Cambios()
                .comparar("Título", apunte.getTitulo(), form.titulo().trim())
                .comparar("Contenido", apunte.getContenido(), form.contenido().trim())
                .comparar("Tipo", apunte.getTipo(), form.tipo())
                .comparar("Asignatura", apunte.getAsignatura().getNombre(), asignatura.getNombre()).texto();
        apunte.actualizar(form.titulo(), form.contenido(), form.tipo(), asignatura);
        if (cambios != null) {
            anotar(apunte, AccionCambio.EDITAR, cambios);
        }
        apuntes.flush(); // fuerza el control de @Version dentro de la transacción
        return ApunteDto.de(apunte);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Apunte apunte = buscarConPermiso(id, false);
        apunte.eliminar();
        anotar(apunte, AccionCambio.ELIMINAR, null);
    }

    @Override
    public PaginaDto<ApunteDto> deMisCursos(Long cursoId, String texto, Pageable pageable) {
        return PaginaDto.de(apuntes.buscarDelDocente(usuarioActual.id(), cursoId, Textos.patron(texto), false, pageable),
                ApunteDto::de);
    }

    @Override
    public PaginaDto<ApunteDto> papelera(Pageable pageable) {
        return PaginaDto.de(apuntes.buscarDelDocente(usuarioActual.id(), null, "%", true, pageable), ApunteDto::de);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApunteDto restaurar(Long id) {
        Apunte apunte = buscarConPermiso(id, true);
        if (apuntes.existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalse(apunte.getEstudiante().getId(),
                apunte.getTitulo())) {
            throw duplicado("");
        }
        apunte.restaurar();
        anotar(apunte, AccionCambio.RESTAURAR, null);
        return ApunteDto.de(apunte);
    }

    /**
     * Verificación de dueño: un estudiante solo toca lo suyo y un docente solo lo de sus estudiantes.
     * Cambiar el id en la URL termina aquí en un 403.
     */
    private Apunte buscarConPermiso(Long id, boolean eliminado) {
        Apunte apunte = apuntes.findWithDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El apunte no existe o fue eliminado."));
        Long usuarioId = usuarioActual.id();
        Long estudianteId = apunte.getEstudiante().getId();
        boolean permitido = usuarioActual.rol() == Rol.DOCENTE
                ? inscripciones.esEstudianteDelDocente(estudianteId, usuarioId)
                : apunte.perteneceA(usuarioId);
        if (!permitido) {
            throw new AccesoDenegadoException("Este apunte pertenece a otra persona.");
        }
        if (apunte.isEliminado() != eliminado) {
            throw new RecursoNoEncontradoException("El apunte no existe o fue eliminado.");
        }
        return apunte;
    }

    private Asignatura asignatura(ApunteForm form, String prefijoCampo) {
        return asignaturas.findById(form.asignaturaId()).orElseThrow(() ->
                new ReglaNegocioException(prefijoCampo + "asignaturaId", "Elige una asignatura de la lista."));
    }

    private static ReglaNegocioException duplicado(String prefijoCampo) {
        return ReglaNegocioException.duplicado(prefijoCampo + "titulo", "Ya hay un apunte con este título en el cuaderno.");
    }

    /** El cambio queda en el historial de cada docente que tiene a este estudiante. */
    private void anotar(Apunte apunte, AccionCambio accion, String detalle) {
        List<Long> docentes = inscripciones.docentesDelEstudiante(apunte.getEstudiante().getId());
        docentes.forEach(docenteId -> historial.registrar(docenteId, TipoRecursoAuditado.APUNTE, apunte.getId(),
                apunte.getTitulo(), accion, detalle));
    }
}
