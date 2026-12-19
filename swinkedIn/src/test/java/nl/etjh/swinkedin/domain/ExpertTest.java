package nl.etjh.swinkedin.domain;

import static nl.etjh.swinkedin.domain.ExpertTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import nl.etjh.swinkedin.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ExpertTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Expert.class);
        Expert expert1 = getExpertSample1();
        Expert expert2 = new Expert();
        assertThat(expert1).isNotEqualTo(expert2);

        expert2.setId(expert1.getId());
        assertThat(expert1).isEqualTo(expert2);

        expert2 = getExpertSample2();
        assertThat(expert1).isNotEqualTo(expert2);
    }
}
