package cl.reverso.dto.mision;

import cl.reverso.entity.EstadoEnsenanza;
import cl.reverso.entity.TipoPatron;

import java.util.List;

/**
 * Indicadores de la metodología para una misión (calculados en el servicio):
 * ganancia entre el caso inicial y el de transferencia, tasa de completitud,
 * versiones promedio y patrones de error más frecuentes.
 */
public record ResumenMisionDto(
        Long misionId, String titulo,
        long estudiantesDelCurso, long iniciaron, long ensenanzaCorrecta, long completaron,
        double tasaCompletitud,
        double aciertoInicial, double aciertoTransferencia, double ganancia,
        double promedioVersiones,
        List<PatronFrecuente> patrones,
        List<EvidenciaEstudiante> estudiantes) {

    public record PatronFrecuente(TipoPatron tipo, String descripcion, long estudiantes) { }

    public record EvidenciaEstudiante(String nombre, EstadoEnsenanza estado, int versiones,
                                      boolean inicialCorrecta, Boolean transferenciaCorrecta,
                                      TipoPatron ultimoPatron, String explicacionInicial,
                                      String reflexion) { }
}
