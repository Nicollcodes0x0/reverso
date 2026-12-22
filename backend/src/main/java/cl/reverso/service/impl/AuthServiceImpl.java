package cl.reverso.service.impl;

import cl.reverso.dto.auth.AuthResponse;
import cl.reverso.dto.auth.LoginRequest;
import cl.reverso.dto.auth.RegistroRequest;
import cl.reverso.dto.auth.UsuarioDto;
import cl.reverso.entity.Curso;
import cl.reverso.entity.Docente;
import cl.reverso.entity.Estudiante;
import cl.reverso.entity.Inscripcion;
import cl.reverso.entity.Rol;
import cl.reverso.entity.Usuario;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.CursoRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.repository.UsuarioRepository;
import cl.reverso.security.TokenService;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.AuthService;
import cl.reverso.service.GeneradorCodigoCurso;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

/** Implementación de {@link AuthService}. */
@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final InscripcionRepository inscripciones;
    private final GeneradorCodigoCurso generadorCodigo;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final UsuarioActual usuarioActual;

    public AuthServiceImpl(UsuarioRepository usuarios, CursoRepository cursos, InscripcionRepository inscripciones,
                           GeneradorCodigoCurso generadorCodigo,
                           PasswordEncoder passwordEncoder, TokenService tokenService, UsuarioActual usuarioActual) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.inscripciones = inscripciones;
        this.generadorCodigo = generadorCodigo;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.usuarioActual = usuarioActual;
    }

    /**
     * Registro y primera inscripción ocurren en una sola transacción:
     * si el curso no existe, no queda un usuario huérfano.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponse registrar(RegistroRequest solicitud) {
        String email = solicitud.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw ReglaNegocioException.duplicado("email", "Ya existe una cuenta con este correo.");
        }
        String hash = passwordEncoder.encode(solicitud.password());
        String nombre = solicitud.nombre().trim();

        Usuario usuario;
        if (solicitud.rol() == Rol.ESTUDIANTE) {
            Curso curso = buscarCursoParaEstudiante(solicitud.codigoCurso());
            Estudiante estudiante = usuarios.save(new Estudiante(nombre, email, hash));
            inscripciones.save(new Inscripcion(estudiante, curso));
            usuario = estudiante;
        } else {
            String asignatura = solicitud.asignatura() == null || solicitud.asignatura().isBlank()
                    ? "Matemática" : solicitud.asignatura().trim();
            Docente docente = usuarios.save(new Docente(nombre, email, hash, asignatura));
            cursos.save(new Curso("Mi primer curso", generadorCodigo.nuevo(), Year.now().getValue(), docente));
            usuario = docente;
        }
        return respuestaCon(usuario);
    }

    private Curso buscarCursoParaEstudiante(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("codigoCurso", "Ingresa el código del curso que te dio tu profesor.");
        }
        return cursos.findByCodigoIgnoreCaseAndEliminadoFalse(codigo.trim())
                .orElseThrow(() -> new ReglaNegocioException("codigoCurso",
                        "No encontramos un curso con ese código. Revísalo con tu profesor."));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse iniciarSesion(LoginRequest solicitud) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(solicitud.email().trim())
                .filter(u -> u.isActivo() && passwordEncoder.matches(solicitud.password(), u.getPasswordHash()))
                // Mismo mensaje para correo o contraseña incorrectos: no revela qué cuentas existen.
                .orElseThrow(() -> new ReglaNegocioException(null, "Correo o contraseña incorrectos.",
                        HttpStatus.UNAUTHORIZED));
        return respuestaCon(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto usuarioActual() {
        Usuario usuario = usuarios.findById(usuarioActual.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        return aDto(usuario);
    }

    private AuthResponse respuestaCon(Usuario usuario) {
        TokenService.TokenEmitido token = tokenService.emitir(usuario);
        return new AuthResponse(token.valor(), token.expiraEn(), aDto(usuario));
    }

    private static UsuarioDto aDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
}
