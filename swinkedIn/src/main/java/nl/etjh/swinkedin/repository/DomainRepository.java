package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.Domain;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data R2DBC repository for the Domain entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DomainRepository extends R2dbcRepository<Domain, Long> {}
