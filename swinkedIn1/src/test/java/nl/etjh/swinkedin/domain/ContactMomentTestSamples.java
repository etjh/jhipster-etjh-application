package nl.etjh.swinkedin.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ContactMomentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ContactMoment getContactMomentSample1() {
        return new ContactMoment().id(1L).description("description1");
    }

    public static ContactMoment getContactMomentSample2() {
        return new ContactMoment().id(2L).description("description2");
    }

    public static ContactMoment getContactMomentRandomSampleGenerator() {
        return new ContactMoment().id(longCount.incrementAndGet()).description(UUID.randomUUID().toString());
    }
}
