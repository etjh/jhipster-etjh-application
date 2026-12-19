package nl.etjh.isef.repository;

import nl.etjh.isef.domain.Expert;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Expert entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ExpertRepository extends JpaRepository<Expert, Long> {}
