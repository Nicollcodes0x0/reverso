package cl.reverso.service;

import cl.reverso.dto.ia.BorradorMisionDto;
import cl.reverso.dto.ia.BorradorMisionRequest;

/** Asistente del docente: propone un borrador de misión que después se revisa en el formulario. */
public interface BorradorMisionService {

    BorradorMisionDto proponer(BorradorMisionRequest solicitud);
}
