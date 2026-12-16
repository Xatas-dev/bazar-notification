package org.bazar.notification.domain.membership;

import java.time.Instant;
import java.util.UUID;

public record Membership(long spaceId, UUID userId, Instant updatedAt, boolean deleted) {

    public static Membership create(long spaceId, UUID userId, Instant updatedAt) {
        return new Membership(spaceId, userId, updatedAt, false);
    }

    public static Membership added(long spaceId, UUID userId, Instant updatedAt) {
        return new Membership(spaceId, userId, updatedAt, false);
    }

    public static Membership removed(long spaceId, UUID userId, Instant updatedAt) {
        return new Membership(spaceId, userId, updatedAt, true);
    }

    /** Events may come out of order: a change applies only if it happened after the stored state. */
    public boolean isOlderThan(Instant changedAt) {
        return updatedAt.isBefore(changedAt);
    }
}
