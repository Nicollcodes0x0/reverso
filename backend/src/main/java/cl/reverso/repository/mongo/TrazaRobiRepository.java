package cl.reverso.repository.mongo;

import cl.reverso.document.TrazaRobi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TrazaRobiRepository extends MongoRepository<TrazaRobi, String> {

    Page<TrazaRobi> findByMisionId(Long misionId, Pageable pageable);
}
