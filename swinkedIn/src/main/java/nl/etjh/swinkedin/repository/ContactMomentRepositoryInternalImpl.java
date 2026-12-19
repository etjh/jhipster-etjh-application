package nl.etjh.swinkedin.repository;

import java.util.List;
import java.util.Map;
import nl.etjh.swinkedin.domain.ContactMoment;
import nl.etjh.swinkedin.domain.SwinkedInContact;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the ContactMoment entity.
 */
@SuppressWarnings("unused")
class ContactMomentRepositoryInternalImpl extends AbstractR2dbcRepository<ContactMoment, Long> implements ContactMomentRepositoryInternal {

    private static final String SELECT_WITH_RELATIONS_SQL = "SELECT e.* FROM contact_moment e";

    // The clients sort by the related entity display field, with the entity id as secondary sort.
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("id", "e.id"),
        Map.entry("swinkedInContact.id", "e.swinked_in_contact_id")
    );

    public ContactMomentRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(ContactMoment.class, template, converter, dialect);
    }

    @Override
    protected String selectWithRelationsSql() {
        return SELECT_WITH_RELATIONS_SQL;
    }

    @Override
    protected Map<String, String> sortColumns() {
        return SORT_COLUMNS;
    }

    @Override
    protected Mono<List<ContactMoment>> populateRelationships(List<ContactMoment> entities) {
        reference(
            entities,
            ContactMoment::getSwinkedInContactId,
            SwinkedInContact::new,
            SwinkedInContact::setId,
            ContactMoment::setSwinkedInContact
        );
        return Mono.just(entities);
    }
}
