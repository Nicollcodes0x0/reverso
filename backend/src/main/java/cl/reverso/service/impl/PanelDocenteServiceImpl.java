package cl.reverso.service.impl;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.dto.mision.CursoDto;
import cl.reverso.dto.mision.PanelDocenteDto;
import cl.reverso.dto.mision.PatronCatalogoDto;
import cl.reverso.dto.mision.ResumenMisionDto;
import cl.reverso.entity.Docente;
import cl.reverso.entity.EstadoMision;
import cl.reverso.entity.TipoPatron;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.CursoRepository;
import cl.reverso.repository.DocenteRepository;
import cl.reverso.repository.EnsenanzaRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.VersionEnsenanzaRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.PanelDocenteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Implementación de {@link PanelDocenteService}: solo consultas agregadas, sin cargar listas completas. */
@Service
@Transactional(readOnly = true)
public class PanelDocenteServiceImpl implements PanelDocenteService {

    private final DocenteRepository docentes;
    private final CursoRepository cursos;
    private final MisionRepository misiones;
    private final EnsenanzaRepository ensenanzas;
    private final VersionEnsenanzaRepository versiones;
    private final AsignaturaRepository asignaturas;
    private final UsuarioActual usuarioActual;

    public PanelDocenteServiceImpl(DocenteRepository docentes, CursoRepository cursos, MisionRepository misiones,
                                   EnsenanzaRepository ensenanzas, VersionEnsenanzaRepository versiones,
                                   AsignaturaRepository asignaturas, UsuarioActual usuarioActual) {
        this.asignaturas = asignaturas;
        this.docentes = docentes;
        this.cursos = cursos;
        this.misiones = misiones;
        this.ensenanzas = ensenanzas;
        this.versiones = versiones;
        this.usuarioActual = usuarioActual;
    }

    @Override
    public PanelDocenteDto panel() {
        Long docenteId = usuarioActual.id();
        Map<EstadoMision, Long> porEstado = new EnumMap<>(EstadoMision.class);
        for (EstadoMision estado : EstadoMision.values()) {
            porEstado.put(estado, 0L);
        }
        misiones.contarPorEstado(docenteId).forEach(c -> porEstado.put(c.getEstado(), c.getTotal()));

        EnsenanzaRepository.Indicadores ind = ensenanzas.indicadoresDelDocente(docenteId);
        long total = valor(ind.getTotal());
        long completadas = valor(ind.getCompletadas());
        double aciertoInicial = MisionServiceImpl.porcentaje(valor(ind.getInicialesCorrectas()), total);
        double aciertoTransferencia = MisionServiceImpl.porcentaje(valor(ind.getTransferenciasCorrectas()), completadas);

        List<CursoDto> misCursos = cursos();
        long estudiantes = misCursos.stream().mapToLong(CursoDto::estudiantes).sum();
        double avancePromedio = Math.min(100, MisionServiceImpl.porcentaje(
                misiones.contarCompletadasPublicadas(docenteId), misiones.contarCuposPublicados(docenteId)));
        List<ResumenMisionDto.PatronFrecuente> patrones = versiones.contarPatronesPorDocente(docenteId).stream()
                .map(c -> new ResumenMisionDto.PatronFrecuente(c.getPatron(), c.getPatron().getDescripcion(),
                        c.getEstudiantes()))
                .toList();

        String nombre = docentes.findById(docenteId).map(Docente::getNombre).orElse("");
        return new PanelDocenteDto(nombre, misCursos, porEstado, estudiantes, avancePromedio,
                versiones.contarExplicacionesDelDocente(docenteId), patrones,
                ensenanzas.estudiantesSinErrores(docenteId), total, completadas, aciertoInicial,
                aciertoTransferencia,
                completadas == 0 ? 0 : Math.round((aciertoTransferencia - aciertoInicial) * 10) / 10.0);
    }

    @Override
    public List<CursoDto> cursos() {
        return cursos.resumenPorDocente(usuarioActual.id()).stream()
                .map(c -> new CursoDto(c.getId(), c.getNombre(), c.getCodigo(), c.getAnio(), c.getEstudiantes()))
                .toList();
    }

    @Override
    public List<PatronCatalogoDto> catalogoPatrones() {
        return Arrays.stream(TipoPatron.values())
                .map(t -> new PatronCatalogoDto(t, t.getTipoEnsenanza(), t.getDescripcion(), t.getPreguntaSugerida()))
                .toList();
    }

    @Override
    public List<AsignaturaDto> asignaturas() {
        return asignaturas.findAllByOrderByNombreAsc().stream().map(AsignaturaDto::de).toList();
    }

    private static long valor(Long numero) {
        return numero == null ? 0 : numero;
    }
}
