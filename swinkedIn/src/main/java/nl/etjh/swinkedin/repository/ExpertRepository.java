package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.Expert;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data R2DBC repository for the Expert entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ExpertRepository extends R2dbcRepository<Expert, Long> {}
