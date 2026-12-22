package cl.reverso.service.impl;

import cl.reverso.dto.estudiante.CompaneroForm;
import cl.reverso.dto.estudiante.PerfilEstudianteDto;
import cl.reverso.entity.Companero;
import cl.reverso.entity.Estudiante;
import cl.reverso.entity.Tratamiento;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.security.UsuarioActual;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerfilEstudianteServiceImplTest {

    @Mock EstudianteRepository estudiantes;
    @Mock cl.reverso.repository.AsignaturaRepository asignaturas;
    @Mock UsuarioActual usuarioActual;
    @InjectMocks PerfilEstudianteServiceImpl servicio;

    private final Estudiante tomas = new Estudiante("Tomás Pérez", "tomas@reverso.cl", "hash");

    @BeforeEach
    void sesion() {
        when(usuarioActual.id()).thenReturn(7L);
    }

    @Test
    void unEstudianteNuevoAunNoTieneRobot() {
        when(estudiantes.findById(7L)).thenReturn(Optional.of(tomas));
        PerfilEstudianteDto perfil = servicio.perfil();
        assertThat(perfil.companero()).isNull();
        assertThat(perfil.nombre()).isEqualTo("Tomás Pérez");
    }

    @Test
    void sinNombreUsaElDelRobotElegido() {
        when(estudiantes.findById(7L)).thenReturn(Optional.of(tomas));
        PerfilEstudianteDto perfil = servicio.elegirCompanero(new CompaneroForm(Companero.RUBI, "  ", Tratamiento.ELLA));
        assertThat(perfil.companero()).isEqualTo(Companero.RUBI);
        assertThat(perfil.nombreCompanero()).isEqualTo("Rubí");
        assertThat(perfil.tratamiento()).isEqualTo(Tratamiento.ELLA);
    }

    @Test
    void guardaElNombreSinEspaciosSobrantes() {
        when(estudiantes.findById(7L)).thenReturn(Optional.of(tomas));
        assertThat(servicio.elegirCompanero(new CompaneroForm(Companero.ROBI, " Chispita ", Tratamiento.NOMBRE)).nombreCompanero())
                .isEqualTo("Chispita");
    }

    @Test
    void siElUsuarioNoEsEstudianteResponde404() {
        when(estudiantes.findById(7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.perfil()).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
