package cl.reverso.seed;

import cl.reverso.entity.Apunte;
import cl.reverso.entity.Estudiante;
import cl.reverso.entity.TipoApunte;
import cl.reverso.repository.ApunteRepository;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Apuntes de demostración para el cuaderno (solo perfil dev). */
@Component
@ConditionalOnProperty(name = "reverso.semilla.habilitada", havingValue = "true")
@Order(3)
public class DatosSemillaCuaderno implements CommandLineRunner {

    private final ApunteRepository apuntes;
    private final UsuarioRepository usuarios;
    private final AsignaturaRepository asignaturas;

    public DatosSemillaCuaderno(ApunteRepository apuntes, UsuarioRepository usuarios, AsignaturaRepository asignaturas) {
        this.apuntes = apuntes;
        this.usuarios = usuarios;
        this.asignaturas = asignaturas;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (apuntes.count() > 0 || !(usuarios.findByEmailIgnoreCase("estudiante@reverso.cl").orElse(null)
                instanceof Estudiante demo)) {
            return;
        }
        crear(demo, "MA", TipoApunte.IDEA, "El 25 % es la cuarta parte",
                "Si algo cuesta $12.000, el 25 % es dividir en 4. Sirve para revisar si Robi hizo bien la cuenta.");
        crear(demo, "EF", TipoApunte.RESUMEN, "Por qué se calienta antes de correr",
                "Primero sube el pulso de a poco, después se mueven las articulaciones y al final van los piques.");
        crear(demo, "CN", TipoApunte.PREGUNTA, "¿La hipótesis puede estar equivocada?",
                "Preguntar en clase: si el experimento no resulta, ¿la hipótesis igual sirvió?");
    }

    private void crear(Estudiante e, String asignatura, TipoApunte tipo, String titulo, String contenido) {
        asignaturas.findAll().stream().filter(a -> a.getCodigo().equals(asignatura)).findFirst().ifPresent(a -> {
            Apunte apunte = new Apunte(e);
            apunte.actualizar(titulo, contenido, tipo, a);
            apuntes.save(apunte);
        });
    }
}
