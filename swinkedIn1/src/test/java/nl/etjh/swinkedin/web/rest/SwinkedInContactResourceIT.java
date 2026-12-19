package nl.etjh.swinkedin.web.rest;

import static nl.etjh.swinkedin.domain.SwinkedInContactAsserts.*;
import static nl.etjh.swinkedin.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import nl.etjh.swinkedin.IntegrationTest;
import nl.etjh.swinkedin.domain.SwinkedInContact;
import nl.etjh.swinkedin.repository.SwinkedInContactRepository;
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
 * Integration tests for the {@link SwinkedInContactResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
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
    private EntityManager em;

    @Autowired
    private MockMvc restSwinkedInContactMockMvc;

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

    @BeforeEach
    void initTest() {
        swinkedInContact = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSwinkedInContact != null) {
            swinkedInContactRepository.delete(insertedSwinkedInContact);
            insertedSwinkedInContact = null;
        }
    }

    @Test
    @Transactional
    void createSwinkedInContact() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SwinkedInContact
        var returnedSwinkedInContact = om.readValue(
            restSwinkedInContactMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(swinkedInContact)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SwinkedInContact.class
        );

        // Validate the SwinkedInContact in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertSwinkedInContactUpdatableFieldsEquals(returnedSwinkedInContact, getPersistedSwinkedInContact(returnedSwinkedInContact));

        insertedSwinkedInContact = returnedSwinkedInContact;
    }

    @Test
    @Transactional
    void createSwinkedInContactWithExistingId() throws Exception {
        // Create the SwinkedInContact with an existing ID
        swinkedInContact.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSwinkedInContactMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(swinkedInContact)))
            .andExpect(status().isBadRequest());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllSwinkedInContacts() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        // Get all the swinkedInContactList
        restSwinkedInContactMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(swinkedInContact.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @Test
    @Transactional
    void getSwinkedInContact() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        // Get the swinkedInContact
        restSwinkedInContactMockMvc
            .perform(get(ENTITY_API_URL_ID, swinkedInContact.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(swinkedInContact.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getNonExistingSwinkedInContact() throws Exception {
        // Get the swinkedInContact
        restSwinkedInContactMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSwinkedInContact() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact
        SwinkedInContact updatedSwinkedInContact = swinkedInContactRepository.findById(swinkedInContact.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSwinkedInContact are not directly saved in db
        em.detach(updatedSwinkedInContact);
        updatedSwinkedInContact.name(UPDATED_NAME).email(UPDATED_EMAIL);

        restSwinkedInContactMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedSwinkedInContact.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedSwinkedInContact))
            )
            .andExpect(status().isOk());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSwinkedInContactToMatchAllProperties(updatedSwinkedInContact);
    }

    @Test
    @Transactional
    void putNonExistingSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(
                put(ENTITY_API_URL_ID, swinkedInContact.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(swinkedInContact))
            )
            .andExpect(status().isBadRequest());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(swinkedInContact))
            )
            .andExpect(status().isBadRequest());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(swinkedInContact)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSwinkedInContactWithPatch() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact using partial update
        SwinkedInContact partialUpdatedSwinkedInContact = new SwinkedInContact();
        partialUpdatedSwinkedInContact.setId(swinkedInContact.getId());

        partialUpdatedSwinkedInContact.email(UPDATED_EMAIL);

        restSwinkedInContactMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSwinkedInContact.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSwinkedInContact))
            )
            .andExpect(status().isOk());

        // Validate the SwinkedInContact in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSwinkedInContactUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSwinkedInContact, swinkedInContact),
            getPersistedSwinkedInContact(swinkedInContact)
        );
    }

    @Test
    @Transactional
    void fullUpdateSwinkedInContactWithPatch() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the swinkedInContact using partial update
        SwinkedInContact partialUpdatedSwinkedInContact = new SwinkedInContact();
        partialUpdatedSwinkedInContact.setId(swinkedInContact.getId());

        partialUpdatedSwinkedInContact.name(UPDATED_NAME).email(UPDATED_EMAIL);

        restSwinkedInContactMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSwinkedInContact.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSwinkedInContact))
            )
            .andExpect(status().isOk());

        // Validate the SwinkedInContact in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSwinkedInContactUpdatableFieldsEquals(
            partialUpdatedSwinkedInContact,
            getPersistedSwinkedInContact(partialUpdatedSwinkedInContact)
        );
    }

    @Test
    @Transactional
    void patchNonExistingSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, swinkedInContact.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(swinkedInContact))
            )
            .andExpect(status().isBadRequest());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(swinkedInContact))
            )
            .andExpect(status().isBadRequest());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSwinkedInContact() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        swinkedInContact.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSwinkedInContactMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(swinkedInContact)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SwinkedInContact in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSwinkedInContact() throws Exception {
        // Initialize the database
        insertedSwinkedInContact = swinkedInContactRepository.saveAndFlush(swinkedInContact);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the swinkedInContact
        restSwinkedInContactMockMvc
            .perform(delete(ENTITY_API_URL_ID, swinkedInContact.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return swinkedInContactRepository.count();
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
        return swinkedInContactRepository.findById(swinkedInContact.getId()).orElseThrow();
    }

    protected void assertPersistedSwinkedInContactToMatchAllProperties(SwinkedInContact expectedSwinkedInContact) {
        assertSwinkedInContactAllPropertiesEquals(expectedSwinkedInContact, getPersistedSwinkedInContact(expectedSwinkedInContact));
    }

    protected void assertPersistedSwinkedInContactToMatchUpdatableProperties(SwinkedInContact expectedSwinkedInContact) {
        assertSwinkedInContactAllUpdatablePropertiesEquals(
            expectedSwinkedInContact,
            getPersistedSwinkedInContact(expectedSwinkedInContact)
        );
    }
}
