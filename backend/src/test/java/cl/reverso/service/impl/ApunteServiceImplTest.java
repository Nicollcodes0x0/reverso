package cl.reverso.service.impl;

import cl.reverso.dto.apunte.ApunteDocenteForm;
import cl.reverso.dto.apunte.ApunteForm;
import cl.reverso.entity.*;
import cl.reverso.exception.AccesoDenegadoException;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.ApunteRepository;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.HistorialService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApunteServiceImplTest {

    private static final ApunteForm FORM = new ApunteForm("Nuevo título", "Contenido nuevo", TipoApunte.IDEA, 1L, null);

    @Mock ApunteRepository apuntes;
    @Mock EstudianteRepository estudiantes;
    @Mock AsignaturaRepository asignaturas;
    @Mock InscripcionRepository inscripciones;
    @Mock HistorialService historial;
    @Mock UsuarioActual usuarioActual;
    @Mock Asignatura matematica;
    @InjectMocks ApunteServiceImpl servicio;
    private Apunte apunte;

    @BeforeEach
    void preparar() {
        lenient().when(matematica.getNombre()).thenReturn("Matemática");
        apunte = new Apunte(Fixtures.estudiante(7L));
        apunte.actualizar("Mi apunte", "Contenido", TipoApunte.IDEA, matematica);
        lenient().when(apuntes.findWithDetalleById(9L)).thenReturn(Optional.of(apunte));
        lenient().when(asignaturas.findById(1L)).thenReturn(Optional.of(matematica));
        lenient().when(inscripciones.docentesDelEstudiante(7L)).thenReturn(List.of(1L));
    }

    private void sesion(Long id, Rol rol) {
        lenient().when(usuarioActual.id()).thenReturn(id);
        lenient().when(usuarioActual.rol()).thenReturn(rol);
    }

    @Test
    void elDuenoEditaYQuedaEnElHistorialDelDocente() {
        sesion(7L, Rol.ESTUDIANTE);
        assertThat(servicio.actualizar(9L, FORM).titulo()).isEqualTo("Nuevo título");
        verify(historial).registrar(eq(1L), eq(TipoRecursoAuditado.APUNTE), any(), eq("Nuevo título"),
                eq(AccionCambio.EDITAR), contains("«Mi apunte» → «Nuevo título»"));
    }

    @Test
    void otroEstudianteNoPuedeVerEditarNiEliminar() {
        sesion(8L, Rol.ESTUDIANTE);
        assertThatThrownBy(() -> servicio.obtener(9L)).isInstanceOf(AccesoDenegadoException.class);
        assertThatThrownBy(() -> servicio.actualizar(9L, FORM)).isInstanceOf(AccesoDenegadoException.class);
        assertThatThrownBy(() -> servicio.eliminar(9L)).isInstanceOf(AccesoDenegadoException.class);
        verifyNoInteractions(historial);
    }

    @Test
    void unDocenteDeOtroCursoTampoco() {
        sesion(2L, Rol.DOCENTE);
        assertThatThrownBy(() -> servicio.eliminar(9L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void elDocenteEliminaYRestaura() {
        sesion(1L, Rol.DOCENTE);
        when(inscripciones.esEstudianteDelDocente(7L, 1L)).thenReturn(true);
        servicio.eliminar(9L);
        assertThat(apunte.isEliminado()).isTrue();
        assertThatThrownBy(() -> servicio.obtener(9L)).isInstanceOf(RecursoNoEncontradoException.class);
        servicio.restaurar(9L);
        assertThat(apunte.isEliminado()).isFalse();
    }

    @Test
    void elDocenteSoloCreaParaEstudiantesDeSusCursos() {
        sesion(1L, Rol.DOCENTE);
        assertThatThrownBy(() -> servicio.crearParaEstudiante(new ApunteDocenteForm(99L, FORM)))
                .isInstanceOf(ReglaNegocioException.class);
        verify(apuntes, never()).save(any());
    }

    @Test
    void noRepiteElTituloEnElMismoCuaderno() {
        sesion(7L, Rol.ESTUDIANTE);
        when(estudiantes.findById(7L)).thenReturn(Optional.of(Fixtures.estudiante(7L)));
        when(apuntes.existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalse(7L, "Nuevo título")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crearPropio(FORM)).isInstanceOf(ReglaNegocioException.class);
    }
}
