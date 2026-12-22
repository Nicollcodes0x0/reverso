package cl.reverso.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.data.mapping.PropertyReferenceException;
import com.mongodb.MongoException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce todas las excepciones a respuestas ProblemDetail (RFC 9457).
 * Los errores de validación incluyen la propiedad {@code errores} con un
 * mensaje por campo para que el frontend lo muestre junto a cada input.
 */
@RestControllerAdvice
public class ManejadorGlobalErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

    /** Bean Validation sobre los DTO (@Valid). */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(e -> errores.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Revisa los campos marcados.");
        problema.setTitle("Datos inválidos");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    /** Ruta de la API que no existe: 404 propio en español. */
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException ex,
                                                                    HttpHeaders headers,
                                                                    HttpStatusCode status,
                                                                    WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "La ruta /" + ex.getResourcePath() + " no existe.");
        problema.setTitle("No encontrado");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problema);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail reglaNegocio(ReglaNegocioException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(ex.getEstado(), ex.getMessage());
        problema.setTitle("No se pudo completar la acción");
        if (ex.getCampo() != null) {
            problema.setProperty("errores", Map.of(ex.getCampo(), ex.getMessage()));
        }
        return problema;
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("No encontrado");
        return problema;
    }

    @ExceptionHandler({AccesoDenegadoException.class, AccessDeniedException.class,
            AuthorizationDeniedException.class})
    public ProblemDetail accesoDenegado(RuntimeException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                ex instanceof AccesoDenegadoException ? ex.getMessage()
                        : "No tienes permiso para realizar esta acción.");
        problema.setTitle("Acceso denegado");
        return problema;
    }

    /** Orden por un campo que no existe (por ejemplo ?sort=foo). */
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail ordenInvalido(PropertyReferenceException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "No se puede ordenar por «" + ex.getPropertyName() + "».");
        problema.setTitle("Parámetro inválido");
        return problema;
    }

    /** Dos ediciones simultáneas de la misma misión (@Version). */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail conflictoDeVersion(ObjectOptimisticLockingFailureException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Alguien modificó este contenido mientras lo editabas. Recarga la página para ver los cambios.");
        problema.setTitle("Conflicto de edición");
        return problema;
    }

    /**
     * MongoDB no responde. Solo fallan las funciones que lo usan (chat del tutor y trazas);
     * el resto de la aplicación sigue funcionando con PostgreSQL.
     */
    @ExceptionHandler({DataAccessResourceFailureException.class, MongoException.class})
    public ProblemDetail baseNoDisponible(Exception ex) {
        log.warn("Base de datos no disponible: {}", ex.getMessage());
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Esta función no está disponible en este momento. El resto de REVERSO sigue funcionando; intenta de nuevo en unos minutos.");
        problema.setTitle("Servicio no disponible");
        return problema;
    }

    @ExceptionHandler(IANoDisponibleException.class)
    public ProblemDetail iaNoDisponible(IANoDisponibleException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problema.setTitle("IA no disponible");
        return problema;
    }

    /** Cualquier error no previsto: se registra completo en el log y al cliente se le da un mensaje genérico. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail errorInesperado(Exception ex) {
        log.error("Error inesperado", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Intenta nuevamente en unos minutos.");
        problema.setTitle("Error del servidor");
        return problema;
    }
}
