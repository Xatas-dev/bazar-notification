package org.bazar.notification.domain.membership;

import java.time.Instant;
import java.util.UUID;

/** Copy of a user's membership in a bazar-space space. */
public record Membership(long spaceId, UUID userId, Instant updatedAt) {

    public static Membership create(long spaceId, UUID userId, Instant updatedAt) {
        return new Membership(spaceId, userId, updatedAt);
    }

    /** Events may come out of order: a change applies only if it happened after the stored state. */
    public boolean isOlderThan(Instant changedAt) {
        return updatedAt.isBefore(changedAt);
    }
}
