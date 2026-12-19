package nl.etjh.swinkedin.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import nl.etjh.swinkedin.domain.ContactMoment;
import nl.etjh.swinkedin.repository.ContactMomentRepository;
import nl.etjh.swinkedin.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link nl.etjh.swinkedin.domain.ContactMoment}.
 */
@RestController
@RequestMapping("/api/contact-moments")
@Transactional(rollbackFor = Exception.class)
public class ContactMomentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ContactMomentResource.class);

    private static final String ENTITY_NAME = "contactMoment";

    @Value("${jhipster.clientApp.name:swinkedIn}")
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
    public Mono<ResponseEntity<ContactMoment>> createContactMoment(@RequestBody ContactMoment contactMoment) throws URISyntaxException {
        LOG.debug("REST request to save ContactMoment : {}", contactMoment);
        if (contactMoment.getId() != null) {
            throw new BadRequestAlertException("A new contactMoment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return contactMomentRepository.save(contactMoment).map(result -> {
            try {
                return ResponseEntity.created(new URI("/api/contact-moments/" + result.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                    .body(result);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });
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
    public Mono<ResponseEntity<ContactMoment>> updateContactMoment(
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

        return contactMomentRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            return contactMomentRepository
                .save(contactMoment)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(result ->
                    ResponseEntity.ok()
                        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result)
                );
        });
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
    public Mono<ResponseEntity<ContactMoment>> partialUpdateContactMoment(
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

        return contactMomentRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            Mono<ContactMoment> result = contactMomentRepository
                .findById(contactMoment.getId())
                .map(existingContactMoment -> {
                    updateIfPresent(existingContactMoment::setMoment, contactMoment.getMoment());
                    updateIfPresent(existingContactMoment::setDescription, contactMoment.getDescription());

                    return existingContactMoment;
                })
                .flatMap(contactMomentRepository::save);

            return result.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND))).map(res ->
                ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, res.getId().toString()))
                    .body(res)
            );
        });
    }

    /**
     * {@code GET  /contact-moments} : get all the Contact Moments.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Contact Moments in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<ContactMoment>> getAllContactMoments() {
        LOG.debug("REST request to get all ContactMoments");
        return contactMomentRepository.findAll().collectList();
    }

    /**
     * {@code GET  /contact-moments} : get all the Contact Moments as a stream.
     * @return the {@link Flux} of Contact Moments.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<ContactMoment> getAllContactMomentsAsStream() {
        LOG.debug("REST request to get all ContactMoments as a stream");
        return contactMomentRepository.findAll();
    }

    /**
     * {@code GET  /contact-moments/:id} : get the "id" contactMoment.
     *
     * @param id the id of the contactMoment to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the contactMoment, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ContactMoment>> getContactMoment(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ContactMoment : {}", id);
        Mono<ContactMoment> contactMoment = contactMomentRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(contactMoment);
    }

    /**
     * {@code DELETE  /contact-moments/:id} : delete the "id" contactMoment.
     *
     * @param id the id of the contactMoment to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteContactMoment(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ContactMoment : {}", id);
        return contactMomentRepository
            .deleteById(id)

            .then(
                Mono.just(
                    ResponseEntity.noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
