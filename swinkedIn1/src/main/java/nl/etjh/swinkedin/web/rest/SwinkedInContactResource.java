package nl.etjh.swinkedin.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import nl.etjh.swinkedin.domain.SwinkedInContact;
import nl.etjh.swinkedin.repository.SwinkedInContactRepository;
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
 * REST controller for managing {@link nl.etjh.swinkedin.domain.SwinkedInContact}.
 */
@RestController
@RequestMapping("/api/swinked-in-contacts")
@Transactional(rollbackFor = Exception.class)
public class SwinkedInContactResource {

    private static final Logger LOG = LoggerFactory.getLogger(SwinkedInContactResource.class);

    private static final String ENTITY_NAME = "swinkedIn1SwinkedInContact";

    @Value("${jhipster.clientApp.name:swinkedIn1}")
    private String applicationName;

    private final SwinkedInContactRepository swinkedInContactRepository;

    public SwinkedInContactResource(SwinkedInContactRepository swinkedInContactRepository) {
        this.swinkedInContactRepository = swinkedInContactRepository;
    }

    /**
     * {@code POST  /swinked-in-contacts} : Create a new swinkedInContact.
     *
     * @param swinkedInContact the swinkedInContact to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new swinkedInContact, or with status {@code 400 (Bad Request)} if the swinkedInContact already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SwinkedInContact> createSwinkedInContact(@RequestBody SwinkedInContact swinkedInContact)
        throws URISyntaxException {
        LOG.debug("REST request to save SwinkedInContact : {}", swinkedInContact);
        if (swinkedInContact.getId() != null) {
            throw new BadRequestAlertException("A new swinkedInContact cannot already have an ID", ENTITY_NAME, "idexists");
        }
        swinkedInContact = swinkedInContactRepository.save(swinkedInContact);
        return ResponseEntity.created(new URI("/api/swinked-in-contacts/" + swinkedInContact.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, swinkedInContact.getId().toString()))
            .body(swinkedInContact);
    }

    /**
     * {@code PUT  /swinked-in-contacts/:id} : Updates an existing swinkedInContact.
     *
     * @param id the id of the swinkedInContact to save.
     * @param swinkedInContact the swinkedInContact to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated swinkedInContact,
     * or with status {@code 400 (Bad Request)} if the swinkedInContact is not valid,
     * or with status {@code 500 (Internal Server Error)} if the swinkedInContact couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SwinkedInContact> updateSwinkedInContact(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody SwinkedInContact swinkedInContact
    ) throws URISyntaxException {
        LOG.debug("REST request to update SwinkedInContact : {}, {}", id, swinkedInContact);
        if (swinkedInContact.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, swinkedInContact.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!swinkedInContactRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        swinkedInContact = swinkedInContactRepository.save(swinkedInContact);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, swinkedInContact.getId().toString()))
            .body(swinkedInContact);
    }

    /**
     * {@code PATCH  /swinked-in-contacts/:id} : Partial updates given fields of an existing swinkedInContact, field will ignore if it is null
     *
     * @param id the id of the swinkedInContact to save.
     * @param swinkedInContact the swinkedInContact to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated swinkedInContact,
     * or with status {@code 400 (Bad Request)} if the swinkedInContact is not valid,
     * or with status {@code 404 (Not Found)} if the swinkedInContact is not found,
     * or with status {@code 500 (Internal Server Error)} if the swinkedInContact couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SwinkedInContact> partialUpdateSwinkedInContact(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody SwinkedInContact swinkedInContact
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update SwinkedInContact : {}, {}", id, swinkedInContact);
        if (swinkedInContact.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, swinkedInContact.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!swinkedInContactRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SwinkedInContact> result = swinkedInContactRepository
            .findById(swinkedInContact.getId())
            .map(existingSwinkedInContact -> {
                updateIfPresent(existingSwinkedInContact::setName, swinkedInContact.getName());
                updateIfPresent(existingSwinkedInContact::setEmail, swinkedInContact.getEmail());

                return existingSwinkedInContact;
            })
            .map(swinkedInContactRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, swinkedInContact.getId().toString())
        );
    }

    /**
     * {@code GET  /swinked-in-contacts} : get all the Swinked In Contacts.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Swinked In Contacts in body.
     */
    @GetMapping("")
    public List<SwinkedInContact> getAllSwinkedInContacts() {
        LOG.debug("REST request to get all SwinkedInContacts");
        return swinkedInContactRepository.findAll();
    }

    /**
     * {@code GET  /swinked-in-contacts/:id} : get the "id" swinkedInContact.
     *
     * @param id the id of the swinkedInContact to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the swinkedInContact, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SwinkedInContact> getSwinkedInContact(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SwinkedInContact : {}", id);
        Optional<SwinkedInContact> swinkedInContact = swinkedInContactRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(swinkedInContact);
    }

    /**
     * {@code DELETE  /swinked-in-contacts/:id} : delete the "id" swinkedInContact.
     *
     * @param id the id of the swinkedInContact to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSwinkedInContact(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SwinkedInContact : {}", id);
        swinkedInContactRepository.deleteById(id);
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
