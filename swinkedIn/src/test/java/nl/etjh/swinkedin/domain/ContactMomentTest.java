package nl.etjh.swinkedin.domain;

import static nl.etjh.swinkedin.domain.ContactMomentTestSamples.*;
import static nl.etjh.swinkedin.domain.SwinkedInContactTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import nl.etjh.swinkedin.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ContactMomentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ContactMoment.class);
        ContactMoment contactMoment1 = getContactMomentSample1();
        ContactMoment contactMoment2 = new ContactMoment();
        assertThat(contactMoment1).isNotEqualTo(contactMoment2);

        contactMoment2.setId(contactMoment1.getId());
        assertThat(contactMoment1).isEqualTo(contactMoment2);

        contactMoment2 = getContactMomentSample2();
        assertThat(contactMoment1).isNotEqualTo(contactMoment2);
    }

    @Test
    void swinkedInContactTest() {
        ContactMoment contactMoment = getContactMomentRandomSampleGenerator();
        SwinkedInContact swinkedInContactBack = getSwinkedInContactRandomSampleGenerator();

        contactMoment.setSwinkedInContact(swinkedInContactBack);
        assertThat(contactMoment.getSwinkedInContact()).isEqualTo(swinkedInContactBack);

        contactMoment.swinkedInContact(null);
        assertThat(contactMoment.getSwinkedInContact()).isNull();
    }
}
