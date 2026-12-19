package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.ContactMoment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the ContactMoment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ContactMomentRepository extends ReactiveCrudRepository<ContactMoment, Long>, ContactMomentRepositoryInternal {
    @Query("SELECT * FROM contact_moment entity WHERE entity.swinked_in_contact_id = :id")
    Flux<ContactMoment> findBySwinkedInContact(Long id);

    @Query("SELECT * FROM contact_moment entity WHERE entity.swinked_in_contact_id IS NULL")
    Flux<ContactMoment> findAllWhereSwinkedInContactIsNull();

    @Override
    <S extends ContactMoment> Mono<S> save(S entity);

    @Override
    Flux<ContactMoment> findAll();

    @Override
    Mono<ContactMoment> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ContactMomentRepositoryInternal {
    Flux<ContactMoment> findAllBy(Pageable pageable);

    Flux<ContactMoment> findAll();

    Mono<ContactMoment> findById(Long id);
}
