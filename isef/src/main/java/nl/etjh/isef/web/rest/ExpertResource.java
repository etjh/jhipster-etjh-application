package nl.etjh.isef.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import nl.etjh.isef.domain.Expert;
import nl.etjh.isef.repository.ExpertRepository;
import nl.etjh.isef.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link nl.etjh.isef.domain.Expert}.
 */
@RestController
@RequestMapping("/api/experts")
@Transactional(rollbackFor = Exception.class)
public class ExpertResource {

    private static final Logger LOG = LoggerFactory.getLogger(ExpertResource.class);

    private static final String ENTITY_NAME = "isefExpert";

    @Value("${jhipster.clientApp.name:isef}")
    private String applicationName;

    private final ExpertRepository expertRepository;

    public ExpertResource(ExpertRepository expertRepository) {
        this.expertRepository = expertRepository;
    }

    /**
     * {@code POST  /experts} : Create a new expert.
     *
     * @param expert the expert to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new expert, or with status {@code 400 (Bad Request)} if the expert already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Expert> createExpert(@RequestBody Expert expert) throws URISyntaxException {
        LOG.debug("REST request to save Expert : {}", expert);
        if (expert.getId() != null) {
            throw new BadRequestAlertException("A new expert cannot already have an ID", ENTITY_NAME, "idexists");
        }
        expert = expertRepository.save(expert);
        return ResponseEntity.created(new URI("/api/experts/" + expert.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, expert.getId().toString()))
            .body(expert);
    }

    /**
     * {@code PUT  /experts/:id} : Updates an existing expert.
     *
     * @param id the id of the expert to save.
     * @param expert the expert to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated expert,
     * or with status {@code 400 (Bad Request)} if the expert is not valid,
     * or with status {@code 500 (Internal Server Error)} if the expert couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Expert> updateExpert(@PathVariable(value = "id", required = false) final Long id, @RequestBody Expert expert)
        throws URISyntaxException {
        LOG.debug("REST request to update Expert : {}, {}", id, expert);
        if (expert.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, expert.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!expertRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        expert = expertRepository.save(expert);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, expert.getId().toString()))
            .body(expert);
    }

    /**
     * {@code PATCH  /experts/:id} : Partial updates given fields of an existing expert, field will ignore if it is null
     *
     * @param id the id of the expert to save.
     * @param expert the expert to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated expert,
     * or with status {@code 400 (Bad Request)} if the expert is not valid,
     * or with status {@code 404 (Not Found)} if the expert is not found,
     * or with status {@code 500 (Internal Server Error)} if the expert couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Expert> partialUpdateExpert(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Expert expert
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update Expert : {}, {}", id, expert);
        if (expert.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, expert.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!expertRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Expert> result = expertRepository
            .findById(expert.getId())
            .map(existingExpert -> {
                updateIfPresent(existingExpert::setName, expert.getName());

                return existingExpert;
            })
            .map(expertRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, expert.getId().toString())
        );
    }

    /**
     * {@code GET  /experts} : get all the Experts.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Experts in body.
     */
    @GetMapping("")
    public List<Expert> getAllExperts() {
        LOG.debug("REST request to get all Experts");
        return expertRepository.findAll();
    }

    /**
     * {@code GET  /experts/:id} : get the "id" expert.
     *
     * @param id the id of the expert to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the expert, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Expert> getExpert(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Expert : {}", id);
        Optional<Expert> expert = expertRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(expert);
    }

    /**
     * {@code DELETE  /experts/:id} : delete the "id" expert.
     *
     * @param id the id of the expert to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpert(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Expert : {}", id);
        expertRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
