package cl.reverso.config;

import cl.reverso.document.ConversacionTutor;
import cl.reverso.document.TrazaRobi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.MongoPersistentEntityIndexResolver;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.util.List;

/**
 * Separa los repositorios de cada base (JPA para PostgreSQL, Mongo para los documentos) y crea los
 * índices declarados en los documentos cuando la app ya está lista. No se usa auto-index-creation
 * porque con MongoDB caído impediría que la aplicación arranque.
 */
@Configuration
@EntityScan("cl.reverso.entity")
@EnableJpaRepositories("cl.reverso.repository")
@EnableMongoRepositories("cl.reverso.repository.mongo")
public class MongoConfig {

    private static final Logger log = LoggerFactory.getLogger(MongoConfig.class);

    private final MongoTemplate mongo;

    public MongoConfig(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void crearIndices() {
        var resolver = new MongoPersistentEntityIndexResolver(mongo.getConverter().getMappingContext());
        try {
            for (Class<?> documento : List.of(ConversacionTutor.class, TrazaRobi.class)) {
                resolver.resolveIndexFor(documento).forEach(i -> mongo.indexOps(documento).createIndex(i));
            }
        } catch (DataAccessException e) {
            log.warn("MongoDB no responde: el tutor y las trazas no estarán disponibles hasta que vuelva.");
        }
    }
}
