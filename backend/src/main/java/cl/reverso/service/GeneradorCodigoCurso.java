package cl.reverso.service;

import cl.reverso.repository.CursoRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Genera códigos de inscripción únicos, como «RV-7KQ2M», sin letras que se confundan (O/0, I/1). */
@Component
public class GeneradorCodigoCurso {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO = 5;
    private final SecureRandom azar = new SecureRandom();
    private final CursoRepository cursos;

    public GeneradorCodigoCurso(CursoRepository cursos) {
        this.cursos = cursos;
    }

    public String nuevo() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder("RV-");
            for (int i = 0; i < LARGO; i++) {
                sb.append(ALFABETO.charAt(azar.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (cursos.existsByCodigoIgnoreCase(codigo));
        return codigo;
    }
}
