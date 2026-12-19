package nl.etjh.swinkedin.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SwinkedInContactTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static SwinkedInContact getSwinkedInContactSample1() {
        return new SwinkedInContact().id(1L).name("name1").email("email1");
    }

    public static SwinkedInContact getSwinkedInContactSample2() {
        return new SwinkedInContact().id(2L).name("name2").email("email2");
    }

    public static SwinkedInContact getSwinkedInContactRandomSampleGenerator() {
        return new SwinkedInContact()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
