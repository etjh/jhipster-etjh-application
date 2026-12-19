package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.ContactMoment;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ContactMoment entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ContactMomentRepository extends JpaRepository<ContactMoment, Long> {}
