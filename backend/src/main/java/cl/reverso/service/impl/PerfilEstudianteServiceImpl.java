package cl.reverso.service.impl;

import cl.reverso.dto.estudiante.CompaneroForm;
import cl.reverso.dto.estudiante.PerfilEstudianteDto;
import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.entity.Estudiante;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.PerfilEstudianteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class PerfilEstudianteServiceImpl implements PerfilEstudianteService {

    private final EstudianteRepository estudiantes;
    private final AsignaturaRepository asignaturas;
    private final UsuarioActual usuarioActual;

    public PerfilEstudianteServiceImpl(EstudianteRepository estudiantes, AsignaturaRepository asignaturas,
                                       UsuarioActual usuarioActual) {
        this.estudiantes = estudiantes;
        this.asignaturas = asignaturas;
        this.usuarioActual = usuarioActual;
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilEstudianteDto perfil() {
        return PerfilEstudianteDto.de(actual());
    }

    @Override
    public PerfilEstudianteDto elegirCompanero(CompaneroForm form) {
        Estudiante estudiante = actual();
        estudiante.elegirCompanero(form.companero(), form.nombre(), form.tratamiento());
        return PerfilEstudianteDto.de(estudiante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsignaturaDto> asignaturas() {
        return asignaturas.findAllByOrderByNombreAsc().stream().map(AsignaturaDto::de).toList();
    }

    private Estudiante actual() {
        return estudiantes.findById(usuarioActual.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No encontramos tu perfil de estudiante."));
    }
}
