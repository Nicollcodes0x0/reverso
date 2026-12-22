package cl.reverso.service;

import cl.reverso.dto.ia.EstadoIADto;
import cl.reverso.entity.PlanIA;

/** Plan de IA y límite diario de consultas del usuario autenticado. */
public interface CuotaIAService {

    EstadoIADto estado();

    PlanIA plan();

    /** Descuenta una consulta o rechaza con un mensaje si ya no quedan. */
    void consumir();

    /** Devuelve la consulta si la IA falló: el usuario no pierde cupo por un error nuestro. */
    void devolver();

    EstadoIADto activarPremium(String codigo);

    EstadoIADto volverAGratis();
}
