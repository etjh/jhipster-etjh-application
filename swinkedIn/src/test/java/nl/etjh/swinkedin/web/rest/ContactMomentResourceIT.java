package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.ContactMomentAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.ContactMoment;
import nl.etjh.swinkedin.repository.ContactMomentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ContactMomentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ContactMomentResourceIT {

    private static final LocalDate DEFAULT_MOMENT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_MOMENT = LocalDate.parse("2023-12-23");

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/contact-moments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ContactMomentRepository contactMomentRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private ContactMoment contactMoment;

    private ContactMoment insertedContactMoment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ContactMoment createEntity() {
        return new ContactMoment().moment(DEFAULT_MOMENT).description(DEFAULT_DESCRIPTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ContactMoment createUpdatedEntity() {
        return new ContactMoment().moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(ContactMoment.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        contactMoment = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedContactMoment != null) {
            contactMomentRepository.delete(insertedContactMoment).block();
            insertedContactMoment = null;
        }
        deleteEntities(template);
    }

    @Test
    void createContactMoment() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ContactMoment
        var returnedContactMoment = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ContactMoment.class)
            .returnResult()
            .getResponseBody();

        // Validate the ContactMoment in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertContactMomentUpdatableFieldsEquals(returnedContactMoment, getPersistedContactMoment(returnedContactMoment));

        insertedContactMoment = returnedContactMoment;
    }

    @Test
    void createContactMomentWithExistingId() throws Exception {
        // Create the ContactMoment with an existing ID
        contactMoment.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllContactMomentsAsStream() {
        // Initialize the database
        contactMomentRepository.save(contactMoment).block();

        List<ContactMoment> contactMomentList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(ContactMoment.class)
            .getResponseBody()
            .filter(contactMoment::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(contactMomentList).isNotNull();
        assertThat(contactMomentList).hasSize(1);
        ContactMoment testContactMoment = contactMomentList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertContactMomentAllPropertiesEquals(contactMoment, testContactMoment);
        assertContactMomentUpdatableFieldsEquals(contactMoment, testContactMoment);
    }

    @Test
    void getAllContactMoments() {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        // Get all the contactMomentList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(contactMoment.getId().intValue()))
            .jsonPath("$.[*].moment")
            .value(hasItem(DEFAULT_MOMENT.toString()))
            .jsonPath("$.[*].description")
            .value(hasItem(DEFAULT_DESCRIPTION));
    }

    @Test
    void getContactMoment() {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        // Get the contactMoment
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, contactMoment.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(contactMoment.getId().intValue()))
            .jsonPath("$.moment")
            .value(is(DEFAULT_MOMENT.toString()))
            .jsonPath("$.description")
            .value(is(DEFAULT_DESCRIPTION));
    }

    @Test
    void getNonExistingContactMoment() {
        // Get the contactMoment
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingContactMoment() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment
        ContactMoment updatedContactMoment = contactMomentRepository.findById(contactMoment.getId()).block();
        updatedContactMoment.moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedContactMoment.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(updatedContactMoment))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedContactMomentToMatchAllProperties(updatedContactMoment);
    }

    @Test
    void putNonExistingContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, contactMoment.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateContactMomentWithPatch() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment using partial update
        ContactMoment partialUpdatedContactMoment = new ContactMoment();
        partialUpdatedContactMoment.setId(contactMoment.getId());

        partialUpdatedContactMoment.moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedContactMoment.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedContactMoment))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ContactMoment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertContactMomentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedContactMoment, contactMoment),
            getPersistedContactMoment(contactMoment)
        );
    }

    @Test
    void fullUpdateContactMomentWithPatch() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment using partial update
        ContactMoment partialUpdatedContactMoment = new ContactMoment();
        partialUpdatedContactMoment.setId(contactMoment.getId());

        partialUpdatedContactMoment.moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedContactMoment.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedContactMoment))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the ContactMoment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertContactMomentUpdatableFieldsEquals(partialUpdatedContactMoment, getPersistedContactMoment(partialUpdatedContactMoment));
    }

    @Test
    void patchNonExistingContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, contactMoment.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(contactMoment))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteContactMoment() {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.save(contactMoment).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the contactMoment
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, contactMoment.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return contactMomentRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ContactMoment getPersistedContactMoment(ContactMoment contactMoment) {
        return contactMomentRepository.findById(contactMoment.getId()).block();
    }

    protected void assertPersistedContactMomentToMatchAllProperties(ContactMoment expectedContactMoment) {
        // Test fails because reactive api returns an empty object instead of null
        // assertContactMomentAllPropertiesEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
        assertContactMomentUpdatableFieldsEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
    }

    protected void assertPersistedContactMomentToMatchUpdatableProperties(ContactMoment expectedContactMoment) {
        // Test fails because reactive api returns an empty object instead of null
        // assertContactMomentAllUpdatablePropertiesEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
        assertContactMomentUpdatableFieldsEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
    }
}
