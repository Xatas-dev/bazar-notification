package org.bazar.notification.application.shared.port.out;

import java.time.Duration;

/**
 * Application settings the use cases need, read from the app config.
 */
public interface AppConfigProvider {

    /**
     * Size of one batch for anything processed in batches: repository queries, use cases, jobs.
     */
    int batchSize();

    /**
     * How long a pending membership event waits for the UPDATE of its space before it is dropped.
     */
    Duration pendingMembershipTtl();

    String vapidPublicKey();
}
