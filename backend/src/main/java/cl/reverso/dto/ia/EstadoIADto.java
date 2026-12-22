package cl.reverso.dto.ia;

import cl.reverso.entity.PlanIA;

/** Plan del usuario y consultas que le quedan hoy. */
public record EstadoIADto(PlanIA plan, int usadasHoy, int limiteDiario, String proveedor) {
}
