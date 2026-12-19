package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.ExpertAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.Expert;
import nl.etjh.swinkedin.repository.ExpertRepository;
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
 * Integration tests for the {@link ExpertResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ExpertResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/experts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ExpertRepository expertRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private Expert expert;

    private Expert insertedExpert;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Expert createEntity() {
        return new Expert().name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Expert createUpdatedEntity() {
        return new Expert().name(UPDATED_NAME);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(Expert.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        expert = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedExpert != null) {
            expertRepository.delete(insertedExpert).block();
            insertedExpert = null;
        }
        deleteEntities(template);
    }

    @Test
    void createExpert() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Expert
        var returnedExpert = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(Expert.class)
            .returnResult()
            .getResponseBody();

        // Validate the Expert in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertExpertUpdatableFieldsEquals(returnedExpert, getPersistedExpert(returnedExpert));

        insertedExpert = returnedExpert;
    }

    @Test
    void createExpertWithExistingId() throws Exception {
        // Create the Expert with an existing ID
        expert.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllExpertsAsStream() {
        // Initialize the database
        expertRepository.save(expert).block();

        List<Expert> expertList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(Expert.class)
            .getResponseBody()
            .filter(expert::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(expertList).isNotNull();
        assertThat(expertList).hasSize(1);
        Expert testExpert = expertList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertExpertAllPropertiesEquals(expert, testExpert);
        assertExpertUpdatableFieldsEquals(expert, testExpert);
    }

    @Test
    void getAllExperts() {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        // Get all the expertList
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
            .value(hasItem(expert.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME));
    }

    @Test
    void getExpert() {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        // Get the expert
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, expert.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(expert.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME));
    }

    @Test
    void getNonExistingExpert() {
        // Get the expert
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingExpert() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert
        Expert updatedExpert = expertRepository.findById(expert.getId()).block();
        updatedExpert.name(UPDATED_NAME);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedExpert.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(updatedExpert))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedExpertToMatchAllProperties(updatedExpert);
    }

    @Test
    void putNonExistingExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, expert.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateExpertWithPatch() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert using partial update
        Expert partialUpdatedExpert = new Expert();
        partialUpdatedExpert.setId(expert.getId());

        partialUpdatedExpert.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedExpert.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedExpert))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Expert in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExpertUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedExpert, expert), getPersistedExpert(expert));
    }

    @Test
    void fullUpdateExpertWithPatch() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert using partial update
        Expert partialUpdatedExpert = new Expert();
        partialUpdatedExpert.setId(expert.getId());

        partialUpdatedExpert.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedExpert.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedExpert))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Expert in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExpertUpdatableFieldsEquals(partialUpdatedExpert, getPersistedExpert(partialUpdatedExpert));
    }

    @Test
    void patchNonExistingExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, expert.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(expert))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteExpert() {
        // Initialize the database
        insertedExpert = expertRepository.save(expert).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the expert
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, expert.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return expertRepository.count().block();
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

    protected Expert getPersistedExpert(Expert expert) {
        return expertRepository.findById(expert.getId()).block();
    }

    protected void assertPersistedExpertToMatchAllProperties(Expert expectedExpert) {
        // Test fails because reactive api returns an empty object instead of null
        // assertExpertAllPropertiesEquals(expectedExpert, getPersistedExpert(expectedExpert));
        assertExpertUpdatableFieldsEquals(expectedExpert, getPersistedExpert(expectedExpert));
    }

    protected void assertPersistedExpertToMatchUpdatableProperties(Expert expectedExpert) {
        // Test fails because reactive api returns an empty object instead of null
        // assertExpertAllUpdatablePropertiesEquals(expectedExpert, getPersistedExpert(expectedExpert));
        assertExpertUpdatableFieldsEquals(expectedExpert, getPersistedExpert(expectedExpert));
    }
}
