package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.SwinkedInContact;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data R2DBC repository for the SwinkedInContact entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SwinkedInContactRepository extends R2dbcRepository<SwinkedInContact, Long> {}
