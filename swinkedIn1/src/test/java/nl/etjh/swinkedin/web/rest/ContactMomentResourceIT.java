package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.ContactMomentAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.ContactMoment;
import nl.etjh.swinkedin.repository.ContactMomentRepository;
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
 * Integration tests for the {@link ContactMomentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ContactMomentResourceIT {

    private static final LocalDate DEFAULT_MOMENT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_MOMENT = LocalDate.parse("2023-12-26");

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
    private EntityManager em;

    @Autowired
    private MockMvc restContactMomentMockMvc;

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

    @BeforeEach
    void initTest() {
        contactMoment = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedContactMoment != null) {
            contactMomentRepository.delete(insertedContactMoment);
            insertedContactMoment = null;
        }
    }

    @Test
    @Transactional
    void createContactMoment() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ContactMoment
        var returnedContactMoment = om.readValue(
            restContactMomentMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(contactMoment)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ContactMoment.class
        );

        // Validate the ContactMoment in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertContactMomentUpdatableFieldsEquals(returnedContactMoment, getPersistedContactMoment(returnedContactMoment));

        insertedContactMoment = returnedContactMoment;
    }

    @Test
    @Transactional
    void createContactMomentWithExistingId() throws Exception {
        // Create the ContactMoment with an existing ID
        contactMoment.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restContactMomentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(contactMoment)))
            .andExpect(status().isBadRequest());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllContactMoments() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        // Get all the contactMomentList
        restContactMomentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(contactMoment.getId().intValue())))
            .andExpect(jsonPath("$.[*].moment").value(hasItem(DEFAULT_MOMENT.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getContactMoment() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        // Get the contactMoment
        restContactMomentMockMvc
            .perform(get(ENTITY_API_URL_ID, contactMoment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(contactMoment.getId().intValue()))
            .andExpect(jsonPath("$.moment").value(DEFAULT_MOMENT.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getNonExistingContactMoment() throws Exception {
        // Get the contactMoment
        restContactMomentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingContactMoment() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment
        ContactMoment updatedContactMoment = contactMomentRepository.findById(contactMoment.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedContactMoment are not directly saved in db
        em.detach(updatedContactMoment);
        updatedContactMoment.moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);

        restContactMomentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedContactMoment.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedContactMoment))
            )
            .andExpect(status().isOk());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedContactMomentToMatchAllProperties(updatedContactMoment);
    }

    @Test
    @Transactional
    void putNonExistingContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, contactMoment.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(contactMoment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(contactMoment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(contactMoment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateContactMomentWithPatch() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment using partial update
        ContactMoment partialUpdatedContactMoment = new ContactMoment();
        partialUpdatedContactMoment.setId(contactMoment.getId());

        partialUpdatedContactMoment.description(UPDATED_DESCRIPTION);

        restContactMomentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedContactMoment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedContactMoment))
            )
            .andExpect(status().isOk());

        // Validate the ContactMoment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertContactMomentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedContactMoment, contactMoment),
            getPersistedContactMoment(contactMoment)
        );
    }

    @Test
    @Transactional
    void fullUpdateContactMomentWithPatch() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the contactMoment using partial update
        ContactMoment partialUpdatedContactMoment = new ContactMoment();
        partialUpdatedContactMoment.setId(contactMoment.getId());

        partialUpdatedContactMoment.moment(UPDATED_MOMENT).description(UPDATED_DESCRIPTION);

        restContactMomentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedContactMoment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedContactMoment))
            )
            .andExpect(status().isOk());

        // Validate the ContactMoment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertContactMomentUpdatableFieldsEquals(partialUpdatedContactMoment, getPersistedContactMoment(partialUpdatedContactMoment));
    }

    @Test
    @Transactional
    void patchNonExistingContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, contactMoment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(contactMoment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(contactMoment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamContactMoment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        contactMoment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restContactMomentMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(contactMoment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ContactMoment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteContactMoment() throws Exception {
        // Initialize the database
        insertedContactMoment = contactMomentRepository.saveAndFlush(contactMoment);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the contactMoment
        restContactMomentMockMvc
            .perform(delete(ENTITY_API_URL_ID, contactMoment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return contactMomentRepository.count();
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
        return contactMomentRepository.findById(contactMoment.getId()).orElseThrow();
    }

    protected void assertPersistedContactMomentToMatchAllProperties(ContactMoment expectedContactMoment) {
        assertContactMomentAllPropertiesEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
    }

    protected void assertPersistedContactMomentToMatchUpdatableProperties(ContactMoment expectedContactMoment) {
        assertContactMomentAllUpdatablePropertiesEquals(expectedContactMoment, getPersistedContactMoment(expectedContactMoment));
    }
}
