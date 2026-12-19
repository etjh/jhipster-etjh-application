package nl.etjh.swinkedin.repository;

import nl.etjh.swinkedin.domain.SwinkedInContact;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SwinkedInContact entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SwinkedInContactRepository extends JpaRepository<SwinkedInContact, Long> {}
