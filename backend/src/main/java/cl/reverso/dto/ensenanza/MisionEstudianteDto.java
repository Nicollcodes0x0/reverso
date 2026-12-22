package cl.reverso.dto.ensenanza;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.entity.TipoRecurso;

import java.math.BigDecimal;
import java.util.List;

/**
 * Misión vista por el estudiante. A propósito NO incluye el resultado esperado
 * de los desafíos ni el orden válido de las tarjetas: la verificación ocurre en el servidor.
 */
public record MisionEstudianteDto(Long id, String titulo, String objetivo, String contexto, String codigoOA,
                                  AsignaturaDto asignatura, TipoEnsenanza tipoEnsenanza,
                                  TipoCalculo tipoCalculo,
                                  Caso casoInicial, List<Caso> casosPrueba, Caso casoTransferencia,
                                  List<Recurso> recursos, EnsenanzaDto ensenanza) {

    /** Caso: precio y porcentaje (cálculo) o tarjetas barajadas (secuencia). */
    public record Caso(Long id, String enunciado, BigDecimal precio, BigDecimal porcentaje, List<Tarjeta> tarjetas) { }

    public record Tarjeta(Long id, String texto) { }

    public record Recurso(String titulo, TipoRecurso tipo, String contenido) { }
}
