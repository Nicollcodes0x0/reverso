package cl.reverso.seed;

import cl.reverso.entity.Asignatura;
import cl.reverso.repository.AsignaturaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Catálogo de asignaturas. A diferencia de los datos de demostración, se carga en todos los
 * perfiles (también en producción y en las pruebas), porque sin él no se puede crear una misión.
 * Solo inserta las asignaturas que falten, así se puede ampliar el catálogo sin borrar la base.
 */
@Component
@Order(1)
public class CatalogoAsignaturas implements CommandLineRunner {

    static final List<Asignatura> CATALOGO = List.of(
            new Asignatura("MA", "Matemática", "#7C5CFF", "➗"),
            new Asignatura("LE", "Lenguaje y Comunicación", "#FF7A93", "📖"),
            new Asignatura("CN", "Ciencias Naturales", "#3DDC84", "🔬"),
            new Asignatura("HI", "Historia y Geografía", "#F2A541", "🏛️"),
            new Asignatura("IN", "Inglés", "#4DA3FF", "💬"),
            new Asignatura("AR", "Artes Visuales", "#FF5FD2", "🎨"),
            new Asignatura("MU", "Música", "#FFD23F", "🎵"),
            new Asignatura("EF", "Educación Física", "#2EE6D6", "⚽"),
            new Asignatura("DA", "Danza", "#FF9F45", "💃"),
            new Asignatura("TE", "Tecnología", "#A996FF", "💡"));

    private final AsignaturaRepository asignaturas;

    public CatalogoAsignaturas(AsignaturaRepository asignaturas) {
        this.asignaturas = asignaturas;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (Asignatura a : CATALOGO) {
            if (asignaturas.findByCodigo(a.getCodigo()).isEmpty()) {
                asignaturas.save(new Asignatura(a.getCodigo(), a.getNombre(), a.getColor(), a.getIcono()));
            }
        }
    }
}
