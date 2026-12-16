package org.bazar.notification.domain.space;

import java.time.Instant;

public record Space(long spaceId, String name, String avatarUrl, Instant updatedAt, boolean deleted) {

    public static Space create(long spaceId, String name, String avatarUrl, Instant updatedAt) {
        return new Space(spaceId, name, avatarUrl, updatedAt, false);
    }

    /** Events may come out of order: a change applies only if it happened after the stored state. */
    public boolean isOlderThan(Instant changedAt) {
        return updatedAt.isBefore(changedAt);
    }
}
