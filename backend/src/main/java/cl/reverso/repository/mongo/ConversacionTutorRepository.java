package cl.reverso.repository.mongo;

import cl.reverso.document.ConversacionTutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ConversacionTutorRepository extends MongoRepository<ConversacionTutor, String> {

    Optional<ConversacionTutor> findByEstudianteIdAndMisionId(Long estudianteId, Long misionId);

    Page<ConversacionTutor> findByDocenteId(Long docenteId, Pageable pageable);
}
