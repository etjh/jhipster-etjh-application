package nl.etjh.swinkedin.domain;

import static nl.etjh.swinkedin.domain.ContactMomentTestSamples.*;
import static nl.etjh.swinkedin.domain.SwinkedInContactTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import nl.etjh.swinkedin.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SwinkedInContactTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SwinkedInContact.class);
        SwinkedInContact swinkedInContact1 = getSwinkedInContactSample1();
        SwinkedInContact swinkedInContact2 = new SwinkedInContact();
        assertThat(swinkedInContact1).isNotEqualTo(swinkedInContact2);

        swinkedInContact2.setId(swinkedInContact1.getId());
        assertThat(swinkedInContact1).isEqualTo(swinkedInContact2);

        swinkedInContact2 = getSwinkedInContactSample2();
        assertThat(swinkedInContact1).isNotEqualTo(swinkedInContact2);
    }

    @Test
    void contactMomentTest() {
        SwinkedInContact swinkedInContact = getSwinkedInContactRandomSampleGenerator();
        ContactMoment contactMomentBack = getContactMomentRandomSampleGenerator();

        swinkedInContact.addContactMoment(contactMomentBack);
        assertThat(swinkedInContact.getContactMoments()).containsOnly(contactMomentBack);
        assertThat(contactMomentBack.getSwinkedInContact()).isEqualTo(swinkedInContact);

        swinkedInContact.removeContactMoment(contactMomentBack);
        assertThat(swinkedInContact.getContactMoments()).doesNotContain(contactMomentBack);
        assertThat(contactMomentBack.getSwinkedInContact()).isNull();

        swinkedInContact.contactMoments(new HashSet<>(Set.of(contactMomentBack)));
        assertThat(swinkedInContact.getContactMoments()).containsOnly(contactMomentBack);
        assertThat(contactMomentBack.getSwinkedInContact()).isEqualTo(swinkedInContact);

        swinkedInContact.setContactMoments(new HashSet<>());
        assertThat(swinkedInContact.getContactMoments()).doesNotContain(contactMomentBack);
        assertThat(contactMomentBack.getSwinkedInContact()).isNull();
    }
}
