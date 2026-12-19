package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.SwinkedInContactAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.SwinkedInContact;
import nl.etjh.swinkedin.repository.SwinkedInContactRepository;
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
 * Integration tests for the {@link SwinkedInContactResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class SwinkedInContactResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/swinked-in-contacts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SwinkedInContactRepository swinkedInContactRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private SwinkedInContact swinkedInContact;

    private SwinkedInContact insertedSwinkedInContact;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SwinkedInContact createEntity() {
        return new SwinkedInContact().name(DEFAULT_NAME).email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SwinkedInContact createUpdatedEntity() {
        return new SwinkedInContact().name(UPDATED_NAME).email(UPDATED_EMAIL);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(SwinkedInContact.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        swinkedInContact = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSwinkedInContact != null) {
            swinkedInContactRepository.delete(insertedSwinkedInContact).block();
            insertedSwinkedInContact = null;
        }
        deleteEntities(template);
    }

    @Test
    void createSwinkedInContact() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SwinkedInContact
        var returnedSwinkedInContact = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(SwinkedInContact.class)
            .returnResult()
            .getResponseBody();

        // Validate the SwinkedInContact in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertSwinkedInContactUpdatableFieldsEquals(returnedSwinkedInContact, getPersistedSwinkedInContact(returnedSwinkedInContact));

        insertedSwinkedInContact = returnedSwinkedInContact;
    }

    @Test
    void createSwinkedInContactWithExistingId() throws Exception {
        // Create the SwinkedInContact with an existing ID
        swinkedInContact.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllSwinkedInContactsAsStream() {
        // Initialize the database
        swinkedInContactRepository.save(swinkedInContact).block();

        List<SwinkedInContact> swinkedInContactList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(SwinkedInContact.class)
            .getResponseBody()
            .filter(swinkedInContact::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(swinkedInContactList).isNotNull();
        assertThat(swinkedInContactList).hasSize(1);
        SwinkedInContact testSwinkedInContact = swinkedInContactList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertSwinkedInContactAllPropertiesEquals(swinkedInContact, testSwinkedInContact);
        assertSwinkedInContactUpdatableFieldsEquals(swinkedInContact, testSwinkedInContact);
    }

    @Test
    void getAllSwinkedInContacts() {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        // Get all the swinkedInContactList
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
            .value(hasItem(swinkedInContact.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME))
            .jsonPath("$.[*].email")
            .value(hasItem(DEFAULT_EMAIL));
    }

    @Test
    void getSwinkedInContact() {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        // Get the swinkedInContact
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, swinkedInContact.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(swinkedInContact.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME))
            .jsonPath("$.email")
            .value(is(DEFAULT_EMAIL));
    }

    @Test
    void getNonExistingSwinkedInContact() {
        // Get the swinkedInContact
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingSwinkedInContact() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact
        SwinkedInContact updatedSwinkedInContact = swinkedInContactRepository.findById(swinkedInContact.getId()).block();
        updatedSwinkedInContact.name(UPDATED_NAME).email(UPDATED_EMAIL);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedSwinkedInContact.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(updatedSwinkedInContact))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSwinkedInContactToMatchAllProperties(updatedSwinkedInContact);
    }

    @Test
    void putNonExistingSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, swinkedInContact.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateSwinkedInContactWithPatch() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact using partial update
        SwinkedInContact partialUpdatedSwinkedInContact = new SwinkedInContact();
        partialUpdatedSwinkedInContact.setId(swinkedInContact.getId());

        partialUpdatedSwinkedInContact.email(UPDATED_EMAIL);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedSwinkedInContact.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedSwinkedInContact))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the SwinkedInContact in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSwinkedInContactUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSwinkedInContact, swinkedInContact),
            getPersistedSwinkedInContact(swinkedInContact)
        );
    }

    @Test
    void fullUpdateSwinkedInContactWithPatch() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact using partial update
        SwinkedInContact partialUpdatedSwinkedInContact = new SwinkedInContact();
        partialUpdatedSwinkedInContact.setId(swinkedInContact.getId());

        partialUpdatedSwinkedInContact.name(UPDATED_NAME).email(UPDATED_EMAIL);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedSwinkedInContact.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedSwinkedInContact))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the SwinkedInContact in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSwinkedInContactUpdatableFieldsEquals(
            partialUpdatedSwinkedInContact,
            getPersistedSwinkedInContact(partialUpdatedSwinkedInContact)
        );
    }

    @Test
    void patchNonExistingSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, swinkedInContact.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(swinkedInContact))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteSwinkedInContact() {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.save(swinkedInContact).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the swinkedInContact
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, swinkedInContact.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return swinkedInContactRepository.count().block();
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

    protected SwinkedInContact getPersistedSwinkedInContact(SwinkedInContact swinkedInContact) {
        return swinkedInContactRepository.findById(swinkedInContact.getId()).block();
    }

    protected void assertPersistedSwinkedInContactToMatchAllProperties(SwinkedInContact expectedSwinkedInContact) {
        // Test fails because reactive api returns an empty object instead of null
        // assertSwinkedInContactAllPropertiesEquals(expectedSwinkedInContact, getPersistedSwinkedInContact(expectedSwinkedInContact));
        assertSwinkedInContactUpdatableFieldsEquals(expectedSwinkedInContact, getPersistedSwinkedInContact(expectedSwinkedInContact));
    }

    protected void assertPersistedSwinkedInContactToMatchUpdatableProperties(SwinkedInContact expectedSwinkedInContact) {
        // Test fails because reactive api returns an empty object instead of null
        // assertSwinkedInContactAllUpdatablePropertiesEquals(expectedSwinkedInContact, getPersistedSwinkedInContact(expectedSwinkedInContact));
        assertSwinkedInContactUpdatableFieldsEquals(expectedSwinkedInContact, getPersistedSwinkedInContact(expectedSwinkedInContact));
    }
}
