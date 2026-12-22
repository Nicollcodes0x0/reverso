package cl.reverso.dto.ia;

import cl.reverso.dto.mision.DesafioForm;
import cl.reverso.dto.mision.PatronForm;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;

import java.util.List;

/**
 * Borrador propuesto por la IA. No se guarda: llena el formulario para que el docente lo revise.
 * No trae código OA a propósito, porque un modelo puede inventarlo.
 */
public record BorradorMisionDto(String titulo, String objetivo, String contexto, Long asignaturaId,
                                TipoEnsenanza tipoEnsenanza, TipoCalculo tipoCalculo,
                                List<DesafioForm> desafios, List<PatronForm> patrones, String proveedor) {
}
