package cl.reverso.service.impl;

import cl.reverso.config.IAProperties;
import cl.reverso.dto.ia.EstadoIADto;
import cl.reverso.entity.Docente;
import cl.reverso.entity.PlanIA;
import cl.reverso.entity.Rol;
import cl.reverso.entity.UsoIA;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.DocenteRepository;
import cl.reverso.repository.InscripcionRepository;
import cl.reverso.repository.UsoIARepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.CuotaIAService;
import cl.reverso.service.ia.SelectorIA;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.ZoneId;

/** Implementación de {@link CuotaIAService}. */
@Service
@Transactional(readOnly = true)
public class CuotaIAServiceImpl implements CuotaIAService {

    /** El día de la cuota cambia a medianoche en Chile, no en UTC. */
    private static final ZoneId CHILE = ZoneId.of("America/Santiago");

    private final UsoIARepository usos;
    private final DocenteRepository docentes;
    private final InscripcionRepository inscripciones;
    private final SelectorIA selector;
    private final IAProperties propiedades;
    private final UsuarioActual usuarioActual;

    public CuotaIAServiceImpl(UsoIARepository usos, DocenteRepository docentes, InscripcionRepository inscripciones,
                              SelectorIA selector, IAProperties propiedades, UsuarioActual usuarioActual) {
        this.usos = usos;
        this.docentes = docentes;
        this.inscripciones = inscripciones;
        this.selector = selector;
        this.propiedades = propiedades;
        this.usuarioActual = usuarioActual;
    }

    @Override
    public EstadoIADto estado() {
        int usadas = usos.findByUsuarioIdAndFecha(usuarioActual.id(), hoy()).map(UsoIA::getCantidad).orElse(0);
        return estadoCon(plan(), usadas);
    }

    /** El plan del estudiante depende de su docente: así una persona menor de edad nunca paga. */
    @Override
    public PlanIA plan() {
        Long id = usuarioActual.id();
        if (usuarioActual.rol() == Rol.DOCENTE) {
            return docentes.findById(id).map(Docente::getPlanIA).orElse(PlanIA.GRATIS);
        }
        return inscripciones.tieneDocentePremium(id) ? PlanIA.PREMIUM : PlanIA.GRATIS;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumir() {
        Long id = usuarioActual.id();
        LocalDate hoy = hoy();
        UsoIA uso = usos.bloquear(id, hoy).orElseGet(() -> usos.save(new UsoIA(id, hoy)));
        int limite = limite(plan());
        if (uso.getCantidad() >= limite) {
            throw new ReglaNegocioException(null, "Ya usaste tus " + limite
                    + " consultas de IA de hoy. Mañana tendrás más.", HttpStatus.TOO_MANY_REQUESTS);
        }
        uso.sumar();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void devolver() {
        usos.bloquear(usuarioActual.id(), hoy()).ifPresent(UsoIA::devolver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EstadoIADto activarPremium(String codigo) {
        String esperado = propiedades.premium().codigo();
        if (esperado.isBlank()) {
            throw ReglaNegocioException.estadoInvalido("El plan premium aún no está habilitado en este servidor.");
        }
        // Comparación en tiempo constante: no revela cuántas letras del código son correctas.
        if (!MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                codigo.trim().getBytes(StandardCharsets.UTF_8))) {
            throw new ReglaNegocioException("codigo", "Este código no es válido.");
        }
        return cambiarPlan(PlanIA.PREMIUM);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EstadoIADto volverAGratis() {
        return cambiarPlan(PlanIA.GRATIS);
    }

    private EstadoIADto cambiarPlan(PlanIA plan) {
        docentes.findById(usuarioActual.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("No encontramos tu perfil de docente."))
                .cambiarPlan(plan);
        return estado();
    }

    private EstadoIADto estadoCon(PlanIA plan, int usadas) {
        return new EstadoIADto(plan, usadas, limite(plan), selector.principal(plan).nombre());
    }

    private int limite(PlanIA plan) {
        IAProperties.Limites l = propiedades.limites();
        boolean docente = usuarioActual.rol() == Rol.DOCENTE;
        if (plan == PlanIA.PREMIUM) {
            return docente ? l.premiumDocente() : l.premiumEstudiante();
        }
        return docente ? l.gratisDocente() : l.gratisEstudiante();
    }

    private static LocalDate hoy() { return LocalDate.now(CHILE); }
}
