package cl.reverso.entity;

/** Avance del estudiante en una misión. */
public enum EstadoEnsenanza {
    /** Respondió el caso inicial y está enseñando a Robi. */
    EN_PROGRESO,
    /** Robi ya resuelve bien todos los casos de prueba. */
    CORRECTA,
    /** Entregó el caso de transferencia y la reflexión; ya no se edita. */
    COMPLETADA
}
