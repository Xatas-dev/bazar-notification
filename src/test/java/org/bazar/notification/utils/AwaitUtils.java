package org.bazar.notification.utils;

import org.awaitility.core.ThrowingRunnable;

import java.time.Duration;

import static org.awaitility.Awaitility.await;

public final class AwaitUtils {

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final Duration HOLD = Duration.ofSeconds(2);

    private AwaitUtils() {
    }

    /** Waits until the assertion passes. */
    public static void awaitAsserted(ThrowingRunnable assertion) {
        await().atMost(TIMEOUT).untilAsserted(assertion);
    }

    /**
     * Waits until the assertion passes and keeps passing for {@link #HOLD}. For a state that is reached before the
     * last events are consumed, e.g. when they are stale and must be ignored: a wrongly applied event breaks it.
     */
    public static void awaitStable(ThrowingRunnable assertion) {
        await().atMost(TIMEOUT).during(HOLD).untilAsserted(assertion);
    }
}
