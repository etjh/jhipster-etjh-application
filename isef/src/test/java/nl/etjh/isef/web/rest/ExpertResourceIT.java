package nl.etjh.isef.web.rest;

import static nl.etjh.isef.domain.ExpertAsserts.*;
import static nl.etjh.isef.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.isef.IntegrationTest;
import nl.etjh.isef.domain.Expert;
import nl.etjh.isef.repository.ExpertRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link ExpertResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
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
    private EntityManager em;

    @Autowired
    private MockMvc restExpertMockMvc;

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

    @BeforeEach
    void initTest() {
        expert = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedExpert != null) {
            expertRepository.delete(insertedExpert);
            insertedExpert = null;
        }
    }

    @Test
    @Transactional
    void createExpert() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Expert
        var returnedExpert = om.readValue(
            restExpertMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(expert)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Expert.class
        );

        // Validate the Expert in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertExpertUpdatableFieldsEquals(returnedExpert, getPersistedExpert(returnedExpert));

        insertedExpert = returnedExpert;
    }

    @Test
    @Transactional
    void createExpertWithExistingId() throws Exception {
        // Create the Expert with an existing ID
        expert.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restExpertMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(expert)))
            .andExpect(status().isBadRequest());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllExperts() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        // Get all the expertList
        restExpertMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(expert.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getExpert() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        // Get the expert
        restExpertMockMvc
            .perform(get(ENTITY_API_URL_ID, expert.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(expert.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getNonExistingExpert() throws Exception {
        // Get the expert
        restExpertMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingExpert() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert
        Expert updatedExpert = expertRepository.findById(expert.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedExpert are not directly saved in db
        em.detach(updatedExpert);
        updatedExpert.name(UPDATED_NAME);

        restExpertMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedExpert.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedExpert))
            )
            .andExpect(status().isOk());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedExpertToMatchAllProperties(updatedExpert);
    }

    @Test
    @Transactional
    void putNonExistingExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(put(ENTITY_API_URL_ID, expert.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(expert)))
            .andExpect(status().isBadRequest());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(expert))
            )
            .andExpect(status().isBadRequest());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(expert)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateExpertWithPatch() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert using partial update
        Expert partialUpdatedExpert = new Expert();
        partialUpdatedExpert.setId(expert.getId());

        restExpertMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExpert.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExpert))
            )
            .andExpect(status().isOk());

        // Validate the Expert in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExpertUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedExpert, expert), getPersistedExpert(expert));
    }

    @Test
    @Transactional
    void fullUpdateExpertWithPatch() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the expert using partial update
        Expert partialUpdatedExpert = new Expert();
        partialUpdatedExpert.setId(expert.getId());

        partialUpdatedExpert.name(UPDATED_NAME);

        restExpertMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedExpert.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedExpert))
            )
            .andExpect(status().isOk());

        // Validate the Expert in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertExpertUpdatableFieldsEquals(partialUpdatedExpert, getPersistedExpert(partialUpdatedExpert));
    }

    @Test
    @Transactional
    void patchNonExistingExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, expert.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(expert))
            )
            .andExpect(status().isBadRequest());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(expert))
            )
            .andExpect(status().isBadRequest());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamExpert() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        expert.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restExpertMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(expert)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Expert in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteExpert() throws Exception {
        // Initialize the database
        insertedExpert = expertRepository.saveAndFlush(expert);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the expert
        restExpertMockMvc
            .perform(delete(ENTITY_API_URL_ID, expert.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return expertRepository.count();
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
        return expertRepository.findById(expert.getId()).orElseThrow();
    }

    protected void assertPersistedExpertToMatchAllProperties(Expert expectedExpert) {
        assertExpertAllPropertiesEquals(expectedExpert, getPersistedExpert(expectedExpert));
    }

    protected void assertPersistedExpertToMatchUpdatableProperties(Expert expectedExpert) {
        assertExpertAllUpdatablePropertiesEquals(expectedExpert, getPersistedExpert(expectedExpert));
    }
}
