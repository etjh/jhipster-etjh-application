package nl.etjh.swinkedin.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import nl.etjh.swinkedin.domain.ContactMoment;
import nl.etjh.swinkedin.repository.ContactMomentRepository;
import nl.etjh.swinkedin.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link nl.etjh.swinkedin.domain.ContactMoment}.
 */
@RestController
@RequestMapping("/api/contact-moments")
@Transactional(rollbackFor = Exception.class)
public class ContactMomentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ContactMomentResource.class);

    private static final String ENTITY_NAME = "swinkedIn1ContactMoment";

    @Value("${jhipster.clientApp.name:swinkedIn1}")
    private String applicationName;

    private final ContactMomentRepository contactMomentRepository;

    public ContactMomentResource(ContactMomentRepository contactMomentRepository) {
        this.contactMomentRepository = contactMomentRepository;
    }

    /**
     * {@code POST  /contact-moments} : Create a new contactMoment.
     *
     * @param contactMoment the contactMoment to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new contactMoment, or with status {@code 400 (Bad Request)} if the contactMoment already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ContactMoment> createContactMoment(@RequestBody ContactMoment contactMoment) throws URISyntaxException {
        LOG.debug("REST request to save ContactMoment : {}", contactMoment);
        if (contactMoment.getId() != null) {
            throw new BadRequestAlertException("A new contactMoment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        contactMoment = contactMomentRepository.save(contactMoment);
        return ResponseEntity.created(new URI("/api/contact-moments/" + contactMoment.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, contactMoment.getId().toString()))
            .body(contactMoment);
    }

    /**
     * {@code PUT  /contact-moments/:id} : Updates an existing contactMoment.
     *
     * @param id the id of the contactMoment to save.
     * @param contactMoment the contactMoment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated contactMoment,
     * or with status {@code 400 (Bad Request)} if the contactMoment is not valid,
     * or with status {@code 500 (Internal Server Error)} if the contactMoment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ContactMoment> updateContactMoment(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody ContactMoment contactMoment
    ) throws URISyntaxException {
        LOG.debug("REST request to update ContactMoment : {}, {}", id, contactMoment);
        if (contactMoment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, contactMoment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!contactMomentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        contactMoment = contactMomentRepository.save(contactMoment);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, contactMoment.getId().toString()))
            .body(contactMoment);
    }

    /**
     * {@code PATCH  /contact-moments/:id} : Partial updates given fields of an existing contactMoment, field will ignore if it is null
     *
     * @param id the id of the contactMoment to save.
     * @param contactMoment the contactMoment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated contactMoment,
     * or with status {@code 400 (Bad Request)} if the contactMoment is not valid,
     * or with status {@code 404 (Not Found)} if the contactMoment is not found,
     * or with status {@code 500 (Internal Server Error)} if the contactMoment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ContactMoment> partialUpdateContactMoment(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody ContactMoment contactMoment
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update ContactMoment : {}, {}", id, contactMoment);
        if (contactMoment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, contactMoment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!contactMomentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ContactMoment> result = contactMomentRepository
            .findById(contactMoment.getId())
            .map(existingContactMoment -> {
                updateIfPresent(existingContactMoment::setMoment, contactMoment.getMoment());
                updateIfPresent(existingContactMoment::setDescription, contactMoment.getDescription());

                return existingContactMoment;
            })
            .map(contactMomentRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, contactMoment.getId().toString())
        );
    }

    /**
     * {@code GET  /contact-moments} : get all the Contact Moments.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Contact Moments in body.
     */
    @GetMapping("")
    public List<ContactMoment> getAllContactMoments() {
        LOG.debug("REST request to get all ContactMoments");
        return contactMomentRepository.findAll();
    }

    /**
     * {@code GET  /contact-moments/:id} : get the "id" contactMoment.
     *
     * @param id the id of the contactMoment to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the contactMoment, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContactMoment> getContactMoment(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ContactMoment : {}", id);
        Optional<ContactMoment> contactMoment = contactMomentRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(contactMoment);
    }

    /**
     * {@code DELETE  /contact-moments/:id} : delete the "id" contactMoment.
     *
     * @param id the id of the contactMoment to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContactMoment(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ContactMoment : {}", id);
        contactMomentRepository.deleteById(id);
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
