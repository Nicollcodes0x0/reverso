package cl.reverso.service.ia;

import cl.reverso.entity.PlanIA;
import cl.reverso.exception.IANoDisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Elige el proveedor según el plan. Si el premium falla, intenta con el local antes de rendirse. */
@Component
public class SelectorIA {

    private static final Logger log = LoggerFactory.getLogger(SelectorIA.class);

    private final ProveedorIA local;
    private final ProveedorIA premium;

    public SelectorIA(ProveedorLocal local, ProveedorPremium premium) {
        this.local = local;
        this.premium = premium;
    }

    public record Respuesta(String texto, ProveedorIA proveedor) { }

    /** Proveedor que atenderá primero a este plan. */
    public ProveedorIA principal(PlanIA plan) {
        return plan == PlanIA.PREMIUM && premium.configurado() ? premium : local;
    }

    public Respuesta responder(PlanIA plan, SolicitudIA solicitud) {
        ProveedorIA principal = principal(plan);
        List<ProveedorIA> orden = principal == premium ? List.of(premium, local) : List.of(local);
        RestClientException ultima = null;
        for (ProveedorIA proveedor : orden) {
            try {
                String texto = proveedor.responder(solicitud);
                if (texto != null && !texto.isBlank()) {
                    return new Respuesta(texto.strip(), proveedor);
                }
            } catch (RestClientException e) {
                ultima = e;
                log.warn("{} no respondió: {}", proveedor.nombre(), e.getMessage());
            }
        }
        throw new IANoDisponibleException("La IA no está disponible en este momento. Intenta de nuevo en unos minutos.", ultima);
    }
}
