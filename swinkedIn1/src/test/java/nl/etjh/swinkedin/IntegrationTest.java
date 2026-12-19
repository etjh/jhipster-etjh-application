package nl.etjh.swinkedin;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import nl.etjh.swinkedin.config.AsyncSyncConfiguration;
import nl.etjh.swinkedin.config.DatabaseTestcontainer;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        SwinkedIn1App.class,
        AsyncSyncConfiguration.class,
        nl.etjh.swinkedin.config.JacksonHibernateConfiguration.class,
        DatabaseTestcontainer.class,
    }
)
public @interface IntegrationTest {}
