package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.DomainAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.Domain;
import nl.etjh.swinkedin.repository.DomainRepository;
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
 * Integration tests for the {@link DomainResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class DomainResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/domains";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DomainRepository domainRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private Domain domain;

    private Domain insertedDomain;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Domain createEntity() {
        return new Domain().name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Domain createUpdatedEntity() {
        return new Domain().name(UPDATED_NAME);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(Domain.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        domain = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDomain != null) {
            domainRepository.delete(insertedDomain).block();
            insertedDomain = null;
        }
        deleteEntities(template);
    }

    @Test
    void createDomain() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Domain
        var returnedDomain = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(Domain.class)
            .returnResult()
            .getResponseBody();

        // Validate the Domain in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertDomainUpdatableFieldsEquals(returnedDomain, getPersistedDomain(returnedDomain));

        insertedDomain = returnedDomain;
    }

    @Test
    void createDomainWithExistingId() throws Exception {
        // Create the Domain with an existing ID
        domain.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllDomainsAsStream() {
        // Initialize the database
        domainRepository.save(domain).block();

        List<Domain> domainList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(Domain.class)
            .getResponseBody()
            .filter(domain::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(domainList).isNotNull();
        assertThat(domainList).hasSize(1);
        Domain testDomain = domainList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertDomainAllPropertiesEquals(domain, testDomain);
        assertDomainUpdatableFieldsEquals(domain, testDomain);
    }

    @Test
    void getAllDomains() {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        // Get all the domainList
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
            .value(hasItem(domain.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME));
    }

    @Test
    void getDomain() {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        // Get the domain
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, domain.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(domain.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME));
    }

    @Test
    void getNonExistingDomain() {
        // Get the domain
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingDomain() throws Exception {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the domain
        Domain updatedDomain = domainRepository.findById(domain.getId()).block();
        updatedDomain.name(UPDATED_NAME);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedDomain.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(updatedDomain))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDomainToMatchAllProperties(updatedDomain);
    }

    @Test
    void putNonExistingDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, domain.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateDomainWithPatch() throws Exception {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the domain using partial update
        Domain partialUpdatedDomain = new Domain();
        partialUpdatedDomain.setId(domain.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedDomain.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedDomain))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Domain in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDomainUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedDomain, domain), getPersistedDomain(domain));
    }

    @Test
    void fullUpdateDomainWithPatch() throws Exception {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the domain using partial update
        Domain partialUpdatedDomain = new Domain();
        partialUpdatedDomain.setId(domain.getId());

        partialUpdatedDomain.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedDomain.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedDomain))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Domain in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDomainUpdatableFieldsEquals(partialUpdatedDomain, getPersistedDomain(partialUpdatedDomain));
    }

    @Test
    void patchNonExistingDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, domain.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamDomain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        domain.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(domain))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Domain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteDomain() {
        // Initialize the database
        insertedDomain = domainRepository.save(domain).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the domain
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, domain.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return domainRepository.count().block();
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

    protected Domain getPersistedDomain(Domain domain) {
        return domainRepository.findById(domain.getId()).block();
    }

    protected void assertPersistedDomainToMatchAllProperties(Domain expectedDomain) {
        // Test fails because reactive api returns an empty object instead of null
        // assertDomainAllPropertiesEquals(expectedDomain, getPersistedDomain(expectedDomain));
        assertDomainUpdatableFieldsEquals(expectedDomain, getPersistedDomain(expectedDomain));
    }

    protected void assertPersistedDomainToMatchUpdatableProperties(Domain expectedDomain) {
        // Test fails because reactive api returns an empty object instead of null
        // assertDomainAllUpdatablePropertiesEquals(expectedDomain, getPersistedDomain(expectedDomain));
        assertDomainUpdatableFieldsEquals(expectedDomain, getPersistedDomain(expectedDomain));
    }
}
